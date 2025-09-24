"""
GPT-4o 파인튜닝 자동화 매니저
DPO 데이터를 활용한 자동 파인튜닝 및 모델 관리 시스템
"""
import os
import json
import time
import logging
from datetime import datetime, timedelta
from typing import Dict, List, Optional, Any
from pathlib import Path
import openai
from dataclasses import dataclass
import sqlite3
import hashlib

from app.modules.quiz_generator.training_data_manager import TrainingDataManager

logger = logging.getLogger(__name__)

@dataclass
class FineTuningJob:
    """파인튜닝 작업 정보"""
    job_id: str
    model_name: str
    base_model: str
    training_file_id: str
    validation_file_id: Optional[str]
    status: str
    created_at: datetime
    completed_at: Optional[datetime]
    cost: Optional[float]
    metrics: Optional[Dict[str, float]]

@dataclass
class ModelPerformance:
    """모델 성능 지표"""
    model_name: str
    version: int
    quiz_generation_success_rate: float
    quiz_quality_score: float
    json_parsing_success_rate: float
    avg_response_time: float
    total_quizzes_generated: int
    date_evaluated: datetime
    notes: str = ""

class FineTuningManager:
    """GPT-4o 파인튜닝 자동화 매니저"""
    
    def __init__(self, base_dir: str = None):
        if base_dir is None:
            current_dir = Path(__file__).parent
            base_dir = current_dir / "finetuning_data"
        
        self.base_dir = Path(base_dir)
        self.base_dir.mkdir(exist_ok=True)
        
        # 하위 디렉토리 생성
        self.jobs_dir = self.base_dir / "jobs"
        self.models_dir = self.base_dir / "models"
        self.performance_dir = self.base_dir / "performance"
        
        for dir_path in [self.jobs_dir, self.models_dir, self.performance_dir]:
            dir_path.mkdir(exist_ok=True)
        
        # OpenAI 클라이언트 초기화
        self.client = openai.OpenAI(api_key=os.getenv('OPENAI_API_KEY'))
        
        # 로컬 DB 초기화 (모델 관리용)
        self.db_path = self.base_dir / "finetuning.db"
        self._init_database()
        
        # 현재 활성 모델 (기본값: gpt-4o-mini)
        self.current_model = self._get_current_model()

    def _init_database(self):
        """로컬 SQLite DB 초기화"""
        conn = sqlite3.connect(self.db_path)
        cursor = conn.cursor()
        
        # 파인튜닝 작업 테이블
        cursor.execute("""
            CREATE TABLE IF NOT EXISTS finetuning_jobs (
                job_id TEXT PRIMARY KEY,
                model_name TEXT NOT NULL,
                base_model TEXT NOT NULL,
                training_file_id TEXT NOT NULL,
                validation_file_id TEXT,
                status TEXT NOT NULL,
                created_at TEXT NOT NULL,
                completed_at TEXT,
                cost REAL,
                metrics TEXT,
                is_active BOOLEAN DEFAULT FALSE
            )
        """)
        
        # 모델 성능 테이블
        cursor.execute("""
            CREATE TABLE IF NOT EXISTS model_performance (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                model_name TEXT NOT NULL,
                version INTEGER NOT NULL,
                quiz_generation_success_rate REAL,
                quiz_quality_score REAL,
                json_parsing_success_rate REAL,
                avg_response_time REAL,
                total_quizzes_generated INTEGER,
                date_evaluated TEXT NOT NULL,
                notes TEXT
            )
        """)
        
        # 현재 활성 모델 테이블
        cursor.execute("""
            CREATE TABLE IF NOT EXISTS active_model (
                id INTEGER PRIMARY KEY,
                model_name TEXT NOT NULL,
                activated_at TEXT NOT NULL,
                performance_score REAL
            )
        """)

        # 학습에 사용된 DPO 해시 기록 테이블 (재사용 방지)
        cursor.execute("""
            CREATE TABLE IF NOT EXISTS used_dpo_hashes (
                hash TEXT PRIMARY KEY,
                source_file TEXT,
                line_no INTEGER,
                first_seen_at TEXT NOT NULL,
                used_at TEXT
            )
        """)
        
        conn.commit()
        conn.close()

    def _get_current_model(self) -> str:
        """현재 활성 모델 조회"""
        conn = sqlite3.connect(self.db_path)
        cursor = conn.cursor()
        
        cursor.execute("SELECT model_name FROM active_model ORDER BY id DESC LIMIT 1")
        result = cursor.fetchone()
        conn.close()
        
        if result:
            return result[0]
        else:
            # 기본 모델 설정
            default_model = "gpt-4o-mini-2024-07-18"
            self._set_active_model(default_model, 0.0)
            return default_model

    def _set_active_model(self, model_name: str, performance_score: float):
        """활성 모델 설정"""
        conn = sqlite3.connect(self.db_path)
        cursor = conn.cursor()
        
        cursor.execute("""
            INSERT INTO active_model (model_name, activated_at, performance_score)
            VALUES (?, ?, ?)
        """, (model_name, datetime.now().isoformat(), performance_score))
        
        conn.commit()
        conn.close()
        
        self.current_model = model_name
        logger.info(f"활성 모델 변경: {model_name} (성능 점수: {performance_score})")

    # (구) 단일 DPO 파일 기반 prepare_training_data는 삭제되었습니다. 
    # _prepare_training_files_from_pairs를 사용하세요.

    def upload_training_files(self, train_file: str, val_file: str) -> Dict[str, str]:
        """OpenAI에 학습 파일 업로드"""
        try:
            # 업로드 전 JSONL 간이 검증
            self._validate_jsonl_file(train_file)
            self._validate_jsonl_file(val_file)
            # 학습 파일 업로드
            with open(train_file, 'rb') as f:
                train_response = self.client.files.create(
                    file=f,
                    purpose='fine-tune'
                )
            
            # 검증 파일 업로드
            with open(val_file, 'rb') as f:
                val_response = self.client.files.create(
                    file=f,
                    purpose='fine-tune'
                )
            
            logger.info(f"파일 업로드 완료: Train={train_response.id}, Val={val_response.id}")
            
            return {
                "training_file_id": train_response.id,
                "validation_file_id": val_response.id
            }
            
        except Exception as e:
            logger.error(f"파일 업로드 실패: {e}")
            raise

    def start_finetuning(self, training_file_id: str, validation_file_id: str, 
                        base_model: str = None) -> str:
        """파인튜닝 작업 시작"""
        try:
            if base_model is None:
                base_model = self.current_model
            
            # 파인튜닝 작업 생성
            response = self.client.fine_tuning.jobs.create(
                training_file=training_file_id,
                validation_file=validation_file_id,
                model=base_model,
                hyperparameters={
                    "n_epochs": "auto",  # OpenAI가 자동으로 최적화
                    "batch_size": "auto",
                    "learning_rate_multiplier": "auto"
                },
                suffix=f"quiz-gen-{datetime.now().strftime('%Y%m%d')}"
            )
            
            job_id = response.id
            model_name = f"{base_model}-quiz-gen-{datetime.now().strftime('%Y%m%d-%H%M%S')}"
            
            # 작업 정보 DB에 저장
            self._save_finetuning_job(
                job_id=job_id,
                model_name=model_name,
                base_model=base_model,
                training_file_id=training_file_id,
                validation_file_id=validation_file_id,
                status="running"
            )
            
            logger.info(f"파인튜닝 작업 시작: {job_id}")
            return job_id
            
        except Exception as e:
            logger.error(f"파인튜닝 시작 실패: {e}")
            raise

    def _save_finetuning_job(self, job_id: str, model_name: str, base_model: str,
                           training_file_id: str, validation_file_id: str, status: str):
        """파인튜닝 작업 정보 저장"""
        conn = sqlite3.connect(self.db_path)
        cursor = conn.cursor()
        
        cursor.execute("""
            INSERT OR REPLACE INTO finetuning_jobs 
            (job_id, model_name, base_model, training_file_id, validation_file_id, 
             status, created_at)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """, (job_id, model_name, base_model, training_file_id, validation_file_id,
              status, datetime.now().isoformat()))
        
        conn.commit()
        conn.close()

    def check_finetuning_status(self, job_id: str) -> Dict[str, Any]:
        """파인튜닝 작업 상태 확인"""
        try:
            response = self.client.fine_tuning.jobs.retrieve(job_id)
            
            status_info = {
                "job_id": job_id,
                "status": response.status,
                "fine_tuned_model": response.fine_tuned_model,
                "created_at": response.created_at,
                "finished_at": response.finished_at,
                "training_file": response.training_file,
                "validation_file": response.validation_file,
                "result_files": response.result_files,
                "trained_tokens": response.trained_tokens
            }
            
            # DB 업데이트
            if response.status == "succeeded":
                self._update_job_completion(job_id, response.fine_tuned_model, response.finished_at)
            
            return status_info
            
        except Exception as e:
            logger.error(f"파인튜닝 상태 확인 실패: {e}")
            raise

    def _update_job_completion(self, job_id: str, fine_tuned_model: str, finished_at: int):
        """파인튜닝 완료 정보 업데이트"""
        conn = sqlite3.connect(self.db_path)
        cursor = conn.cursor()
        
        completed_at = datetime.fromtimestamp(finished_at).isoformat()
        
        cursor.execute("""
            UPDATE finetuning_jobs 
            SET status = 'succeeded', completed_at = ?, model_name = ?
            WHERE job_id = ?
        """, (completed_at, fine_tuned_model, job_id))
        
        conn.commit()
        conn.close()

    def evaluate_model_performance(self, model_name: str, test_cases: List[Dict]) -> ModelPerformance:
        """모델 성능 평가"""
        try:
            success_count = 0
            quality_scores = []
            json_success_count = 0
            response_times = []
            
            for i, test_case in enumerate(test_cases):
                start_time = time.time()
                
                try:
                    # 테스트 퀴즈 생성
                    response = self.client.chat.completions.create(
                        model=model_name,
                        messages=test_case["messages"],
                        temperature=0.7,
                        max_tokens=1000
                    )
                    
                    response_time = time.time() - start_time
                    response_times.append(response_time)
                    
                    content = response.choices[0].message.content.strip()
                    
                    # JSON 파싱 성공 여부
                    try:
                        quiz_data = json.loads(content)
                        json_success_count += 1
                        
                        # 필수 필드 확인
                        required_fields = ['question', 'answer', 'explanation']
                        if all(field in quiz_data for field in required_fields):
                            success_count += 1
                            
                            # 간단한 품질 점수 (길이 기반)
                            quality = min(100, len(quiz_data['explanation']) * 2)
                            quality_scores.append(quality)
                    
                    except json.JSONDecodeError:
                        pass
                
                except Exception as e:
                    logger.warning(f"테스트 케이스 {i} 실패: {e}")
                    response_times.append(10.0)  # 타임아웃 기본값
            
            # 성능 지표 계산
            total_tests = len(test_cases)
            performance = ModelPerformance(
                model_name=model_name,
                version=self._get_model_version(model_name),
                quiz_generation_success_rate=success_count / total_tests * 100,
                quiz_quality_score=sum(quality_scores) / len(quality_scores) if quality_scores else 0,
                json_parsing_success_rate=json_success_count / total_tests * 100,
                avg_response_time=sum(response_times) / len(response_times),
                total_quizzes_generated=success_count,
                date_evaluated=datetime.now()
            )
            
            # DB에 저장
            self._save_model_performance(performance)
            
            return performance
            
        except Exception as e:
            logger.error(f"모델 성능 평가 실패: {e}")
            raise

    def _get_model_version(self, model_name: str) -> int:
        """모델 버전 번호 조회/생성"""
        conn = sqlite3.connect(self.db_path)
        cursor = conn.cursor()
        
        cursor.execute("""
            SELECT MAX(version) FROM model_performance WHERE model_name = ?
        """, (model_name,))
        
        result = cursor.fetchone()
        conn.close()
        
        return (result[0] or 0) + 1

    def _save_model_performance(self, performance: ModelPerformance):
        """모델 성능 정보 저장"""
        conn = sqlite3.connect(self.db_path)
        cursor = conn.cursor()
        
        cursor.execute("""
            INSERT INTO model_performance 
            (model_name, version, quiz_generation_success_rate, quiz_quality_score,
             json_parsing_success_rate, avg_response_time, total_quizzes_generated,
             date_evaluated, notes)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
        """, (
            performance.model_name, performance.version,
            performance.quiz_generation_success_rate, performance.quiz_quality_score,
            performance.json_parsing_success_rate, performance.avg_response_time,
            performance.total_quizzes_generated, performance.date_evaluated.isoformat(),
            performance.notes
        ))
        
        conn.commit()
        conn.close()

    def auto_update_model(self, new_model: str, performance_threshold: float = 75.0) -> bool:
        """성능 기반 자동 모델 업데이트"""
        try:
            # 기본 테스트 케이스 생성
            test_cases = self._generate_test_cases()
            
            # 새 모델 성능 평가
            new_performance = self.evaluate_model_performance(new_model, test_cases)
            
            # 현재 모델과 비교
            current_performance = self._get_latest_performance(self.current_model)
            
            # 성능 개선 여부 확인
            if new_performance.quiz_generation_success_rate > performance_threshold:
                if current_performance is None or \
                   new_performance.quiz_generation_success_rate > current_performance.quiz_generation_success_rate:
                    
                    # 모델 교체
                    self._set_active_model(new_model, new_performance.quiz_generation_success_rate)
                    
                    logger.info(f"""
                    🎉 모델 업데이트 완료!
                    이전 모델: {self.current_model}
                    새 모델: {new_model}
                    성능 향상: {new_performance.quiz_generation_success_rate - (current_performance.quiz_generation_success_rate if current_performance else 0):.1f}%
                    """)
                    
                    return True
            
            logger.info(f"모델 성능 미달로 업데이트 보류: {new_performance.quiz_generation_success_rate:.1f}%")
            return False
            
        except Exception as e:
            logger.error(f"자동 모델 업데이트 실패: {e}")
            return False

    def _generate_test_cases(self) -> List[Dict]:
        """모델 평가용 테스트 케이스 생성"""
        return [
            {
                "messages": [
                    {"role": "system", "content": "당신은 교육용 퀴즈를 생성하는 전문가입니다."},
                    {"role": "user", "content": "다음 뉴스를 읽고 객관식 퀴즈를 JSON으로 만들어주세요.\\n뉴스: 한국은행이 기준금리를 0.25%p 인상했다.\\n\\n{{\\\"question\\\": \\\"질문\\\", \\\"type\\\": \\\"객관식\\\", \\\"answer\\\": \\\"정답\\\", \\\"choices\\\": [\\\"1번\\\", \\\"2번\\\", \\\"3번\\\", \\\"4번\\\"], \\\"explanation\\\": \\\"해설\\\"}}"}
                ]
            },
            {
                "messages": [
                    {"role": "system", "content": "당신은 교육용 퀴즈를 생성하는 전문가입니다."},
                    {"role": "user", "content": "다음 뉴스를 읽고 주관식 퀴즈를 JSON으로 만들어주세요.\\n뉴스: 정부가 부동산 정책을 발표했다.\\n\\n{{\\\"question\\\": \\\"질문\\\", \\\"type\\\": \\\"주관식\\\", \\\"answer\\\": \\\"정답\\\", \\\"explanation\\\": \\\"해설\\\"}}"}
                ]
            }
        ]

    def _get_latest_performance(self, model_name: str) -> Optional[ModelPerformance]:
        """최신 모델 성능 조회"""
        conn = sqlite3.connect(self.db_path)
        cursor = conn.cursor()
        
        cursor.execute("""
            SELECT * FROM model_performance 
            WHERE model_name = ? 
            ORDER BY date_evaluated DESC 
            LIMIT 1
        """, (model_name,))
        
        result = cursor.fetchone()
        conn.close()
        
        if result:
            return ModelPerformance(
                model_name=result[1],
                version=result[2],
                quiz_generation_success_rate=result[3],
                quiz_quality_score=result[4],
                json_parsing_success_rate=result[5],
                avg_response_time=result[6],
                total_quizzes_generated=result[7],
                date_evaluated=datetime.fromisoformat(result[8]),
                notes=result[9] or ""
            )
        return None

    def get_finetuning_history(self) -> List[Dict]:
        """파인튜닝 이력 조회"""
        conn = sqlite3.connect(self.db_path)
        cursor = conn.cursor()
        
        cursor.execute("""
            SELECT * FROM finetuning_jobs 
            ORDER BY created_at DESC
        """)
        
        results = cursor.fetchall()
        conn.close()
        
        history = []
        for row in results:
            history.append({
                "job_id": row[0],
                "model_name": row[1],
                "base_model": row[2],
                "status": row[5],
                "created_at": row[6],
                "completed_at": row[7],
                "is_active": bool(row[10])
            })
        
        return history

    def get_performance_comparison(self) -> Dict[str, Any]:
        """모델 성능 비교 리포트 생성"""
        conn = sqlite3.connect(self.db_path)
        cursor = conn.cursor()
        
        cursor.execute("""
            SELECT model_name, 
                   MAX(quiz_generation_success_rate) as best_success_rate,
                   AVG(quiz_generation_success_rate) as avg_success_rate,
                   MAX(quiz_quality_score) as best_quality,
                   COUNT(*) as evaluation_count,
                   MAX(date_evaluated) as last_evaluated
            FROM model_performance 
            GROUP BY model_name
            ORDER BY best_success_rate DESC
        """)
        
        results = cursor.fetchall()
        conn.close()
        
        comparison = {
            "models": [],
            "current_model": self.current_model,
            "evaluation_date": datetime.now().isoformat()
        }
        
        for row in results:
            comparison["models"].append({
                "model_name": row[0],
                "best_success_rate": row[1],
                "avg_success_rate": row[2],
                "best_quality": row[3],
                "evaluation_count": row[4],
                "last_evaluated": row[5],
                "is_current": row[0] == self.current_model
            })
        
        return comparison

    # (구) DPO 단일 파일 기반 파이프라인은 삭제되었습니다. 최근 N일 누적 파이프라인을 사용하세요.

    # === 신규: 최근 N일 DPO 집계 후 파이프라인 실행 ===
    def run_full_finetuning_pipeline_recent(self, days: int = 3, min_pairs: int = 30) -> Dict[str, Any]:
        """최근 N일간 DPO를 집계해 파인튜닝 실행. 성공 시 사용 데이터 해시를 기록."""
        pipeline_start = time.time()
        result = {
            "success": False,
            "job_id": None,
            "model_name": None,
            "error": None,
            "steps_completed": []
        }
        try:
            pairs, used_meta = self._collect_recent_unused_dpo_pairs(days)
            if len(pairs) < min_pairs:
                return {
                    "success": False,
                    "error": f"DPO 데이터 부족: {len(pairs)}/{min_pairs} (최근 {days}일)",
                    "pairs": len(pairs)
                }

            data_info = self._prepare_training_files_from_pairs(pairs)
            result["steps_completed"].append("data_preparation")

            self._validate_jsonl_file(data_info["train_file"])  # 업로드 전 검증
            self._validate_jsonl_file(data_info["val_file"])

            file_info = self.upload_training_files(data_info["train_file"], data_info["val_file"])
            result["steps_completed"].append("file_upload")

            job_id = self.start_finetuning(file_info["training_file_id"], file_info["validation_file_id"])
            result["job_id"] = job_id
            result["steps_completed"].append("finetuning_started")

            # 성공적으로 시작한 경우에만 사용 해시 기록
            self._mark_hashes_used(used_meta)

            result["success"] = True
            result["data_info"] = data_info
            result["processing_time"] = time.time() - pipeline_start
            return result
        except Exception as e:
            logger.error(f"최근 데이터 파인튜닝 파이프라인 실패: {e}")
            result["error"] = str(e)
            return result

    # === 내부 유틸: JSONL 검증, DPO 수집/중복제거, 파일 생성, 사용 해시 기록 ===
    def _validate_jsonl_file(self, path: str):
        try:
            count = 0
            with open(path, 'r', encoding='utf-8') as f:
                for i, line in enumerate(f, 1):
                    line = line.rstrip('\n')
                    if not line:
                        raise ValueError(f"{path}:{i} 빈 줄")
                    obj = json.loads(line)
                    if 'messages' not in obj or not isinstance(obj['messages'], list):
                        raise ValueError(f"{path}:{i} messages 필드 없음/형식 오류")
                    if not obj['messages'] or obj['messages'][-1].get('role') != 'assistant':
                        raise ValueError(f"{path}:{i} 마지막 role이 assistant 아님")
                    count += 1
            if count == 0:
                raise ValueError(f"{path}: 레코드 0개")
        except Exception as e:
            raise RuntimeError(f"JSONL 검증 실패: {path} - {e}")

    def _hash_dpo_pair(self, pair: Dict[str, Any]) -> str:
        base = (pair.get('prompt', '') + '||' + pair.get('chosen', '') + '||' + pair.get('rejected', '')).encode('utf-8')
        return hashlib.sha256(base).hexdigest()

    def _is_hash_used(self, h: str) -> bool:
        conn = sqlite3.connect(self.db_path)
        cursor = conn.cursor()
        cursor.execute("SELECT 1 FROM used_dpo_hashes WHERE hash = ?", (h,))
        row = cursor.fetchone()
        conn.close()
        return row is not None

    def _mark_hashes_used(self, used_meta: List[Dict[str, Any]]):
        if not used_meta:
            return
        conn = sqlite3.connect(self.db_path)
        cursor = conn.cursor()
        now = datetime.now().isoformat()
        for meta in used_meta:
            try:
                cursor.execute(
                    "INSERT OR IGNORE INTO used_dpo_hashes (hash, source_file, line_no, first_seen_at, used_at) VALUES (?, ?, ?, ?, ?)",
                    (meta['hash'], meta.get('source_file'), meta.get('line_no'), meta.get('first_seen_at', now), now)
                )
            except Exception:
                pass
        conn.commit()
        conn.close()

    def _collect_recent_unused_dpo_pairs(self, days: int = 3) -> (List[Dict[str, Any]], List[Dict[str, Any]]):
        tdm = TrainingDataManager()
        dpo_dir = tdm.dpo_data_dir
        cutoff = datetime.now() - timedelta(days=days)
        pairs: List[Dict[str, Any]] = []
        used_meta: List[Dict[str, Any]] = []

        for file_path in sorted(dpo_dir.glob("dpo_pairs_*.jsonl")):
            # 파일명에서 날짜 파싱
            try:
                date_str = file_path.stem.split('_')[-1]
                file_date = datetime.strptime(date_str, "%Y%m%d")
            except Exception:
                continue
            if file_date < cutoff:
                continue

            with open(file_path, 'r', encoding='utf-8') as f:
                for line_no, line in enumerate(f, 1):
                    if not line.strip():
                        continue
                    obj = json.loads(line)
                    h = self._hash_dpo_pair(obj)
                    if self._is_hash_used(h):
                        continue
                    # 수집 및 메타 기록
                    pairs.append(obj)
                    used_meta.append({
                        'hash': h,
                        'source_file': str(file_path),
                        'line_no': line_no,
                        'first_seen_at': datetime.now().isoformat()
                    })
        return pairs, used_meta

    def _prepare_training_files_from_pairs(self, pairs: List[Dict[str, Any]]) -> Dict[str, Any]:
        # 중복 제거 (동일 해시 제거)
        unique = []
        seen = set()
        for p in pairs:
            h = self._hash_dpo_pair(p)
            if h in seen:
                continue
            seen.add(h)
            unique.append(p)

        # DPO의 chosen을 SFT 메시지로 변환
        entries: List[Dict[str, Any]] = []
        for i, pair in enumerate(unique):
            prompt = pair["prompt"]
            chosen = pair["chosen"]
            entries.append({
                "messages": [
                    {"role": "system", "content": "당신은 교육용 퀴즈를 생성하는 전문가입니다. 반드시 유효한 JSON 형식으로만 응답하세요."},
                    {"role": "user", "content": prompt},
                    {"role": "assistant", "content": chosen}
                ]
            })

        # 90/10 분할
        train_entries: List[Dict[str, Any]] = []
        val_entries: List[Dict[str, Any]] = []
        for i, e in enumerate(entries):
            (val_entries if i % 10 == 0 else train_entries).append(e)

        timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
        train_file = self.jobs_dir / f"train_data_{timestamp}.jsonl"
        val_file = self.jobs_dir / f"val_data_{timestamp}.jsonl"

        with open(train_file, 'w', encoding='utf-8', newline='\n') as f:
            for e in train_entries:
                f.write(json.dumps(e, ensure_ascii=False) + '\n')
        with open(val_file, 'w', encoding='utf-8', newline='\n') as f:
            for e in val_entries:
                f.write(json.dumps(e, ensure_ascii=False) + '\n')

        logger.info(f"학습 파일 생성 완료: train={len(train_entries)}, val={len(val_entries)}")
        return {
            "train_file": str(train_file),
            "validation_file": str(val_file),
            "train_count": len(train_entries),
            "validation_count": len(val_entries)
        }
