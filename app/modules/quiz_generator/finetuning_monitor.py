"""
파인튜닝 모니터링 및 자동 모델 업데이트 시스템
주기적으로 파인튜닝 작업을 확인하고 완료 시 자동으로 모델을 업데이트
"""
import time
import logging
from typing import Dict, List, Optional
from datetime import datetime, timedelta
from pathlib import Path
import threading
import sqlite3

from app.modules.quiz_generator.finetuning_manager import FineTuningManager

logger = logging.getLogger(__name__)

class FineTuningMonitor:
    """파인튜닝 작업 모니터링 및 자동 업데이트"""
    
    def __init__(self, finetuning_manager: FineTuningManager):
        self.ft_manager = finetuning_manager
        self.is_monitoring = False
        self.monitor_thread = None
        self.check_interval = 300  # 5분마다 확인
        
    def start_monitoring(self):
        """모니터링 시작"""
        if self.is_monitoring:
            logger.warning("모니터링이 이미 실행 중입니다.")
            return
        
        self.is_monitoring = True
        self.monitor_thread = threading.Thread(target=self._monitor_loop, daemon=True)
        self.monitor_thread.start()
        logger.info("🔍 파인튜닝 모니터링 시작")
    
    def stop_monitoring(self):
        """모니터링 중지"""
        self.is_monitoring = False
        if self.monitor_thread:
            self.monitor_thread.join(timeout=10)
        logger.info("🛑 파인튜닝 모니터링 중지")
    
    def _monitor_loop(self):
        """모니터링 메인 루프"""
        while self.is_monitoring:
            try:
                self._check_pending_jobs()
                time.sleep(self.check_interval)
            except Exception as e:
                logger.error(f"모니터링 중 오류 발생: {e}")
                time.sleep(60)  # 오류 발생 시 1분 후 재시도
    
    def _check_pending_jobs(self):
        """대기 중인 파인튜닝 작업 확인"""
        try:
            # 실행 중인 작업 조회
            pending_jobs = self._get_pending_jobs()
            
            if not pending_jobs:
                return
            
            logger.info(f"🔍 {len(pending_jobs)}개의 대기 중인 파인튜닝 작업 확인 중...")
            
            for job in pending_jobs:
                job_id = job[0]
                model_name = job[1]
                
                try:
                    # 작업 상태 확인
                    status_info = self.ft_manager.check_finetuning_status(job_id)
                    
                    if status_info["status"] == "succeeded":
                        logger.info(f"✅ 파인튜닝 완료: {job_id}")
                        
                        # 새 모델로 자동 업데이트 시도
                        fine_tuned_model = status_info["fine_tuned_model"]
                        if fine_tuned_model:
                            success = self.ft_manager.auto_update_model(fine_tuned_model)
                            
                            if success:
                                logger.info(f"🎉 모델 자동 업데이트 성공: {fine_tuned_model}")
                                self._mark_job_active(job_id)
                            else:
                                logger.warning(f"⚠️ 모델 성능 미달로 업데이트 보류: {fine_tuned_model}")
                    
                    elif status_info["status"] == "failed":
                        logger.error(f"❌ 파인튜닝 실패: {job_id}")
                        self._update_job_status(job_id, "failed")
                    
                    elif status_info["status"] in ["running", "pending"]:
                        logger.info(f"⏳ 파인튜닝 진행 중: {job_id} ({status_info['status']})")
                    
                except Exception as e:
                    logger.error(f"작업 {job_id} 상태 확인 실패: {e}")
            
        except Exception as e:
            logger.error(f"대기 중인 작업 확인 실패: {e}")
    
    def _get_pending_jobs(self) -> List[tuple]:
        """대기 중인 파인튜닝 작업 조회"""
        conn = sqlite3.connect(self.ft_manager.db_path)
        cursor = conn.cursor()
        
        cursor.execute("""
            SELECT job_id, model_name, status, created_at
            FROM finetuning_jobs 
            WHERE status IN ('running', 'pending', 'validating_files', 'queued')
            ORDER BY created_at DESC
        """)
        
        results = cursor.fetchall()
        conn.close()
        
        return results
    
    def _mark_job_active(self, job_id: str):
        """작업을 활성 상태로 표시"""
        conn = sqlite3.connect(self.ft_manager.db_path)
        cursor = conn.cursor()
        
        # 기존 활성 작업들을 비활성화
        cursor.execute("UPDATE finetuning_jobs SET is_active = FALSE")
        
        # 현재 작업을 활성화
        cursor.execute("""
            UPDATE finetuning_jobs 
            SET is_active = TRUE, status = 'succeeded'
            WHERE job_id = ?
        """, (job_id,))
        
        conn.commit()
        conn.close()
        
        logger.info(f"활성 모델 설정: {job_id}")
    
    def _update_job_status(self, job_id: str, status: str):
        """작업 상태 업데이트"""
        conn = sqlite3.connect(self.ft_manager.db_path)
        cursor = conn.cursor()
        
        cursor.execute("""
            UPDATE finetuning_jobs 
            SET status = ?
            WHERE job_id = ?
        """, (status, job_id))
        
        conn.commit()
        conn.close()
    
    def get_monitoring_status(self) -> Dict:
        """모니터링 상태 정보"""
        return {
            "is_monitoring": self.is_monitoring,
            "check_interval": self.check_interval,
            "pending_jobs": len(self._get_pending_jobs()),
            "current_model": self.ft_manager.current_model,
            "last_check": datetime.now().isoformat()
        }

class AutoFineTuningSystem:
    """완전 자동화된 파인튜닝 시스템"""
    
    def __init__(self):
        self.ft_manager = FineTuningManager()
        self.monitor = FineTuningMonitor(self.ft_manager)
        
    def start_system(self):
        """자동 파인튜닝 시스템 시작"""
        logger.info("🚀 자동 파인튜닝 시스템 시작")
        
        # 모니터링 시작
        self.monitor.start_monitoring()
        
        # 시스템 상태 로그
        status = self.get_system_status()
        logger.info(f"시스템 상태: {status}")
    
    def stop_system(self):
        """자동 파인튜닝 시스템 중지"""
        logger.info("🛑 자동 파인튜닝 시스템 중지")
        self.monitor.stop_monitoring()
    
    def trigger_finetuning_if_ready(self, dpo_file_path: str) -> Dict:
        """최근 3일 누적 데이터 기준으로 자동 파인튜닝 실행"""
        try:
            # 최근 파인튜닝 확인 (중복 방지)
            recent_jobs = self._get_recent_jobs(hours=6)
            if recent_jobs:
                return {
                    "triggered": False,
                    "reason": "최근 6시간 내 파인튜닝 작업이 있음",
                    "recent_jobs": len(recent_jobs)
                }

            # 최근 3일 누적 데이터로 파이프라인 실행 (내부에서 데이터 부족 시 에러 반환)
            result = self.ft_manager.run_full_finetuning_pipeline_recent(days=3, min_pairs=30)

            if result.get("success"):
                logger.info(f"""
                🚀 자동 파인튜닝 트리거 성공!

                🆔 작업 ID: {result['job_id']}
                ⏱️ 소요 시간: {result.get('processing_time', 0):.1f}초

                🔍 모니터링이 자동으로 진행 상황을 추적합니다.
                ✅ 완료 시 성능 평가 후 자동 모델 업데이트됩니다.
                """)

                return {
                    "triggered": True,
                    "job_id": result["job_id"],
                    "result": result
                }
            else:
                return {
                    "triggered": False,
                    "reason": result.get("error", "파인튜닝 시작 실패"),
                    "result": result
                }

        except Exception as e:
            logger.error(f"자동 파인튜닝 트리거 실패: {e}")
            return {
                "triggered": False,
                "reason": f"오류 발생: {str(e)}"
            }
    
    def _get_recent_jobs(self, hours: int = 6) -> List:
        """최근 N시간 내 파인튜닝 작업 조회"""
        conn = sqlite3.connect(self.ft_manager.db_path)
        cursor = conn.cursor()
        
        cutoff_time = (datetime.now() - timedelta(hours=hours)).isoformat()
        
        cursor.execute("""
            SELECT job_id, created_at, status
            FROM finetuning_jobs 
            WHERE created_at > ?
            ORDER BY created_at DESC
        """, (cutoff_time,))
        
        results = cursor.fetchall()
        conn.close()
        
        return results
    
    def get_system_status(self) -> Dict:
        """전체 시스템 상태 조회"""
        try:
            monitor_status = self.monitor.get_monitoring_status()
            ft_status = self.ft_manager.get_performance_comparison()
            
            return {
                "monitoring": monitor_status,
                "current_model": self.ft_manager.current_model,
                "total_models": len(ft_status["models"]),
                "system_uptime": datetime.now().isoformat(),
                "auto_finetuning": True
            }
            
        except Exception as e:
            logger.error(f"시스템 상태 조회 실패: {e}")
            return {
                "error": str(e),
                "system_uptime": datetime.now().isoformat()
            }
    
    def force_model_evaluation(self, model_name: str) -> Dict:
        """특정 모델 강제 성능 평가"""
        try:
            test_cases = self.ft_manager._generate_test_cases()
            performance = self.ft_manager.evaluate_model_performance(model_name, test_cases)
            
            return {
                "model_name": model_name,
                "performance": {
                    "success_rate": performance.quiz_generation_success_rate,
                    "quality_score": performance.quiz_quality_score,
                    "json_parsing_rate": performance.json_parsing_success_rate,
                    "avg_response_time": performance.avg_response_time
                },
                "evaluation_date": performance.date_evaluated.isoformat()
            }
            
        except Exception as e:
            logger.error(f"모델 평가 실패: {e}")
            return {"error": str(e)}

# 글로벌 자동 파인튜닝 시스템 인스턴스
_auto_ft_system = None

def get_auto_finetuning_system() -> AutoFineTuningSystem:
    """자동 파인튜닝 시스템 싱글톤"""
    global _auto_ft_system
    if _auto_ft_system is None:
        _auto_ft_system = AutoFineTuningSystem()
    return _auto_ft_system
