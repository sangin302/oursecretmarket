from pydantic import BaseModel
from typing import Optional


class ContentFilterRequest(BaseModel):
    """콘텐츠 필터링 요청 스키마"""
    title: str
    content: str


class ContentFilterResponse(BaseModel):
    """콘텐츠 필터링 응답 스키마"""
    content: str
    # processed_content: str
    processedContent: str


class ProfanityFilterResponse(BaseModel):
    """욕설 필터링 응답 스키마 (향후 구현용)"""
    is_profane: bool
    profane_reason: Optional[str] = None
    profane_category: Optional[str] = None
