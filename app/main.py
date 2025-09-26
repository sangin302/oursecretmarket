# FastAPI 메인 애플리케이션
# 3개 AI 모듈(뉴스 크롤링, 퀴즈 생성, 콘텐츠 필터링)을 통합하는 메인 애플리케이션
# 각 모듈의 라우터를 등록하고 공통 미들웨어, 예외처리, 스케줄러를 초기화

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

# 각 모듈의 라우터 import (실제 구현 시 주석 해제)
from app.modules.news_crawler.router import router as news_router
from app.modules.news_crawler.monitoring_router import router as monitoring_router
from app.modules.quiz_generator.router import router as quiz_router  
from app.modules.content_filter.router import router as filter_router

# 공통 설정 import
import os
from dotenv import load_dotenv
from app.core.config import get_mysql_dsn
from app.core.logging import log

# .env 파일 로드
load_dotenv()

# 스케줄러 import
from apscheduler.schedulers.asyncio import AsyncIOScheduler
from apscheduler.triggers.cron import CronTrigger
import pytz

# FastAPI 앱 생성
app = FastAPI(
    title="AI 통합 서비스 API",
    description="뉴스 크롤링, 퀴즈 생성, 콘텐츠 필터링을 제공하는 AI 통합 서비스",
    version="1.0.0"
)

# CORS 미들웨어 설정
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],  # 실제 운영시에는 특정 도메인으로 제한
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# 각 모듈의 라우터 등록 (실제 구현 시 주석 해제)
app.include_router(news_router, prefix="/api/v1/news", tags=["뉴스 크롤링"])
app.include_router(monitoring_router, prefix="/api/v1/news/monitoring", tags=["모니터링"])
app.include_router(quiz_router, tags=["퀴즈 생성"])
app.include_router(filter_router, prefix="/api/v1/filter", tags=["콘텐츠 필터링"])

@app.get("/")
async def root():
    """루트 엔드포인트 - API 정보 반환"""
    return {
        "message": "AI 통합 서비스 API",
        "services": [
            "뉴스 크롤링 (/api/v1/news/)",
            "퀴즈 생성 (/api/v1/quiz/)", 
            "콘텐츠 필터링 (/api/v1/filter/)"
        ]
    }

@app.get("/health")
async def health_check():
    """전체 시스템 헬스체크"""
    try:
        # 데이터베이스 연결 확인
        db_dsn = get_mysql_dsn()
        log.info("시스템 헬스체크 성공")
        return {"status": "healthy", "database": "connected"}
    except Exception as e:
        log.error(f"시스템 헬스체크 실패: {e}")
        return {"status": "unhealthy", "error": str(e)}

from app.modules.news_crawler.service import NewsCrawlerService
from app.modules.quiz_generator.scheduler import get_scheduler, start_quiz_scheduler, stop_quiz_scheduler
from app.modules.quiz_generator.startup import initialize_quiz_system, shutdown_quiz_system
from app.core.database import SessionLocal

# 글로벌 스케줄러
scheduler = AsyncIOScheduler(timezone=pytz.timezone("Asia/Seoul"))

def run_scheduled_crawl():
    """스케줄된 크롤링 실행"""
    log.info("스케줄된 뉴스 크롤링 시작")
    
    try:
        db = SessionLocal()
        service = NewsCrawlerService()
        result = service.crawl_daily_news(db, force=True)
        db.close()
        
        log.info(f"스케줄된 크롤링 완료: {result.articles_saved}개 기사 저장")
        
    except Exception as e:
        log.error(f"스케줄된 크롤링 실패: {e}")
        import traceback
        log.error(f"상세 오류: {traceback.format_exc()}")

# 애플리케이션 시작 시 실행될 이벤트
@app.on_event("startup")
async def startup_event():
    log.info("AI 통합 서비스 시작")

    try:
        # 스케줄러 시작
        hour = int(os.getenv("SCHED_HOUR"))
        minute = int(os.getenv("SCHED_MINUTE"))

        scheduler.add_job(
            run_scheduled_crawl,
            CronTrigger(hour=hour, minute=minute, timezone=pytz.timezone("Asia/Seoul")),
            id="daily_news_crawl",
            replace_existing=True
        )

        # 개발/테스트 모드 옵션들
        if os.getenv("RUN_CRAWL_ON_STARTUP", "false").lower() == "true":
            log.info("개발 모드: 시작 시 즉시 크롤링 실행")
            scheduler.add_job(
                run_scheduled_crawl,
                'date',  # 한 번만 실행
                id="startup_crawl",
                replace_existing=True
            )

        # 테스트 모드: 1분 후 실행
        if os.getenv("TEST_CRAWL_1MIN", "false").lower() == "true":
            from datetime import datetime, timedelta
            run_time = datetime.now(pytz.timezone("Asia/Seoul")) + timedelta(minutes=1)
            log.info(f"테스트 모드: 1분 후 크롤링 실행 ({run_time.strftime('%H:%M:%S')})")
            scheduler.add_job(
                run_scheduled_crawl,
                'date',
                run_date=run_time,
                id="test_crawl",
                replace_existing=True
            )

        scheduler.start()
        log.info(f"뉴스 크롤링 스케줄러 시작: 매일 {hour:02d}:{minute:02d} (KST)")

        # ChromaDB 콘텐츠 필터링 서비스 초기화
        try:
            log.info("ChromaDB 콘텐츠 필터링 서비스 초기화 시작")
            from app.modules.content_filter.router import get_filter_service
            filter_service = get_filter_service()

            if filter_service is not None:
                log.info("ChromaDB 콘텐츠 필터링 서비스 초기화 성공")
                # 통계 정보 출력
                if filter_service.vector_store is not None:
                    stats = filter_service.vector_store.get_collection_stats()
                    log.info(f"ChromaDB 데이터: 욕설 {stats['profanity_count']}개, 정책 {stats['policy_count']}개 청크")
                else:
                    log.warning("VectorStore는 초기화되지 않았지만 서비스는 사용 가능")
            else:
                log.warning("ChromaDB 콘텐츠 필터링 서비스 초기화 실패 - 필터링 기능 비활성화")
                log.warning("다른 AI 서비스(뉴스, 퀴즈)는 정상 작동합니다")

        except Exception as filter_err:
            log.error(f"ChromaDB 콘텐츠 필터링 서비스 초기화 실패: {filter_err}")
            log.warning("ChromaDB 관련 에러 - 필터링 기능만 비활성화되며 다른 서비스는 정상 작동합니다")
            import traceback
            log.error(f"ChromaDB 에러 상세: {traceback.format_exc()}")

        # 퀴즈 생성 스케줄러 시작
        try:
            start_quiz_scheduler()
            log.info("퀴즈 생성 스케줄러 시작: 매일 오전 9시")

            # 자동 파인튜닝 시스템 초기화
            initialize_quiz_system()
            log.info("자동 파인튜닝 시스템 초기화 완료")
        except Exception as quiz_err:
            log.error(f"퀴즈 스케줄러 시작 실패: {quiz_err}")

        # 현재 등록된 작업 목록 출력
        jobs = scheduler.get_jobs()
        log.info(f"등록된 APScheduler 작업: {len(jobs)}개")
        for job in jobs:
            log.info(f"  - {job.id}: {job.next_run_time}")

    except Exception as e:
        log.error(f"스케줄러 초기화 실패: {e}")

@app.on_event("shutdown") 
async def shutdown_event():
    log.info("AI 통합 서비스 종료")
    
    # 퀴즈 스케줄러 종료
    try:
        stop_quiz_scheduler()
        log.info("퀴즈 스케줄러 종료")
        
        # 자동 파인튜닝 시스템 종료
        shutdown_quiz_system()
        log.info("자동 파인튜닝 시스템 종료")
    except Exception as e:
        log.error(f"퀴즈 스케줄러 종료 실패: {e}")
    
    # APScheduler 종료
    if scheduler.running:
        scheduler.shutdown()
        log.info("APScheduler 종료")

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)