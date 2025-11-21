"""
퀴즈 학습 데이터 관리 (JSONL 형태)
GPT-4o Fine-tuning을 위한 학습 데이터 수집 및 관리
"""
import os
import json
import uuid
from datetime import datetime
from pathlib import Path
from typing import List, Dict, Any
import logging

from app.modules.quiz_generator.schemas import QuizItem, QualityScore

logger = logging.getLogger(__name__)

class TrainingDataManager:
    """퀴즈 학습 데이터 JSONL 관리자"""
    
    def __init__(self, base_dir: str = None):
        if base_dir is None:
            # 현재 파일 위치에서 training_data 폴더 생성
            current_dir = Path(__file__).parent
            base_dir = current_dir / "training_data"
        
        self.base_dir = Path(base_dir)
        self.base_dir.mkdir(exist_ok=True)
        
        # 디렉토리 구조 생성
        self.all_data_dir = self.base_dir / "all_quizzes"
        self.good_data_dir = self.base_dir / "good_quizzes"
        self.bad_data_dir = self.base_dir / "bad_quizzes"
        self.dpo_data_dir = self.base_dir / "dpo_pairs"
        
        for dir_path in [self.all_data_dir, self.good_data_dir, self.bad_data_dir, self.dpo_data_dir]:
            dir_path.mkdir(exist_ok=True)
    
    def save_quiz_training_data(self, 
                               quiz: QuizItem, 
                               quality_score: QualityScore, 
                               news_summary: str,
                               news_title: str = "") -> str:
        """
        퀴즈 학습 데이터를 JSONL 파일에 저장
        
        Args:
            quiz: 생성된 퀴즈
            quality_score: 품질 평가 점수
            news_summary: 뉴스 요약
            news_title: 뉴스 제목 (선택사항)
            
        Returns:
            str: 저장된 퀴즈 ID (UUID)
        """
        try:
            quiz_id = str(uuid.uuid4())
            timestamp = datetime.now()
            
            # OpenAI Fine-tuning 형태로 데이터 구성
            training_data = {
                "messages": [
                    {
                        "role": "system", 
                        "content": "당신은 뉴스 기반 퀴즈 생성 전문가입니다. 주어진 뉴스 요약을 바탕으로 교육적 가치가 높은 퀴즈를 생성해야 합니다."
                    },
                    {
                        "role": "user",
                        "content": self._create_user_prompt(news_summary, quiz.type.value)
                    },
                    {
                        "role": "assistant",
                        "content": self._create_assistant_response(quiz)
                    }
                ],
                "metadata": {
                    "quiz_id": quiz_id,
                    "news_id": quiz.news_id,
                    "news_title": news_title,
                    "quiz_type": quiz.type.value,
                    "quality_score": {
                        "total": quality_score.total_score,
                        "bloom": quality_score.bloom_score,
                        "coverage": quality_score.coverage_score,
                        "distractor": quality_score.distractor_score,
                        "is_qualified": quality_score.is_qualified
                    },
                    "label": "good" if quality_score.is_qualified else "bad",
                    "created_at": timestamp.isoformat()
                }
            }
            
            # 파일명 생성 (날짜별)
            date_str = timestamp.strftime("%Y%m%d")
            
            # 모든 데이터 저장
            self._append_to_jsonl(
                self.all_data_dir / f"quiz_training_{date_str}.jsonl",
                training_data
            )
            
            # 품질별 분류 저장
            if quality_score.is_qualified:
                self._append_to_jsonl(
                    self.good_data_dir / f"good_quizzes_{date_str}.jsonl",
                    training_data
                )
                logger.info(f"좋은 퀴즈 저장: {quiz_id} (점수: {quality_score.total_score:.1f})")
            else:
                self._append_to_jsonl(
                    self.bad_data_dir / f"bad_quizzes_{date_str}.jsonl",
                    training_data
                )
                logger.info(f"나쁜 퀴즈 저장: {quiz_id} (점수: {quality_score.total_score:.1f})")
            
            return quiz_id
            
        except Exception as e:
            logger.error(f"학습 데이터 저장 실패: {e}")
            return ""
    
    def _create_user_prompt(self, news_summary: str, quiz_type: str) -> str:
        """사용자 프롬프트 생성"""
        if quiz_type == "객관식":
            return f"""다음 뉴스 요약을 바탕으로 객관식 퀴즈 1개를 생성해주세요.

뉴스 요약:
{news_summary}

요구사항:
1. 4지선다 객관식 문제
2. 정답은 반드시 뉴스 내용에 근거해야 함
3. 오답은 그럴듯하지만 틀린 내용
4. 중고등학생 수준의 어휘 사용
5. 난이도: 중급 수준 (너무 쉽거나 어렵지 않게)

출력 형식 (JSON):"""
        else:
            return f"""다음 뉴스 요약을 바탕으로 주관식 퀴즈 1개를 생성해주세요.

뉴스 요약:
{news_summary}

요구사항:
1. 서술형/단답형 주관식 문제
2. 정답은 반드시 뉴스 내용에 근거해야 함
3. 중고등학생이 답할 수 있는 수준
4. 정답은 핵심 키워드나 짧은 문장으로
5. 난이도: 중급 수준 (너무 쉽거나 어렵지 않게)

출력 형식 (JSON):"""
    
    def _create_assistant_response(self, quiz: QuizItem) -> str:
        """어시스턴트 응답 생성"""
        response_data = {
            "question": quiz.question,
            "type": quiz.type.value,
            "answer": quiz.answer,
            "explanation": quiz.explanation
        }
        
        # 객관식인 경우 선택지 추가
        if quiz.choices:
            response_data["choices"] = quiz.choices
        
        return json.dumps(response_data, ensure_ascii=False, indent=2)
    
    def _append_to_jsonl(self, file_path: Path, data: Dict[str, Any]):
        """JSONL 파일에 데이터 추가"""
        try:
            with open(file_path, 'a', encoding='utf-8') as f:
                json.dump(data, f, ensure_ascii=False)
                f.write('\n')
        except Exception as e:
            logger.error(f"JSONL 파일 쓰기 실패 ({file_path}): {e}")
    
    def create_dpo_pairs(self, date_str: str = None) -> str:
        """
        DPO (Direct Preference Optimization) 쌍 데이터 생성
        같은 뉴스에서 생성된 좋은/나쁜 퀴즈 쌍을 찾아서 DPO 형태로 저장
        """
        try:
            if date_str is None:
                date_str = datetime.now().strftime("%Y%m%d")
            
            # 좋은/나쁜 퀴즈 로드
            good_file = self.good_data_dir / f"good_quizzes_{date_str}.jsonl"
            bad_file = self.bad_data_dir / f"bad_quizzes_{date_str}.jsonl"
            
            if not good_file.exists() or not bad_file.exists():
                logger.warning(f"DPO 쌍 생성 실패: 필요한 파일이 없음 ({date_str})")
                return ""
            
            good_quizzes = self._load_jsonl(good_file)
            bad_quizzes = self._load_jsonl(bad_file)
            
            # 뉴스 ID별로 그룹화
            good_by_news = {}
            bad_by_news = {}
            
            for quiz in good_quizzes:
                news_id = quiz['metadata']['news_id']
                if news_id not in good_by_news:
                    good_by_news[news_id] = []
                good_by_news[news_id].append(quiz)
            
            for quiz in bad_quizzes:
                news_id = quiz['metadata']['news_id']
                if news_id not in bad_by_news:
                    bad_by_news[news_id] = []
                bad_by_news[news_id].append(quiz)
            
            # DPO 쌍 생성
            dpo_pairs = []
            for news_id in good_by_news:
                if news_id in bad_by_news:
                    for good_quiz in good_by_news[news_id]:
                        for bad_quiz in bad_by_news[news_id]:
                            # 같은 타입의 퀴즈끼리만 쌍 생성
                            if good_quiz['metadata']['quiz_type'] == bad_quiz['metadata']['quiz_type']:
                                dpo_pair = {
                                    "prompt": good_quiz['messages'][1]['content'],  # user prompt
                                    "chosen": good_quiz['messages'][2]['content'],   # good response
                                    "rejected": bad_quiz['messages'][2]['content'], # bad response
                                    "metadata": {
                                        "news_id": news_id,
                                        "quiz_type": good_quiz['metadata']['quiz_type'],
                                        "good_score": good_quiz['metadata']['quality_score']['total'],
                                        "bad_score": bad_quiz['metadata']['quality_score']['total'],
                                        "created_at": datetime.now().isoformat()
                                    }
                                }
                                dpo_pairs.append(dpo_pair)
            
            # DPO 파일 저장
            if dpo_pairs:
                dpo_file = self.dpo_data_dir / f"dpo_pairs_{date_str}.jsonl"
                for pair in dpo_pairs:
                    self._append_to_jsonl(dpo_file, pair)
                
                logger.info(f"DPO 쌍 {len(dpo_pairs)}개 생성: {dpo_file}")
                return str(dpo_file)
            else:
                logger.warning(f"DPO 쌍을 생성할 수 없음: 적절한 좋은/나쁜 퀴즈 쌍이 없음")
                return ""
                
        except Exception as e:
            logger.error(f"DPO 쌍 생성 실패: {e}")
            return ""
    
    def _load_jsonl(self, file_path: Path) -> List[Dict[str, Any]]:
        """JSONL 파일 로드"""
        try:
            data = []
            with open(file_path, 'r', encoding='utf-8') as f:
                for line in f:
                    if line.strip():
                        data.append(json.loads(line))
            return data
        except Exception as e:
            logger.error(f"JSONL 파일 로드 실패 ({file_path}): {e}")
            return []
    
    def get_statistics(self) -> Dict[str, Any]:
        """학습 데이터 통계 조회"""
        try:
            stats = {
                "total_files": 0,
                "total_quizzes": 0,
                "good_quizzes": 0,
                "bad_quizzes": 0,
                "dpo_pairs": 0,
                "latest_date": None,
                "file_info": []
            }
            
            # 전체 퀴즈 파일 확인
            for file_path in self.all_data_dir.glob("*.jsonl"):
                quizzes = self._load_jsonl(file_path)
                file_info = {
                    "file": file_path.name,
                    "count": len(quizzes),
                    "type": "all"
                }
                stats["file_info"].append(file_info)
                stats["total_files"] += 1
                stats["total_quizzes"] += len(quizzes)
            
            # 좋은 퀴즈 파일 확인
            for file_path in self.good_data_dir.glob("*.jsonl"):
                quizzes = self._load_jsonl(file_path)
                stats["good_quizzes"] += len(quizzes)
            
            # 나쁜 퀴즈 파일 확인
            for file_path in self.bad_data_dir.glob("*.jsonl"):
                quizzes = self._load_jsonl(file_path)
                stats["bad_quizzes"] += len(quizzes)
            
            # DPO 쌍 파일 확인
            for file_path in self.dpo_data_dir.glob("*.jsonl"):
                pairs = self._load_jsonl(file_path)
                stats["dpo_pairs"] += len(pairs)
            
            return stats
            
        except Exception as e:
            logger.error(f"통계 조회 실패: {e}")
            return {}
    
    def cleanup_old_files(self, days_to_keep: int = 30):
        """오래된 파일 정리"""
        try:
            from datetime import datetime, timedelta
            cutoff_date = datetime.now() - timedelta(days=days_to_keep)
            
            for directory in [self.all_data_dir, self.good_data_dir, self.bad_data_dir, self.dpo_data_dir]:
                for file_path in directory.glob("*.jsonl"):
                    file_date = datetime.fromtimestamp(file_path.stat().st_mtime)
                    if file_date < cutoff_date:
                        file_path.unlink()
                        logger.info(f"오래된 파일 삭제: {file_path}")
                        
        except Exception as e:
            logger.error(f"파일 정리 실패: {e}")
