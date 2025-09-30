"""
퀴즈 생성 스케줄러
매일 자동으로 퀴즈를 생성하는 백그라운드 스케줄러
"""
import schedule
import time
import logging
import threading
from datetime import datetime
from typing import Optional

from app.modules.quiz_generator.service import NewsQuizGeneratorService
from app.core.database import SessionLocal

# 로깅 설정
logger = logging.getLogger(__name__)

class QuizScheduler:
    """퀴즈 생성 스케줄러"""
    
    def __init__(self):
        self.service = NewsQuizGeneratorService()
        self.is_running = False
        self.scheduler_thread: Optional[threading.Thread] = None
    
    def daily_quiz_job(self):
        """매일 실행되는 퀴즈 생성 작업"""
        try:
            logger.info("=== 일일 퀴즈 생성 작업 시작 ===")
            start_time = datetime.now()
            
            # 데이터베이스 세션 생성
            db = SessionLocal()
            try:
                # 퀴즈 생성 실행 (7개 뉴스에서 21개 퀴즈 생성)
                result = self.service.generate_daily_quizzes(db, target_count=21)
                
                end_time = datetime.now()
                duration = (end_time - start_time).total_seconds()
                
                logger.info(f"=== 일일 퀴즈 생성 작업 완료 ===")
                logger.info(f"소요 시간: {duration:.2f}초")
                logger.info(f"처리된 뉴스: {result.news_processed}개")
                logger.info(f"생성된 퀴즈: {result.generated}개")
                logger.info(f"품질 통과: {result.qualified}개") 
                logger.info(f"저장된 퀴즈: {result.saved}개")
                logger.info(f"성공률: {result.success_rate:.1f}%")
                
            finally:
                db.close()
            
        except Exception as e:
            logger.error(f"일일 퀴즈 생성 작업 실패: {e}")
    
    def start_scheduler(self):
        """스케줄러 시작"""
        if self.is_running:
            logger.warning("스케줄러가 이미 실행 중입니다.")
            return
        
        # 매일 오전 9시에 퀴즈 생성 작업 실행
        # schedule.every().day.at("09:00").do(self.daily_quiz_job)
        
        # 3일마다 파인튜닝 작업 실행 (월/목)
        # schedule.every().monday.at("10:00").do(self.manual_finetuning_job)
        # schedule.every().thursday.at("10:00").do(self.manual_finetuning_job)
        
        # 테스트용: 매 1분마다 실행 (운영에서는 제거)
        # schedule.every(1).minutes.do(self.daily_quiz_job)
        
        self.is_running = True
        logger.info("퀴즈 생성 스케줄러가 시작되었습니다.")
        # logger.info("매일 오전 9시에 퀴즈 생성 작업이 실행됩니다.")
        # logger.info("매주 (월/목) 오전 10시에 파인튜닝 작업이 실행됩니다.")
        
        # 별도 스레드에서 스케줄러 실행
        self.scheduler_thread = threading.Thread(target=self._run_scheduler, daemon=True)
        self.scheduler_thread.start()
    
    def _run_scheduler(self):
        """스케줄러 실행 루프"""
        while self.is_running:
            schedule.run_pending()
            time.sleep(60)  # 1분마다 체크
    
    def stop_scheduler(self):
        """스케줄러 중지"""
        self.is_running = False
        schedule.clear()
        logger.info("퀴즈 생성 스케줄러가 중지되었습니다.")
    
    def manual_finetuning_job(self):
        """3일마다 실행되는 파인튜닝 작업"""
        try:
            logger.info("=== 3일 주기 파인튜닝 작업 시작 ===")
            start_time = datetime.now()
            
            # 수동 파인튜닝 실행 (최근 3일 데이터)
            result = self.service.manual_finetuning_trigger(days=3, min_pairs=30)
            
            end_time = datetime.now()
            duration = (end_time - start_time).total_seconds()
            
            if result.get("success"):
                logger.info(f"=== 파인튜닝 작업 시작 완료 ===")
                logger.info(f"소요 시간: {duration:.2f}초")
                logger.info(f"작업 ID: {result.get('job_id')}")
            else:
                logger.warning(f"파인튜닝 작업 실패: {result.get('error')}")
                
        except Exception as e:
            logger.error(f"3일 주기 파인튜닝 작업 실패: {e}")
    
    def run_manual_job(self):
        """수동으로 퀴즈 생성 작업 실행"""
        logger.info("수동 퀴즈 생성 작업을 시작합니다.")
        self.daily_quiz_job()
        
    def run_manual_finetuning(self):
        """수동으로 파인튜닝 작업 실행"""
        logger.info("수동 파인튜닝 작업을 시작합니다.")
        self.manual_finetuning_job()

# 전역 스케줄러 인스턴스
_scheduler_instance: Optional[QuizScheduler] = None

def get_scheduler() -> QuizScheduler:
    """스케줄러 싱글톤 인스턴스 반환"""
    global _scheduler_instance
    if _scheduler_instance is None:
        _scheduler_instance = QuizScheduler()
    return _scheduler_instance

def start_quiz_scheduler():
    """퀴즈 스케줄러 시작 (애플리케이션 시작시 호출)"""
    scheduler = get_scheduler()
    scheduler.start_scheduler()

def stop_quiz_scheduler():
    """퀴즈 스케줄러 중지 (애플리케이션 종료시 호출)"""
    global _scheduler_instance
    if _scheduler_instance:
        _scheduler_instance.stop_scheduler()
        _scheduler_instance = None
