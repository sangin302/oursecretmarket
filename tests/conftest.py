"""
pytest 공통 설정 및 fixture
전체 테스트에서 사용할 공통 설정과 fixture들
"""
import pytest
import os
import asyncio
from unittest.mock import Mock, patch
from fastapi.testclient import TestClient
from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmaker
from sqlalchemy.pool import StaticPool

from app.main import app
from app.core.database import Base, get_db


# 테스트용 환경변수 설정
@pytest.fixture(scope="session", autouse=True)
def setup_test_env():
    """테스트 환경 설정"""
    # 환경변수 설정
    os.environ.update({
        "MYSQL_DSN": "sqlite:///test.db",
        "DB_HOST": "localhost",
        "DB_PORT": "3306", 
        "DB_NAME": "test_db",
        "DB_USERNAME": "test_user",
        "DB_PASSWORD": "test_password",
        "GMS_KEY": "test-api-key-for-testing",
        "OPENAI_MODEL": "gpt-4",
        "OPENAI_MAX_TOKENS": "1000",
        "OPENAI_TEMPERATURE": "0.3",
        "SCHED_HOUR": "6",
        "SCHED_MINUTE": "30"
    })


# 테스트용 데이터베이스 설정
@pytest.fixture(scope="function")
def test_db():
    """테스트용 인메모리 SQLite 데이터베이스"""
    engine = create_engine(
        "sqlite:///:memory:",
        connect_args={"check_same_thread": False},
        poolclass=StaticPool,
    )
    TestingSessionLocal = sessionmaker(autocommit=False, autoflush=False, bind=engine)
    
    # 테이블 생성
    Base.metadata.create_all(bind=engine)
    
    db = TestingSessionLocal()
    try:
        yield db
    finally:
        db.close()


@pytest.fixture
def client_with_db(test_db):
    """테스트 데이터베이스를 사용하는 테스트 클라이언트"""
    def override_get_db():
        try:
            yield test_db
        finally:
            pass
    
    app.dependency_overrides[get_db] = override_get_db
    
    try:
        with TestClient(app) as client:
            yield client
    finally:
        app.dependency_overrides.clear()


@pytest.fixture
def mock_requests_session():
    """Mock requests session"""
    with patch('requests.Session') as mock_session_class:
        mock_session = Mock()
        mock_session_class.return_value = mock_session
        
        # 기본 성공 응답
        mock_response = Mock()
        mock_response.status_code = 200
        mock_response.text = """
        <html>
            <head><title>테스트 뉴스 제목</title></head>
            <body>
                <p>테스트 뉴스 본문입니다. 충분한 길이의 본문을 만들기 위해 여러 문장을 추가합니다.</p>
                <p>두 번째 문단입니다. 이 내용도 테스트를 위한 것입니다.</p>
                <p>세 번째 문단으로 전체 길이를 늘립니다.</p>
            </body>
        </html>
        """
        mock_session.get.return_value = mock_response
        
        yield mock_session


@pytest.fixture
def mock_feedparser():
    """Mock feedparser"""
    with patch('feedparser.parse') as mock_parse:
        mock_feed = Mock()
        mock_feed.entries = [
            {
                'link': 'https://test.com/news/1',
                'title': '테스트 뉴스 제목 1',
                'published_parsed': (2024, 1, 15, 10, 30, 0, 0, 0, 0)
            },
            {
                'link': 'https://test.com/news/2',
                'title': '테스트 뉴스 제목 2', 
                'published_parsed': (2024, 1, 15, 11, 0, 0, 0, 0, 0)
            }
        ]
        mock_parse.return_value = mock_feed
        yield mock_parse


@pytest.fixture
def mock_openai_client():
    """Mock OpenAI 클라이언트"""
    with patch('openai.OpenAI') as mock_openai_class:
        mock_client = Mock()
        
        # 기본 성공 응답
        mock_response = Mock()
        mock_response.choices = [Mock()]
        mock_response.choices[0].message.content = "AI가 생성한 교육용 요약입니다. 학생들이 이해하기 쉽게 작성된 내용입니다."
        
        mock_client.chat.completions.create.return_value = mock_response
        mock_openai_class.return_value = mock_client
        
        yield mock_client


@pytest.fixture
def sample_news_data():
    """샘플 뉴스 데이터"""
    return {
        'news_url': 'https://test.com/news/1',
        'title': '삼성전자 3분기 실적 발표',
        'body': '삼성전자가 3분기 실적을 발표했다. 매출은 67조원으로 전년 동기 대비 7% 증가했으며, 영업이익은 10조원을 기록했다. 반도체 부문의 회복세가 주요 요인으로 분석된다. 회사 관계자는 4분기에도 지속적인 성장세를 유지할 것으로 전망한다고 밝혔다.',
        'summary': '삼성전자 3분기 매출 67조원, 전년 대비 7% 증가',
        'category': 'SECURITIES'
    }


# 비동기 테스트를 위한 이벤트 루프 설정
@pytest.fixture(scope="session")
def event_loop():
    """이벤트 루프 설정"""
    loop = asyncio.new_event_loop()
    yield loop
    loop.close()


# 로깅 설정 비활성화 (테스트 시 로그 출력 방지)
@pytest.fixture(autouse=True)
def disable_logging():
    """테스트 시 로깅 비활성화"""
    import logging
    logging.disable(logging.CRITICAL)
    yield
    logging.disable(logging.NOTSET)


# 테스트 마커 설정
pytest_plugins = []

def pytest_configure(config):
    """pytest 설정"""
    config.addinivalue_line("markers", "slow: 느린 테스트")
    config.addinivalue_line("markers", "integration: 통합 테스트")
    config.addinivalue_line("markers", "unit: 단위 테스트")
    config.addinivalue_line("markers", "api: API 테스트")
    config.addinivalue_line("markers", "service: 서비스 테스트")
