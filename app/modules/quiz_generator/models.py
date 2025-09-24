"""
퀴즈 관련 데이터베이스 모델
퀴즈 문제, 선택지, 정답, 사용자 응답 등의 SQLAlchemy ORM 모델
"""
from sqlalchemy import Column, Integer, String, Text, DateTime, SmallInteger, ForeignKey
from sqlalchemy.orm import relationship
from sqlalchemy.sql import func
from app.core.database import Base
import enum

# 기존 News 모델을 import (news_crawler의 Article 클래스 사용)
from app.modules.news_crawler.models import Article as News

class QuizTypeEnum(enum.Enum):
    """퀴즈 타입 열거형"""
    OBJECTIVE  = "객관식"
    SUBJECTIVE = "주관식"

class Quiz(Base):
    """퀴즈 테이블 모델"""
    __tablename__ = "quizzes"
    
    id = Column(Integer, primary_key=True, index=True, comment="퀴즈 아이디")
    question = Column(String(100), nullable=False, comment="질문")
    type = Column(String(20), nullable=False, comment="퀴즈 유형(OBJECTIVE, SUBJECTIVE)")
    ssal = Column(SmallInteger, nullable=False, comment="쌀(점수:10000, 객관식:5000)")  # 실제 DB 컬럼명
    answer = Column(String(50), nullable=False, comment="정답")
    choice_list = Column(String(150), nullable=True, comment="보기")  # JSON 형태로 저장
    explanation = Column(Text, nullable=False, comment="해설")
    created_at = Column(DateTime, default=func.now(), nullable=False, comment="생성 일시")
    updated_at = Column(DateTime, default=func.now(), onupdate=func.now(), nullable=False, comment="수정 일시")
    news_id = Column(Integer, ForeignKey('news.id'), nullable=False, comment="뉴스 아이디")
    