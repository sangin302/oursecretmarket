"""
뉴스 크롤링 시스템 인터페이스 정의

이 파일은 뉴스 크롤링 시스템에서 실제로 사용되는 모든 클래스와 메소드에 대한
Python Protocol을 정의합니다. 이를 통해 타입 안정성을 보장하고 코드 구조를
명확하게 문서화합니다.

포함된 인터페이스:
- NewsServiceProtocol: 공개 서비스 메소드
- NewsCrawlerProtocol: 내부 크롤링 로직
- NewsValidatorProtocol: 데이터 검증 로직  
- NewsRouterProtocol: API 엔드포인트
- ArticleModelProtocol: 데이터 모델
"""
from typing import Protocol, List, Optional, Dict
from sqlalchemy.orm import Session
from bs4 import BeautifulSoup
import numpy as np
from datetime import datetime
from .schemas import CrawlResponse


class NewsServiceProtocol(Protocol):
    """뉴스 크롤링 서비스 인터페이스"""
    
    # 공개 메소드
    def crawl_daily_news(self, db: Session, force: bool = False) -> CrawlResponse:
        """일일 뉴스 크롤링 실행"""
        ...


class NewsCrawlerProtocol(Protocol):
    """뉴스 크롤러 내부 로직 인터페이스"""
    
    # RSS 피드 처리
    def _parse_feed_items(self, feed_url: str) -> List[Dict]:
        """RSS 피드에서 기사 목록 파싱"""
        ...
    
    # 기사 추출 및 처리
    def _fetch_article(self, url: str, fallback_category: Optional[str] = None) -> Optional[Dict]:
        """개별 기사 데이터 추출"""
        ...
    
    def _extract_title(self, soup: BeautifulSoup) -> Optional[str]:
        """HTML에서 제목 추출"""
        ...
    
    def _extract_text(self, soup: BeautifulSoup) -> Optional[str]:
        """HTML에서 본문 텍스트 추출"""
        ...
    
    def _extract_image_url(self, soup: BeautifulSoup, base_url: str) -> Optional[str]:
        """HTML에서 첫 번째 이미지 URL 추출"""
        ...
    
    def _is_valid_image_url(self, url: str) -> bool:
        """유효한 이미지 URL인지 확인"""
        ...
    
    def _normalize_image_url(self, url: str, base_url: str) -> str:
        """이미지 URL을 절대 경로로 변환"""
        ...
    
    def _clean_extracted_text(self, text: str) -> str:
        """추출된 텍스트 정리 및 필터링"""
        ...
    
    # 텍스트 요약 관련
    def _create_summary(self, text: str) -> str:
        """텍스트 요약 생성 (TextRank 우선, 실패 시 단순 요약)"""
        ...
    
    def _textrank_summary(self, text: str) -> str:
        """TextRank 알고리즘을 사용한 지능적 요약"""
        ...
    
    def _simple_summary(self, text: str) -> str:
        """기존 방식의 단순 요약 (백업용)"""
        ...
    
    def _split_sentences(self, text: str) -> List[str]:
        """KSS를 사용한 한국어 문장 분리"""
        ...
    
    def _pagerank(self, similarity_matrix: np.ndarray, damping: float = 0.85, 
                  max_iter: int = 100, tol: float = 1e-6) -> np.ndarray:
        """PageRank 알고리즘 구현"""
        ...
    
    # 데이터베이스 처리
    def _save_articles(self, db: Session, articles_data: List[Dict]) -> int:
        """기사 데이터를 데이터베이스에 저장"""
        ...


class NewsValidatorProtocol(Protocol):
    """뉴스 검증 로직 인터페이스"""
    
    @staticmethod
    def validate_category(category: Optional[str]) -> Optional[str]:
        """카테고리 유효성 검증"""
        ...
    
    @staticmethod
    def validate_crawl_request(request) -> object:
        """크롤링 요청 데이터 검증"""
        ...
    
    @staticmethod
    def validate_summary_request(request) -> object:
        """요약 요약 데이터 검증"""
        ...


class NewsRouterProtocol(Protocol):
    """뉴스 라우터 함수들의 인터페이스"""
    
    async def health_check(self, db: Session) -> Dict:
        """뉴스 서비스 헬스체크"""
        ...
    
    async def crawl_news(self, request, db: Session) -> CrawlResponse:
        """수동 뉴스 크롤링 실행"""
        ...
    
    async def get_articles(self, limit: int, offset: int, category: Optional[str], db: Session) -> List:
        """저장된 기사 목록 조회"""
        ...
    
    async def get_article(self, article_id: int, db: Session) -> Dict:
        """특정 기사 상세 조회"""
        ...
    
    async def summarize_text(self, request) -> Dict:
        """텍스트 요약 API"""
        ...


class ArticleModelProtocol(Protocol):
    """뉴스 기사 모델 인터페이스"""
    
    id: int
    news_url: str
    title: str
    body: str
    summary: str
    news_date: datetime
    category: str
    created_at: datetime
    updated_at: datetime
    
    def __repr__(self) -> str:
        """모델 문자열 표현"""
        ...
