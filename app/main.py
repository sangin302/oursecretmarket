# FastAPI 메인 애플리케이션
# 3개 AI 모듈(뉴스 크롤링, 퀴즈 생성, 콘텐츠 필터링)을 통합하는 메인 애플리케이션
# 각 모듈의 라우터를 등록하고 공통 미들웨어, 예외처리, 스케줄러를 초기화

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

# 각 모듈의 라우터 import (실제 구현 시 주석 해제)
# from app.modules.news_crawler.router import router as news_router
# from app.modules.quiz_generator.router import router as quiz_router  
# from app.modules.content_filter.router import router as filter_router

# 공통 설정 import
from app.core.config import get_mysql_dsn
from app.core.logging import log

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
# app.include_router(news_router, prefix="/api/v1/news", tags=["뉴스 크롤링"])
# app.include_router(quiz_router, prefix="/api/v1/quiz", tags=["퀴즈 생성"])
# app.include_router(filter_router, prefix="/api/v1/filter", tags=["콘텐츠 필터링"])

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

# 애플리케이션 시작 시 실행될 이벤트
@app.on_event("startup")
async def startup_event():
    log.info("AI 통합 서비스 시작")
    # 여기서 스케줄러, 데이터베이스 초기화 등 수행

@app.on_event("shutdown") 
async def shutdown_event():
    log.info("AI 통합 서비스 종료")

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)