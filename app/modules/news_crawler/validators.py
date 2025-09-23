"""
뉴스 크롤링 관련 검증 로직
"""
from typing import Optional
from pydantic import validator
from .schemas import CrawlRequest, NewsCategory, SummaryRequest
from .interfaces import NewsValidatorProtocol


class NewsValidator(NewsValidatorProtocol):
    """뉴스 관련 검증 클래스"""
    
    VALID_CATEGORIES = [NewsCategory.SECURITIES, NewsCategory.REAL_ESTATES, NewsCategory.ECONOMIES]
    
    @staticmethod
    def validate_category(category: Optional[NewsCategory]) -> Optional[NewsCategory]:
        """카테고리 검증"""
        if category is None:
            return None
            
        if category not in NewsValidator.VALID_CATEGORIES:
            from ...shared.exceptions import InvalidCategoryException
            raise InvalidCategoryException(category.value)
        
        return category
    
    @staticmethod
    def validate_crawl_request(request: CrawlRequest) -> CrawlRequest:
        """크롤링 요청 검증"""
        if request.category:
            request.category = NewsValidator.validate_category(request.category)
        
        return request
    
    @staticmethod
    def validate_summary_request(request: SummaryRequest) -> SummaryRequest:
        """요약 요청 검증"""
        # 텍스트 길이 검증
        if not request.text or len(request.text.strip()) < 10:
            from ...shared.exceptions import ValidationException
            raise ValidationException("텍스트는 최소 10자 이상이어야 합니다.")
        
        # 최대 길이 제한 (너무 긴 텍스트는 처리 시간이 오래 걸림)
        if len(request.text) >3000:
            from ...shared.exceptions import ValidationException
            raise ValidationException("텍스트는 최대 3000자까지 처리 가능합니다.")
        
        # 요약 방식 검증
        valid_methods = ["textrank", "simple"]
        if request.method and request.method not in valid_methods:
            from ...shared.exceptions import ValidationException
            raise ValidationException(f"지원되는 요약 방식: {', '.join(valid_methods)}")
        
        return request


# Pydantic 모델에 검증 로직 추가
def add_validators_to_schemas():
    """스키마에 검증 로직 추가"""
    
    # CrawlRequest에 검증자 추가
    @validator('category', pre=True)
    def validate_category_field(cls, v):
        return NewsValidator.validate_category(v)
    
    # 동적으로 검증자 추가
    CrawlRequest.__validators__['category'] = validate_category_field
