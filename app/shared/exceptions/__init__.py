# 공통 예외 처리
# 커스텀 예외 클래스 및 전역 예외 핸들러

# 임시 예외 클래스들 (개발 진행을 위한 최소 구현)
class NewsNotFoundException(Exception):
    pass

class CrawlingFailedException(Exception):
    pass

class RSSFeedException(Exception):
    pass

class InvalidCategoryException(Exception):
    pass

class ValidationException(Exception):
    pass
