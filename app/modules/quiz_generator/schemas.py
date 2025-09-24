"""
퀴즈 관련 Pydantic 스키마
퀴즈 생성 요청, 퀴즈 응답, 결과 반환 등을 위한 Pydantic 모델
"""
from pydantic import BaseModel, Field
from typing import List, Optional, Dict
from datetime import datetime
from enum import Enum

class QuizTypeEnum(str, Enum):
    """퀴즈 타입 열거형"""
    OBJECTIVE = "객관식"
    SUBJECTIVE = "주관식"

class NewsCategoryEnum(str, Enum):
    """뉴스 카테고리 열거형 (news_crawler와 동일)"""
    SECURITIES = "SECURITIES"
    REAL_ESTATES = "REAL_ESTATES" 
    ECONOMIES = "ECONOMIES"

class NewsBase(BaseModel):
    """뉴스 기본 스키마 (news_crawler 모델 기반)"""
    id: int
    title: str
    summary: str
    news_date: datetime
    category: str  # news_crawler에서는 Enum이지만 여기서는 단순 문자열로 처리

class QuizGenerationRequest(BaseModel):
    """퀴즈 생성 요청 스키마"""
    target_count: int = Field(default=21, description="생성할 퀴즈 개수", ge=3, le=100)
    
class QuizItem(BaseModel):
    """퀴즈 아이템 스키마"""
    question: str = Field(..., description="질문 내용")
    type: QuizTypeEnum = Field(..., description="퀴즈 타입")
    difficulty: int = Field(..., description="난이도 (1-5)", ge=1, le=5)
    answer: str = Field(..., description="정답")
    choices: Optional[List[str]] = Field(None, description="객관식 선택지 (주관식의 경우 None)")
    explanation: str = Field(..., description="정답 해설")
    news_id: int = Field(..., description="뉴스 ID")

class QualityScore(BaseModel):
    """퀴즈 품질 점수 스키마"""
    bloom_score: float = Field(..., description="Bloom 분류 점수")
    coverage_score: float = Field(..., description="커버리지 점수")
    distractor_score: float = Field(..., description="오답/주관식 품질 점수")
    total_score: float = Field(..., description="총점")
    is_qualified: bool = Field(..., description="품질 통과 여부")

class QuizGenerationResult(BaseModel):
    """퀴즈 생성 결과 스키마"""
    generated: int = Field(..., description="생성된 퀴즈 수")
    saved: int = Field(..., description="저장된 퀴즈 수")
    qualified: int = Field(..., description="품질 통과한 퀴즈 수")
    news_processed: int = Field(..., description="처리된 뉴스 수")
    success_rate: float = Field(..., description="성공률 (%)")
    processing_time: float = Field(..., description="처리 시간 (초)")

class QuizResponse(BaseModel):
    """퀴즈 응답 스키마"""
    id: int
    question: str
    type: QuizTypeEnum
    difficulty: int
    answer: str
    choices: Optional[List[str]]
    explanation: str
    news_id: int
    created_at: datetime
    
    class Config:
        from_attributes = True

class NewsWithQuizzes(BaseModel):
    """퀴즈가 포함된 뉴스 스키마"""
    id: int
    title: str
    summary: str
    news_date: datetime
    category: str  # news_crawler 모델에 맞춤
    quizzes: List[QuizResponse]
    
    class Config:
        from_attributes = True

class QuizGenerationStatus(BaseModel):
    """퀴즈 생성 상태 스키마"""
    status: str = Field(..., description="상태 (processing, completed, failed)")
    message: str = Field(..., description="상태 메시지")
    result: Optional[QuizGenerationResult] = Field(None, description="생성 결과 (완료시에만)")

class LocalTestRequest(BaseModel):
    """로컬 테스트용 요청 스키마"""
    news_count: int = Field(default=3, description="테스트할 뉴스 개수", ge=1, le=10)
    test_mode: bool = Field(default=True, description="테스트 모드 여부")
