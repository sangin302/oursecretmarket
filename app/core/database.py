"""
데이터베이스 연결 및 세션 관리
SQLAlchemy 엔진, 세션 팩토리, 메타데이터 등 데이터베이스 관련 공통 설정
"""
import os
from dotenv import load_dotenv
from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmaker, declarative_base
from sqlalchemy.engine import Engine

# .env 파일 로드
load_dotenv()

# Base 클래스
Base = declarative_base()

# 데이터베이스 URL (환경변수에서 가져오기)
DATABASE_URL = os.getenv(
    "MYSQL_DSN"
)

# 엔진 생성
engine = create_engine(
    DATABASE_URL,
    pool_pre_ping=True,
    pool_recycle=3600,
    # echo = False
    echo=True  # 개발시에는 True로 설정하여 SQL 쿼리 로그 확인
)

# 세션 팩토리
SessionLocal = sessionmaker(autocommit=False, autoflush=False, bind=engine)


def get_db():
    """데이터베이스 세션 의존성"""
    db = SessionLocal()
    try:
        yield db
    finally:
        db.close()

def get_engine() -> Engine:
    """엔진 반환"""
    return engine
