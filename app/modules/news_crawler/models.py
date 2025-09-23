"""
뉴스 관련 데이터베이스 모델
뉴스 기사, 카테고리, 크롤링 이력 등의 SQLAlchemy ORM 모델
"""
from sqlalchemy import Column, Integer, String, Text, DateTime, Enum
from sqlalchemy.ext.declarative import declarative_base
from datetime import datetime

Base = declarative_base()


class Article(Base):
    """뉴스 기사 모델 """
    __tablename__ = "news"
    
    id = Column(Integer, primary_key=True, autoincrement=True, comment='뉴스 아이디')
    news_url = Column(String(255), nullable=False, comment='뉴스 URL')
    title = Column(String(100), nullable=False, comment='제목')
    body = Column(Text, nullable=False, comment='뉴스 원문')
    summary = Column(Text, nullable=False, comment='교육용 AI 요약 (실패시 TextRank 폴백)')
    image_url = Column(String(255), nullable=True, comment='뉴스 이미지 URL')
    news_date = Column(DateTime, nullable=False, comment='뉴스 일자')
    category = Column(Enum('SECURITIES', 'REAL_ESTATES', 'ECONOMIES', name='news_category'), nullable=False, comment='뉴스 타입')
    created_at = Column(DateTime, nullable=False, default=datetime.utcnow, comment='생성 일시')
    updated_at = Column(DateTime, nullable=False, default=datetime.utcnow, onupdate=datetime.utcnow, comment='수정 일시')
    
    def __repr__(self):
        return f"<Article(id={self.id}, title='{self.title[:30]}...', category='{self.category}')>"
