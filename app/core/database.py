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

# 개별 환경 변수에서 데이터베이스 정보 가져오기 (기본값 포함)
db_username = os.getenv("DB_USERNAME", "root")
db_password = os.getenv("DB_PASSWORD", "")
db_host = os.getenv("DB_HOST", "localhost")
db_port = os.getenv("DB_PORT", "3306")
db_name = os.getenv("DB_NAME", "test_db")

# 환경 확인을 위한 디버깅 로그 (운영환경에서는 제거 가능)
print(f"🔍 Database connection info:")
print(f"   - DB_HOST: {db_host}")
print(f"   - DB_PORT: {db_port}")
print(f"   - DB_NAME: {db_name}")
print(f"   - DB_USERNAME: {db_username}")

# 데이터베이스 URL 조합
DATABASE_URL = (
    f"mysql+pymysql://{db_username}:{db_password}@"
    f"{db_host}:{db_port}/{db_name}?charset=utf8mb4"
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
