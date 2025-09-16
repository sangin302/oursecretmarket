# 공통 예외 처리
# 커스텀 예외 클래스 및 전역 예외 핸들러
from .news_exceptions import NewsNotFoundException, CrawlingFailedException
from .ai_exceptions import (
    AIServiceUnavailableException,
    SummaryGenerationException,
    InvalidPromptException,
    APIQuotaExceededException,
    AITimeoutException
)

# 임시 예외 클래스들 
class RSSFeedException(Exception):
    pass

class InvalidCategoryException(Exception):
    pass

class ValidationException(Exception):
    pass
