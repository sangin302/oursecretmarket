"""
AI 서비스 관련 예외 클래스들
GPT API 호출, 요약 생성 등에서 발생할 수 있는 예외들을 정의
"""
from fastapi import HTTPException


class AIServiceUnavailableException(HTTPException):
    """AI 서비스를 사용할 수 없을 때 발생하는 예외"""
    def __init__(self, reason: str = "AI 서비스를 사용할 수 없습니다"):
        super().__init__(status_code=503, detail=f"AI 서비스 오류: {reason}")


class SummaryGenerationException(HTTPException):
    """요약 생성 실패 시 발생하는 예외"""
    def __init__(self, reason: str = "요약 생성에 실패했습니다"):
        super().__init__(status_code=500, detail=f"요약 생성 오류: {reason}")


class InvalidPromptException(HTTPException):
    """잘못된 프롬프트 요청 시 발생하는 예외"""
    def __init__(self, reason: str = "유효하지 않은 프롬프트입니다"):
        super().__init__(status_code=400, detail=f"프롬프트 오류: {reason}")


class APIQuotaExceededException(HTTPException):
    """API 사용량 한도 초과 시 발생하는 예외"""
    def __init__(self, reason: str = "API 사용량 한도를 초과했습니다"):
        super().__init__(status_code=429, detail=f"API 한도 초과: {reason}")


class AITimeoutException(HTTPException):
    """AI API 타임아웃 시 발생하는 예외"""
    def __init__(self, reason: str = "AI API 호출이 타임아웃되었습니다"):
        super().__init__(status_code=504, detail=f"AI 타임아웃: {reason}")
