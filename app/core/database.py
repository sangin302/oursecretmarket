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

# 변경: 개별 환경 변수에서 데이터베이스 정보 가져오기
db_username = os.getenv("DB_USERNAME")
db_password = os.getenv("DB_PASSWORD")
db_host = os.getenv("DB_HOST")
db_port = os.getenv("DB_PORT")
db_name = os.getenv("DB_NAME")

# # 비밀번호에 포함될 수 있는 특수문자를 URL 인코딩 처리
# encoded_password = quote_plus(db_password) if db_password else ''

# 데이터베이스 URL 조합
DATABASE_URL = (
    f"mysql+pymysql://{db_username}:{encoded_password}@"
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
