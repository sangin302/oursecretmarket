"""
모니터링 API 테스트
/api/v1/news/monitoring/* 엔드포인트 테스트
"""
import pytest
from fastapi.testclient import TestClient
from unittest.mock import Mock, patch
import os
from datetime import datetime, timedelta

from app.main import app
from app.shared.services.monitoring_service import SummaryMetrics, SummaryMethod, SummaryStatus

# 테스트용 환경변수 설정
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


class TestMonitoringAPI:
    """모니터링 API 테스트"""
    
    @patch('app.modules.news_crawler.monitoring_router.monitoring_service')
    def test_get_realtime_stats(self, mock_monitoring_service, client):
        """실시간 통계 조회 테스트"""
        # Mock 응답 데이터
        mock_stats = {
            "total_requests": 150,
            "overall_success_rate": 0.952,
            "textrank": {
                "requests": 100,
                "success_rate": 0.98,
                "avg_duration": 1.5
            },
            "ai_gpt": {
                "requests": 50,
                "success_rate": 0.90,
                "avg_duration": 3.2
            }
        }
        mock_monitoring_service.get_realtime_stats.return_value = mock_stats
        
        response = client.get("/api/v1/news/monitoring/realtime")
        
        assert response.status_code == 200
        data = response.json()
        assert data["success"] == True
        assert data["data"]["total_requests"] == 150
        assert data["data"]["overall_success_rate"] == 0.952
    
    @patch('app.modules.news_crawler.monitoring_router.monitoring_service')
    def test_get_stats_by_period(self, mock_monitoring_service, client):
        """기간별 통계 조회 테스트"""
        mock_stats = {
            "total_requests": 50,
            "successful_requests": 45,
            "failed_requests": 5,
            "success_rate": 0.9,
            "period_start": "2024-01-15T10:00:00",
            "period_end": "2024-01-15T11:00:00"
        }
        mock_monitoring_service.get_stats_by_period.return_value = mock_stats
        
        response = client.get("/api/v1/news/monitoring/stats", params={
            "start_time": "2024-01-15T10:00:00",
            "end_time": "2024-01-15T11:00:00"
        })
        
        assert response.status_code == 200
        data = response.json()
        assert data["success"] == True
        assert data["data"]["total_requests"] == 50
        assert data["data"]["success_rate"] == 0.9
    
    @patch('app.modules.news_crawler.monitoring_router.monitoring_service')
    def test_get_health_status(self, mock_monitoring_service, client):
        """헬스체크 테스트"""
        mock_health = {
            "status": "healthy",
            "success_rate": 0.95,
            "avg_response_time": 2.3,
            "total_requests": 1000,
            "last_check": datetime.now().isoformat()
        }
        mock_monitoring_service.get_health_status.return_value = mock_health
        
        response = client.get("/api/v1/news/monitoring/health")
        
        assert response.status_code == 200
        data = response.json()
        assert data["success"] == True
        assert data["data"]["status"] == "healthy"
        assert data["data"]["success_rate"] == 0.95
    
    @patch('app.modules.news_crawler.monitoring_router.monitoring_service')
    def test_get_dashboard_data(self, mock_monitoring_service, client):
        """대시보드 데이터 조회 테스트"""
        mock_dashboard = {
            "realtime": {
                "total_requests": 200,
                "success_rate": 0.94
            },
            "hourly_stats": [
                {"hour": "10:00", "requests": 50, "success_rate": 0.96},
                {"hour": "11:00", "requests": 60, "success_rate": 0.92}
            ],
            "method_comparison": {
                "textrank": {"requests": 120, "success_rate": 0.98},
                "ai_gpt": {"requests": 80, "success_rate": 0.88}
            },
            "category_stats": {
                "SECURITIES": {"requests": 100, "success_rate": 0.95},
                "REAL_ESTATES": {"requests": 60, "success_rate": 0.92},
                "ECONOMIES": {"requests": 40, "success_rate": 0.97}
            }
        }
        mock_monitoring_service.get_dashboard_data.return_value = mock_dashboard
        
        response = client.get("/api/v1/news/monitoring/dashboard")
        
        assert response.status_code == 200
        data = response.json()
        assert data["success"] == True
        assert "realtime" in data["data"]
        assert "hourly_stats" in data["data"]
        assert "method_comparison" in data["data"]
        assert "category_stats" in data["data"]
    
    @patch('app.modules.news_crawler.monitoring_router.config_service')
    def test_get_config(self, mock_config_service, client):
        """설정 조회 테스트"""
        mock_config = Mock()
        mock_config.mode = "ai_preferred"
        mock_config.textrank = {"max_length": 500, "min_sentences": 3}
        mock_config.ai = {"temperature": 0.3, "max_tokens": 1000}
        mock_config_service.get_config.return_value = mock_config
        
        response = client.get("/api/v1/news/monitoring/config")
        
        assert response.status_code == 200
        data = response.json()
        assert data["success"] == True
        assert data["data"]["mode"] == "ai_preferred"
        assert "textrank" in data["data"]
        assert "ai" in data["data"]
    
    @patch('app.modules.news_crawler.monitoring_router.config_service')
    def test_update_config(self, mock_config_service, client):
        """설정 업데이트 테스트"""
        update_data = {
            "mode": "ai_preferred",
            "ai": {
                "temperature": 0.5,
                "max_tokens": 800
            }
        }
        
        mock_updated_config = Mock()
        mock_updated_config.mode = "ai_preferred"
        mock_updated_config.textrank = {"max_length": 500}
        mock_updated_config.ai = {"temperature": 0.5, "max_tokens": 800}
        mock_config_service.update_config.return_value = mock_updated_config
        
        response = client.put("/api/v1/news/monitoring/config", json=update_data)
        
        assert response.status_code == 200
        data = response.json()
        assert data["success"] == True
        assert data["data"]["mode"] == "ai_preferred"
        assert data["data"]["ai"]["temperature"] == 0.5
    
    @patch('app.modules.news_crawler.monitoring_router.config_service')
    def test_reset_config(self, mock_config_service, client):
        """설정 초기화 테스트"""
        mock_default_config = Mock()
        mock_default_config.mode = "ai_preferred"
        mock_default_config.textrank = {"max_length": 500}
        mock_default_config.ai = {"temperature": 0.3, "max_tokens": 1000}
        mock_config_service.reset_to_defaults.return_value = mock_default_config
        
        response = client.post("/api/v1/news/monitoring/config/reset")
        
        assert response.status_code == 200
        data = response.json()
        assert data["success"] == True
        assert data["data"]["mode"] == "ai_preferred"
    
    @patch('app.modules.news_crawler.monitoring_router.monitoring_service')
    def test_reset_counters(self, mock_monitoring_service, client):
        """카운터 리셋 테스트"""
        mock_monitoring_service.reset_counters.return_value = None
        
        response = client.post("/api/v1/news/monitoring/counters/reset")
        
        assert response.status_code == 200
        data = response.json()
        assert data["success"] == True
        assert data["message"] == "카운터가 성공적으로 리셋되었습니다."
        mock_monitoring_service.reset_counters.assert_called_once()
    
    @patch('app.modules.news_crawler.monitoring_router.monitoring_service')
    def test_cleanup_old_data(self, mock_monitoring_service, client):
        """오래된 데이터 정리 테스트"""
        mock_monitoring_service.cleanup_old_metrics.return_value = 15  # 15개 삭제
        
        response = client.post("/api/v1/news/monitoring/cleanup", params={"days": 7})
        
        assert response.status_code == 200
        data = response.json()
        assert data["success"] == True
        assert data["data"]["cleaned_count"] == 15
        assert "7일" in data["message"]
        mock_monitoring_service.cleanup_old_metrics.assert_called_once_with(days=7)
    
    def test_invalid_time_format(self, client):
        """잘못된 시간 형식 테스트"""
        response = client.get("/api/v1/news/monitoring/stats", params={
            "start_time": "invalid-time",
            "end_time": "2024-01-15T11:00:00"
        })
        
        assert response.status_code == 422  # Validation Error
    
    def test_cleanup_invalid_days(self, client):
        """잘못된 정리 기간 테스트"""
        response = client.post("/api/v1/news/monitoring/cleanup", params={"days": -1})
        
        assert response.status_code == 422  # Validation Error
    
    @patch('app.modules.news_crawler.monitoring_router.monitoring_service')
    def test_get_stats_no_data(self, mock_monitoring_service, client):
        """데이터 없을 때 통계 조회 테스트"""
        mock_stats = {
            "total_requests": 0,
            "successful_requests": 0,
            "failed_requests": 0,
            "success_rate": 0.0,
            "period_start": "2024-01-15T10:00:00",
            "period_end": "2024-01-15T11:00:00"
        }
        mock_monitoring_service.get_stats_by_period.return_value = mock_stats
        
        response = client.get("/api/v1/news/monitoring/stats", params={
            "start_time": "2024-01-15T10:00:00",
            "end_time": "2024-01-15T11:00:00"
        })
        
        assert response.status_code == 200
        data = response.json()
        assert data["success"] == True
        assert data["data"]["total_requests"] == 0
    
    @patch('app.modules.news_crawler.monitoring_router.monitoring_service')
    def test_monitoring_service_exception(self, mock_monitoring_service, client):
        """모니터링 서비스 예외 처리 테스트"""
        mock_monitoring_service.get_realtime_stats.side_effect = Exception("서비스 오류")
        
        response = client.get("/api/v1/news/monitoring/realtime")
        
        assert response.status_code == 500
        data = response.json()
        assert data["success"] == False
        assert "오류" in data["message"]
