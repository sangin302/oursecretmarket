"""
뉴스 크롤링 API 테스트
/api/v1/news/* 엔드포인트의 통합 테스트
"""
import pytest
from fastapi.testclient import TestClient
from unittest.mock import Mock, patch
from datetime import datetime

from app.main import app
from app.core.database import get_db
from app.modules.news_crawler.models import Article
from app.modules.news_crawler.schemas import CrawlResponse

import os
# 테스트용 기본값 설정 (GitLab CI/CD Variables에서 실제 값 주입)
os.environ.setdefault("SCHED_HOUR", "6")
os.environ.setdefault("SCHED_MINUTE", "30")
os.environ.setdefault("MYSQL_DSN", "sqlite:///test.db")
os.environ.setdefault("DB_HOST", "localhost")
os.environ.setdefault("DB_PORT", "3306")
os.environ.setdefault("DB_NAME", "test_db")
os.environ.setdefault("DB_USERNAME", "test")
os.environ.setdefault("DB_PASSWORD", "test")

@pytest.fixture
def client():
    """테스트 클라이언트"""
    return TestClient(app)


@pytest.fixture
def sample_article():
    """샘플 기사 데이터"""
    return Article(
        id=1,
        news_url="https://test.com/news/1",
        title="테스트 뉴스 제목",
        body="테스트 뉴스 본문입니다.",
        summary="테스트 요약",
        news_date=datetime(2024, 1, 15, 10, 30),
        category="증권",
        created_at=datetime(2024, 1, 15, 10, 35),
        updated_at=datetime(2024, 1, 15, 10, 35)
    )


class TestNewsRouter:
    """뉴스 라우터 테스트"""
    
    def test_health_check_success(self, client):
        """헬스체크 성공 테스트"""
        # 실제 의존성 주입 오버라이드
        def override_get_db():
            mock_db = Mock()
            mock_db.execute.return_value = None
            return mock_db
        
        app.dependency_overrides[get_db] = override_get_db
        
        try:
            response = client.get("/api/v1/news/health")
            
            assert response.status_code == 200
            data = response.json()
            assert data["ok"] == True
            assert data["database_connected"] == True
            assert "timestamp" in data
        finally:
            # 오버라이드 정리
            app.dependency_overrides.clear()
    
    @patch('app.modules.news_crawler.router.NewsCrawlerService')
    @patch('app.core.database.get_db')
    def test_crawl_news_success(self, mock_get_db, mock_service_class, client):
        """뉴스 크롤링 성공 테스트"""
        # Mock 서비스
        mock_service = Mock()
        mock_service.crawl_daily_news.return_value = CrawlResponse(
            status="success",
            message="Successfully processed 5 articles",
            articles_processed=5,
            articles_saved=3,
            duration=10.5
        )
        mock_service_class.return_value = mock_service
        
        # Mock DB
        mock_db = Mock()
        mock_get_db.return_value = mock_db
        
        response = client.post("/api/v1/news/crawl", json={"force": True})
        
        assert response.status_code == 200
        data = response.json()
        assert data["status"] == "success"
        assert data["articles_processed"] == 5
        assert data["articles_saved"] == 3
