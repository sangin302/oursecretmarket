"""
뉴스 관련 Pydantic 스키마
API 요청/응답 데이터 검증 및 직렬화를 위한 Pydantic 모델
"""
from pydantic import BaseModel, HttpUrl
from datetime import datetime
from typing import Optional, List
from enum import Enum


class NewsCategory(str, Enum):
    """뉴스 카테고리"""
    SECURITIES = "증권"
    REAL_ESTATES = "부동산"
    ECONOMIES = "경제"


class ArticleBase(BaseModel):
    """기사 기본 스키마 - 실제 DB 구조에 맞춤"""
    news_url: str
    title: str
    body: str
    summary: str
    news_date: datetime
    category: NewsCategory


class ArticleCreate(ArticleBase):
    """기사 생성 스키마"""
    pass


class ArticleUpdate(BaseModel):
    """기사 업데이트 스키마"""
    title: Optional[str] = None
    body: Optional[str] = None
    summary: Optional[str] = None
    category: Optional[NewsCategory] = None


class ArticleResponse(ArticleBase):
    """기사 응답 스키마"""
    id: int
    created_at: datetime
    updated_at: datetime
    
    class Config:
        from_attributes = True


class CrawlRequest(BaseModel):
    """크롤링 요청 스키마"""
    force: bool = False
    category: Optional[NewsCategory] = None


class CrawlResponse(BaseModel):
    """크롤링 응답 스키마"""
    status: str
    message: str
    articles_processed: int
    articles_saved: int
    duration: float
    textrank_success_rate: Optional[float] = None  # TextRank 성공률


class SummaryRequest(BaseModel):
    """요약 요청 스키마"""
    text: str
    method: Optional[str] = "textrank"  # "textrank" 또는 "simple"


class SummaryResponse(BaseModel):
    """요약 응답 스키마"""
    summary: str
    method_used: str
    original_length: int
    summary_length: int


class EducationalSummaryRequest(BaseModel):
    """교육용 요약 요청 스키마"""
    body: str
    summary: str
    category: Optional[str] = ""


class EducationalSummaryResponse(BaseModel):
    """교육용 요약 응답 스키마"""
    educational_summary: str
    category: str
    original_length: int
    summary_length: int
    educational_length: int


class HealthResponse(BaseModel):
    """헬스체크 응답 스키마"""
    ok: bool
    timestamp: datetime
    database_connected: bool
