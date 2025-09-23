"""
AI 서비스 테스트
GMS API를 통한 AI 교육용 요약 생성 테스트
"""
import pytest
from unittest.mock import Mock, patch, AsyncMock
from openai import OpenAI
import openai

from app.shared.services.ai_service import AIService
from app.shared.exceptions import (
    AIServiceUnavailableException,
    APIQuotaExceededException,
    AITimeoutException,
    InvalidPromptException
)


@pytest.fixture
def ai_service():
    """AI 서비스 fixture"""
    with patch.dict('os.environ', {'GMS_KEY': 'test-api-key'}):
        return AIService()


@pytest.fixture
def ai_service_no_key():
    """API 키 없는 AI 서비스 fixture"""
    with patch.dict('os.environ', {}, clear=True):
        return AIService()


class TestAIService:
    """AI 서비스 테스트"""
    
    def test_init_with_api_key(self, ai_service):
        """API 키가 있을 때 초기화 테스트"""
        assert ai_service.client is not None
        assert ai_service.is_available() == True
    
    def test_init_without_api_key(self, ai_service_no_key):
        """API 키가 없을 때 초기화 테스트"""
        assert ai_service_no_key.client is None
        assert ai_service_no_key.is_available() == False
    
    @patch('openai.OpenAI')
    def test_generate_educational_summary_sync_success(self, mock_openai_class, ai_service):
        """동기 AI 요약 생성 성공 테스트"""
        # Mock OpenAI 응답
        mock_response = Mock()
        mock_response.choices = [Mock()]
        mock_response.choices[0].message.content = "AI가 생성한 교육용 요약입니다. 학생들이 이해하기 쉽게 작성되었습니다."
        
        mock_client = Mock()
        mock_client.chat.completions.create.return_value = mock_response
        mock_openai_class.return_value = mock_client
        ai_service.client = mock_client
        
        prompt = "테스트 프롬프트입니다. 충분한 길이의 프롬프트로 작성합니다."
        result = ai_service.generate_educational_summary_sync(prompt)
        
        assert result is not None
        assert "교육용 요약" in result
        assert len(result) > 10
        mock_client.chat.completions.create.assert_called_once()
    
    def test_generate_educational_summary_sync_no_client(self, ai_service_no_key):
        """클라이언트 없을 때 동기 AI 요약 테스트"""
        result = ai_service_no_key.generate_educational_summary_sync("테스트 프롬프트")
        assert result is None
    
    def test_generate_educational_summary_sync_invalid_prompt(self, ai_service):
        """잘못된 프롬프트 테스트"""
        with pytest.raises(InvalidPromptException):
            ai_service.generate_educational_summary_sync("")
        
        with pytest.raises(InvalidPromptException):
            ai_service.generate_educational_summary_sync("짧음")
    
    @patch('openai.OpenAI')
    def test_generate_educational_summary_sync_rate_limit(self, mock_openai_class, ai_service):
        """API 사용량 한도 초과 테스트"""
        mock_client = Mock()
        mock_client.chat.completions.create.side_effect = openai.RateLimitError(
            message="Rate limit exceeded",
            response=Mock(status_code=429),
            body={}
        )
        mock_openai_class.return_value = mock_client
        ai_service.client = mock_client
        
        with pytest.raises(APIQuotaExceededException):
            ai_service.generate_educational_summary_sync("테스트 프롬프트입니다.")
    
    @patch('openai.OpenAI')
    def test_generate_educational_summary_sync_timeout(self, mock_openai_class, ai_service):
        """API 타임아웃 테스트"""
        mock_client = Mock()
        mock_client.chat.completions.create.side_effect = openai.Timeout("Request timeout")
        mock_openai_class.return_value = mock_client
        ai_service.client = mock_client
        
        with pytest.raises(AITimeoutException):
            ai_service.generate_educational_summary_sync("테스트 프롬프트입니다.")
    
    @patch('openai.OpenAI')
    def test_generate_educational_summary_sync_auth_error(self, mock_openai_class, ai_service):
        """API 인증 실패 테스트"""
        mock_client = Mock()
        mock_client.chat.completions.create.side_effect = openai.AuthenticationError(
            message="Invalid API key",
            response=Mock(status_code=401),
            body={}
        )
        mock_openai_class.return_value = mock_client
        ai_service.client = mock_client
        
        with pytest.raises(AIServiceUnavailableException):
            ai_service.generate_educational_summary_sync("테스트 프롬프트입니다.")
    
    @patch('openai.OpenAI')
    def test_generate_educational_summary_sync_retry_logic(self, mock_openai_class, ai_service):
        """재시도 로직 테스트"""
        mock_response = Mock()
        mock_response.choices = [Mock()]
        mock_response.choices[0].message.content = "성공한 응답입니다."
        
        mock_client = Mock()
        # 첫 번째 호출은 연결 오류, 두 번째 호출은 성공
        mock_client.chat.completions.create.side_effect = [
            openai.APIConnectionError(message="Connection error"),
            mock_response
        ]
        mock_openai_class.return_value = mock_client
        ai_service.client = mock_client
        
        result = ai_service.generate_educational_summary_sync("테스트 프롬프트입니다.")
        
        assert result == "성공한 응답입니다."
        assert mock_client.chat.completions.create.call_count == 2
    
    @pytest.mark.asyncio
    @patch('openai.OpenAI')
    async def test_generate_educational_summary_async_success(self, mock_openai_class, ai_service):
        """비동기 AI 요약 생성 성공 테스트"""
        mock_response = Mock()
        mock_response.choices = [Mock()]
        mock_response.choices[0].message.content = "비동기 AI 요약 결과입니다."
        
        mock_client = Mock()
        mock_client.chat.completions.create.return_value = mock_response
        mock_openai_class.return_value = mock_client
        ai_service.client = mock_client
        
        prompt = "비동기 테스트 프롬프트입니다."
        result = await ai_service.generate_educational_summary(prompt)
        
        assert result == "비동기 AI 요약 결과입니다."
    
    @pytest.mark.asyncio
    async def test_generate_educational_summary_async_no_client(self, ai_service_no_key):
        """클라이언트 없을 때 비동기 AI 요약 테스트"""
        result = await ai_service_no_key.generate_educational_summary("테스트 프롬프트")
        assert result is None
