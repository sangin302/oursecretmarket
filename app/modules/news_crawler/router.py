"""
/api/v1/news/* 엔드포인트
뉴스 크롤링 관련 API 라우터 - 수동 실행, 기사 조회, 헬스체크 등
"""
from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session
from typing import List
from datetime import datetime

from ...core.database import get_db
from ...shared.exceptions import NewsNotFoundException, CrawlingFailedException
from .models import Article
from .schemas import CrawlRequest, CrawlResponse, ArticleResponse, HealthResponse, SummaryRequest, SummaryResponse, EducationalSummaryRequest, EducationalSummaryResponse
from .service import NewsCrawlerService
from .validators import NewsValidator

router = APIRouter(tags=["news"])


@router.get("/health", response_model=HealthResponse)
async def health_check(db: Session = Depends(get_db)):
    """헬스체크"""
    try:
        # DB 연결 테스트
        db.execute("SELECT 1")
        db_connected = True
    except Exception:
        db_connected = False
    
    return HealthResponse(
        ok=True,
        timestamp=datetime.utcnow(),
        database_connected=db_connected
    )


@router.post("/crawl", 
    response_model=CrawlResponse,
    summary="뉴스 크롤링 실행",
    description="서울경제 RSS에서 뉴스를 수집하여 데이터베이스에 저장합니다."
)
async def crawl_news(
    request: CrawlRequest = CrawlRequest(),
    db: Session = Depends(get_db)
):
    """뉴스 크롤링 실행"""
    try:
        # 요청 검증
        request = NewsValidator.validate_crawl_request(request)
        
        service = NewsCrawlerService()
        result = service.crawl_daily_news(db, force=request.force)
        return result
    except Exception as e:
        raise CrawlingFailedException(str(e))


@router.get("/articles", response_model=List[ArticleResponse])
async def get_articles(
    limit: int = 10,
    offset: int = 0,
    category: str = None,
    db: Session = Depends(get_db)
):
    """기사 목록 조회"""
    query = db.query(Article)
    
    if category:
        query = query.filter(Article.category == category)
    
    articles = query.order_by(Article.created_at.desc()).offset(offset).limit(limit).all()
    return articles


@router.get("/articles/{article_id}", 
    response_model=ArticleResponse,
    summary="개별 기사 조회",
    description="기사 ID로 특정 기사의 상세 정보를 조회합니다."
)
async def get_article(article_id: int, db: Session = Depends(get_db)):
    """개별 기사 조회"""
    article = db.query(Article).filter(Article.id == article_id).first()
    if not article:
        raise NewsNotFoundException(article_id)
    return article


@router.post("/summarize", 
    response_model=SummaryResponse,
    summary="텍스트 요약",
    description="TextRank 알고리즘을 사용하여 텍스트를 요약합니다."
)
async def summarize_text(request: SummaryRequest):
    """텍스트 요약 API"""
    try:
        # 요청 검증
        request = NewsValidator.validate_summary_request(request)
        
        service = NewsCrawlerService()
        
        # 요약 방식에 따라 다른 메소드 호출
        if request.method == "textrank":
            summary = service._textrank_summary(request.text)
            method_used = "textrank"
            
            # TextRank 실패 시 백업 방식 사용
            if not summary:
                summary = service._simple_summary(request.text)
                method_used = "simple (textrank fallback)"
        else:
            summary = service._simple_summary(request.text)
            method_used = "simple"
        
        return SummaryResponse(
            summary=summary,
            method_used=method_used,
            original_length=len(request.text),
            summary_length=len(summary)
        )
        
    except Exception as e:
        raise HTTPException(status_code=400, detail=f"요약 생성 실패: {str(e)}")


@router.post("/educational-summary", 
    response_model=EducationalSummaryResponse,
    summary="교육용 요약 생성",
    description="기사 본문과 TextRank 요약을 기반으로 교육용 AI 요약을 생성합니다."
)
async def generate_educational_summary(request: EducationalSummaryRequest):
    """교육용 요약 생성 API"""
    try:
        service = NewsCrawlerService()
        
        # 교육용 요약 생성 (현재는 프롬프트만 반환)
        educational_summary = service.generate_educational_summary(
            body=request.body,
            summary=request.summary,
            category=request.category
        )
        
        return EducationalSummaryResponse(
            educational_summary=educational_summary,
            category=request.category,
            original_length=len(request.body),
            summary_length=len(request.summary),
            educational_length=len(educational_summary)
        )
        
    except Exception as e:
        raise HTTPException(status_code=400, detail=f"교육용 요약 생성 실패: {str(e)}")
