"""
뉴스 크롤링 관련 커스텀 예외
"""
from fastapi import HTTPException


class NewsNotFoundException(HTTPException):
    """뉴스를 찾을 수 없을 때 발생하는 예외"""
    def __init__(self, article_id: int = None):
        detail = f"뉴스 ID {article_id}를 찾을 수 없습니다" if article_id else "뉴스를 찾을 수 없습니다"
        super().__init__(status_code=404, detail=detail)


class CrawlingFailedException(HTTPException):
    """크롤링 실패 시 발생하는 예외"""
    def __init__(self, reason: str = "크롤링에 실패했습니다"):
        super().__init__(status_code=500, detail=f"크롤링 오류: {reason}")


class InvalidCategoryException(HTTPException):
    """잘못된 카테고리 요청 시 발생하는 예외"""
    def __init__(self, category: str):
        super().__init__(
            status_code=400, 
            detail=f"지원하지 않는 카테고리입니다: {category}. 사용 가능한 카테고리: 증권, 부동산, 경제"
        )


class DatabaseConnectionException(HTTPException):
    """데이터베이스 연결 실패 시 발생하는 예외"""
    def __init__(self):
        super().__init__(status_code=503, detail="데이터베이스 연결에 실패했습니다")


class RSSFeedException(HTTPException):
    """RSS 피드 파싱 실패 시 발생하는 예외"""
    def __init__(self, feed_url: str):
        super().__init__(
            status_code=502, 
            detail=f"RSS 피드를 가져올 수 없습니다: {feed_url}"
        )


class ValidationException(HTTPException):
    """요청 검증 실패 시 발생하는 예외"""
    def __init__(self, message: str):
        super().__init__(status_code=400, detail=f"검증 오류: {message}")