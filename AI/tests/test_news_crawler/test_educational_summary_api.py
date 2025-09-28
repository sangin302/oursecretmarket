"""
AI 교육용 요약 API 테스트
/api/v1/news/educational-summary 엔드포인트 테스트
"""
import pytest
from fastapi.testclient import TestClient
from unittest.mock import Mock, patch
import os

from app.main import app
from app.modules.news_crawler.service import NewsCrawlerService
from app.shared.exceptions import (
    AIServiceUnavailableException,
    APIQuotaExceededException,
    AITimeoutException,
    InvalidPromptException
)

# 테스트용 환경변수 설정
os.environ.setdefault("GMS_KEY", "test-api-key")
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
def sample_request_data():
    """샘플 요청 데이터"""
    return {
        "body": "삼성전자가 3분기 실적을 발표했다. 매출은 67조원으로 전년 동기 대비 7% 증가했으며, 영업이익은 10조원을 기록했다. 반도체 부문의 회복세가 주요 요인으로 분석된다.",
        "summary": "삼성전자 3분기 매출 67조원, 전년 대비 7% 증가",
        "category": "SECURITIES"
    }


class TestEducationalSummaryAPI:
    """AI 교육용 요약 API 테스트"""
    
    @patch('app.modules.news_crawler.router.NewsCrawlerService')
    def test_educational_summary_success(self, mock_service_class, client, sample_request_data):
        """AI 교육용 요약 생성 성공 테스트"""
        # Mock 서비스
        mock_service = Mock()
        mock_service.ai_service.is_available.return_value = True
        mock_service.generate_educational_summary.return_value = "삼성전자가 3분기에 매출 67조원, 영업이익 10조원을 달성했습니다. 이는 전년 동기 대비 7% 증가한 수치로, 반도체 시장의 회복세가 주요 원인입니다. 반도체는 전자제품의 핵심 부품으로, 시장 상황에 따라 기업 실적이 크게 좌우됩니다."
        mock_service_class.return_value = mock_service
        
        response = client.post("/api/v1/news/educational-summary", json=sample_request_data)
        
        assert response.status_code == 200
        data = response.json()
        assert data["educational_summary"] is not None
        assert data["category"] == "SECURITIES"
        assert data["original_length"] > 0
        assert data["summary_length"] > 0
        assert data["educational_length"] > 0
        assert "반도체" in data["educational_summary"]
    
    @patch('app.modules.news_crawler.router.NewsCrawlerService')
    def test_educational_summary_ai_unavailable(self, mock_service_class, client, sample_request_data):
        """AI 서비스 불가 시 폴백 테스트"""
        # Mock 서비스 - AI 서비스 불가
        mock_service = Mock()
        mock_service.ai_service.is_available.return_value = False
        mock_service_class.return_value = mock_service
        
        response = client.post("/api/v1/news/educational-summary", json=sample_request_data)
        
        assert response.status_code == 200
        data = response.json()
        # AI 불가 시 원본 summary 반환
        assert data["educational_summary"] == sample_request_data["summary"]
        assert data["educational_length"] == data["summary_length"]
    
    @patch('app.modules.news_crawler.router.NewsCrawlerService')
    def test_educational_summary_ai_generation_failed(self, mock_service_class, client, sample_request_data):
        """AI 요약 생성 실패 시 폴백 테스트"""
        # Mock 서비스 - AI 요약 생성 실패
        mock_service = Mock()
        mock_service.ai_service.is_available.return_value = True
        mock_service.generate_educational_summary.return_value = None  # 실패
        mock_service_class.return_value = mock_service
        
        response = client.post("/api/v1/news/educational-summary", json=sample_request_data)
        
        assert response.status_code == 200
        data = response.json()
        # 실패 시 원본 summary 반환
        assert data["educational_summary"] == sample_request_data["summary"]
    
    def test_educational_summary_invalid_body(self, client):
        """잘못된 본문 데이터 테스트"""
        invalid_data = {
            "body": "짧음",  # 너무 짧음
            "summary": "요약",
            "category": "SECURITIES"
        }
        
        response = client.post("/api/v1/news/educational-summary", json=invalid_data)
        
        assert response.status_code == 400
        assert "너무 짧습니다" in response.json()["detail"]
    
    def test_educational_summary_invalid_summary(self, client, sample_request_data):
        """잘못된 요약 데이터 테스트"""
        invalid_data = sample_request_data.copy()
        invalid_data["summary"] = "짧"  # 너무 짧음
        
        response = client.post("/api/v1/news/educational-summary", json=invalid_data)
        
        assert response.status_code == 400
        assert "너무 짧습니다" in response.json()["detail"]
    
    def test_educational_summary_missing_fields(self, client):
        """필수 필드 누락 테스트"""
        incomplete_data = {
            "body": "테스트 본문입니다."
            # summary, category 누락
        }
        
        response = client.post("/api/v1/news/educational-summary", json=incomplete_data)
        
        assert response.status_code == 422  # Validation Error
    
    @patch('app.modules.news_crawler.router.NewsCrawlerService')
    def test_educational_summary_api_quota_exceeded(self, mock_service_class, client, sample_request_data):
        """API 사용량 한도 초과 예외 테스트"""
        mock_service = Mock()
        mock_service.ai_service.is_available.return_value = True
        mock_service.generate_educational_summary.side_effect = APIQuotaExceededException("API 사용량 한도 초과")
        mock_service_class.return_value = mock_service
        
        response = client.post("/api/v1/news/educational-summary", json=sample_request_data)
        
        assert response.status_code == 429  # Too Many Requests
        assert "사용량 한도" in response.json()["detail"]
    
    @patch('app.modules.news_crawler.router.NewsCrawlerService')
    def test_educational_summary_ai_timeout(self, mock_service_class, client, sample_request_data):
        """AI API 타임아웃 예외 테스트"""
        mock_service = Mock()
        mock_service.ai_service.is_available.return_value = True
        mock_service.generate_educational_summary.side_effect = AITimeoutException("API 호출 시간 초과")
        mock_service_class.return_value = mock_service
        
        response = client.post("/api/v1/news/educational-summary", json=sample_request_data)
        
        assert response.status_code == 504  # Gateway Timeout
        assert "시간 초과" in response.json()["detail"]
    
    @patch('app.modules.news_crawler.router.NewsCrawlerService')
    def test_educational_summary_invalid_prompt(self, mock_service_class, client, sample_request_data):
        """잘못된 프롬프트 예외 테스트"""
        mock_service = Mock()
        mock_service.ai_service.is_available.return_value = True
        mock_service.generate_educational_summary.side_effect = InvalidPromptException("유효하지 않은 프롬프트")
        mock_service_class.return_value = mock_service
        
        response = client.post("/api/v1/news/educational-summary", json=sample_request_data)
        
        assert response.status_code == 400  # Bad Request
        assert "프롬프트" in response.json()["detail"]
    
    @patch('app.modules.news_crawler.router.NewsCrawlerService')
    def test_educational_summary_ai_service_unavailable_exception(self, mock_service_class, client, sample_request_data):
        """AI 서비스 불가 예외 발생 시 폴백 테스트"""
        mock_service = Mock()
        mock_service.ai_service.is_available.return_value = True
        mock_service.generate_educational_summary.side_effect = AIServiceUnavailableException("AI 서비스 불가")
        mock_service_class.return_value = mock_service
        
        response = client.post("/api/v1/news/educational-summary", json=sample_request_data)
        
        # 서비스 불가 시 폴백으로 처리되어 200 응답
        assert response.status_code == 200
        data = response.json()
        assert data["educational_summary"] == sample_request_data["summary"]
    
    @patch('app.modules.news_crawler.router.NewsCrawlerService')
    def test_educational_summary_unexpected_exception(self, mock_service_class, client, sample_request_data):
        """예상치 못한 예외 발생 시 폴백 테스트"""
        mock_service = Mock()
        mock_service.ai_service.is_available.return_value = True
        mock_service.generate_educational_summary.side_effect = Exception("예상치 못한 오류")
        mock_service_class.return_value = mock_service
        
        response = client.post("/api/v1/news/educational-summary", json=sample_request_data)
        
        # 예상치 못한 오류도 폴백으로 처리
        assert response.status_code == 200
        data = response.json()
        assert data["educational_summary"] == sample_request_data["summary"]
    
    def test_educational_summary_empty_category(self, client, sample_request_data):
        """빈 카테고리 테스트"""
        data_with_empty_category = sample_request_data.copy()
        data_with_empty_category["category"] = ""
        
        response = client.post("/api/v1/news/educational-summary", json=data_with_empty_category)
        
        # 빈 카테고리도 허용 (선택적 필드)
        assert response.status_code in [200, 400]  # 구현에 따라 다를 수 있음
