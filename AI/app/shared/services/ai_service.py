"""
AI 서비스 클래스
GMS GPT API를 사용한 교육용 요약 생성 서비스
"""
import logging
import time
import sys
from typing import Optional
import asyncio

from ...core.config import GMS_KEY, GMS_BASE_URL, OPENAI_MODEL, OPENAI_TEMPERATURE
from ...shared.exceptions import (
    AIServiceUnavailableException,
    APIQuotaExceededException,
    AITimeoutException,
    InvalidPromptException
)

# OpenAI 패키지 가용성 확인
try:
    import openai
    from openai import OpenAI
    OPENAI_AVAILABLE = True
except ImportError:
    openai = None
    OpenAI = None
    OPENAI_AVAILABLE = False

logger = logging.getLogger(__name__)


class AIService:
    """AI 서비스 클래스 - GMS를 통한 OpenAI GPT API 연동"""
    
    def __init__(self):
        if not OPENAI_AVAILABLE:
            logger.warning("OpenAI 패키지를 사용할 수 없습니다. AI 요약 기능이 비활성화됩니다.")
            self.client = None
        elif not GMS_KEY:
            logger.warning("GMS_KEY가 설정되지 않았습니다. AI 요약 기능이 비활성화됩니다.")
            self.client = None
        else:
            self.client = OpenAI(
                api_key=GMS_KEY,
                base_url=GMS_BASE_URL
            )
            logger.info(f"GMS 클라이언트 초기화 완료 - 엔드포인트: {GMS_BASE_URL}, 모델: {OPENAI_MODEL}")
    
    async def generate_educational_summary(self, prompt: str) -> Optional[str]:
        """교육용 요약 생성 (비동기)"""
        if not self.client:
            logger.warning("GMS 클라이언트가 초기화되지 않았습니다.")
            return None
        
        try:
            logger.info("GMS GPT 호출 시작")
            
            # GMS API 호출을 별도 스레드에서 실행 (동기 → 비동기 변환)
            loop = asyncio.get_event_loop()
            response = await loop.run_in_executor(
                None, 
                self._call_openai_sync, 
                prompt
            )
            
            # 디버깅을 위한 응답 구조 로깅 (비동기)
            logger.info(f"GMS 응답 디버그 (비동기):")
            logger.info(f"  - response 존재: {response is not None}")
            if response:
                logger.info(f"  - choices 존재: {hasattr(response, 'choices') and response.choices is not None}")
                if hasattr(response, 'choices') and response.choices:
                    logger.info(f"  - choices 길이: {len(response.choices)}")
                    if len(response.choices) > 0:
                        logger.info(f"  - message 존재: {hasattr(response.choices[0], 'message')}")
                        if hasattr(response.choices[0], 'message'):
                            logger.info(f"  - content 존재: {hasattr(response.choices[0].message, 'content')}")
                            logger.info(f"  - content 값: {response.choices[0].message.content}")
            
            if response and response.choices and response.choices[0].message.content:
                content = response.choices[0].message.content.strip()
                logger.info(f"GMS 응답 성공 - 길이: {len(content)}자")
                return content
            else:
                logger.warning("GMS 응답이 비어있습니다.")
                return None
                
        except Exception as e:
            if openai and isinstance(e, openai.RateLimitError):
                logger.error(f"GMS API 사용량 한도 초과: {e}")
            elif openai and isinstance(e, openai.AuthenticationError):
                logger.error(f"GMS API 인증 실패: {e}")
            elif openai and isinstance(e, openai.APIError):
                logger.error(f"GMS API 오류: {e}")
            else:
                logger.error(f"AI 요약 생성 오류: {e}")
            return None
    
    def _call_openai_sync(self, prompt: str):
        """동기 OpenAI API 호출 (executor에서 실행)"""
        # gpt-5-mini 모델은 temperature 기본값만 지원하므로 파라미터 설정을 조건부로 처리
        params = {
            "model": OPENAI_MODEL,
            "messages": [{"role": "user", "content": prompt}],
            "timeout": 180.0  # 180초 타임아웃 (GMS 서버 불안정 상황 고려)
        }
        
        # gpt-5가 아닌 경우에만 temperature 설정
        if OPENAI_MODEL != "gpt-5-mini":
            params["temperature"] = OPENAI_TEMPERATURE
            
        return self.client.chat.completions.create(**params)
    
    def generate_educational_summary_sync(self, prompt: str, max_retries: int = 2) -> Optional[str]:
        """교육용 요약 생성 (동기) - 재시도 로직 포함"""
        if not self.client:
            logger.warning("GMS 클라이언트가 초기화되지 않았습니다.")
            return None
        
        # 입력 검증
        if not prompt or len(prompt.strip()) < 10:
            logger.error("유효하지 않은 프롬프트입니다.")
            raise InvalidPromptException("프롬프트가 너무 짧거나 비어있습니다")
        
        for attempt in range(max_retries + 1):
            try:
                if attempt > 0:
                    logger.info(f"GMS GPT 재시도 {attempt}/{max_retries}")
                    sys.stdout.flush()  # 로그 즉시 출력
                else:
                    logger.info("GMS GPT 호출 시작 (동기)")
                    sys.stdout.flush()  # 로그 즉시 출력
                
                response = self._call_openai_sync(prompt)
                
                # 디버깅을 위한 응답 구조 로깅
                logger.info(f"GMS 응답 디버그:")
                logger.info(f"  - response 존재: {response is not None}")
                logger.info(f"  - response 타입: {type(response)}")
                logger.info(f"  - response 전체: {response}")
                
                if response:
                    logger.info(f"  - choices 존재: {hasattr(response, 'choices') and response.choices is not None}")
                    if hasattr(response, 'choices') and response.choices:
                        logger.info(f"  - choices 길이: {len(response.choices)}")
                        logger.info(f"  - choices 내용: {response.choices}")
                        if len(response.choices) > 0:
                            logger.info(f"  - message 존재: {hasattr(response.choices[0], 'message')}")
                            logger.info(f"  - choices[0]: {response.choices[0]}")
                            if hasattr(response.choices[0], 'message'):
                                logger.info(f"  - message: {response.choices[0].message}")
                                logger.info(f"  - content 존재: {hasattr(response.choices[0].message, 'content')}")
                                logger.info(f"  - content 값: {response.choices[0].message.content}")
                                logger.info(f"  - content 타입: {type(response.choices[0].message.content)}")
                sys.stdout.flush()  # 디버깅 로그 즉시 출력
                
                if response and response.choices and response.choices[0].message.content:
                    content = response.choices[0].message.content.strip()
                    
                    # 응답 검증
                    if len(content) < 10:
                        logger.warning(f"GMS 응답이 너무 짧습니다. 길이: {len(content)}자, 내용: '{content}'")
                        if attempt < max_retries:
                            continue
                        return None
                    
                    logger.info(f"GMS 응답 성공 - 길이: {len(content)}자 (시도: {attempt + 1})")
                    sys.stdout.flush()
                    return content
                else:
                    # 구체적인 실패 원인 로깅
                    if not response:
                        logger.warning("GMS 응답이 비어있습니다: response 객체가 None")
                    elif not hasattr(response, 'choices'):
                        logger.warning("GMS 응답이 비어있습니다: choices 속성이 없음")
                    elif not response.choices:
                        logger.warning("GMS 응답이 비어있습니다: choices 배열이 비어있음")
                    elif not hasattr(response.choices[0], 'message'):
                        logger.warning("GMS 응답이 비어있습니다: message 속성이 없음")
                    elif not hasattr(response.choices[0].message, 'content'):
                        logger.warning("GMS 응답이 비어있습니다: content 속성이 없음")
                    elif response.choices[0].message.content is None:
                        logger.warning("GMS 응답이 비어있습니다: content가 None")
                    else:
                        logger.warning(f"GMS 응답이 비어있습니다: content가 빈 문자열 '{response.choices[0].message.content}'")
                        logger.warning(f"프롬프트 길이: {len(prompt)} 문자")
                        logger.warning(f"프롬프트 앞부분 (500자): {prompt[:500]}")
                        logger.warning(f"응답 구조: choices 개수={len(response.choices)}, finish_reason={getattr(response.choices[0], 'finish_reason', 'unknown')}")
                    
                    if attempt < max_retries:
                        continue
                    return None
                    
            except Exception as e:
                if openai and isinstance(e, openai.RateLimitError):
                    logger.error(f"GMS API 사용량 한도 초과: {e}")
                    raise APIQuotaExceededException(f"API 사용량 한도 초과: {str(e)}")
                elif openai and isinstance(e, openai.AuthenticationError):
                    logger.error(f"GMS API 인증 실패: {e}")
                    raise AIServiceUnavailableException(f"API 인증 실패: {str(e)}")
                elif openai and isinstance(e, getattr(openai, 'Timeout', type(None))):
                    logger.warning(f"GMS API 타임아웃 발생 (시도 {attempt + 1}): {e}")
                    logger.warning(f"타임아웃 설정: 60초 - 응답이 느린 경우 정상적인 현상일 수 있습니다")
                    sys.stdout.flush()
                    if attempt < max_retries:
                        logger.info(f"{1}초 후 재시도합니다...")
                        time.sleep(1)  # 1초 대기 후 재시도
                        continue
                    raise AITimeoutException(f"API 호출 타임아웃: {str(e)}")
                elif openai and isinstance(e, getattr(openai, 'APIConnectionError', type(None))):
                    logger.warning(f"GMS API 연결 오류 (시도 {attempt + 1}): {e}")
                    sys.stdout.flush()
                    if attempt < max_retries:
                        wait_time = 5 + (attempt * 5)  # 5초, 10초, 15초 점진적 증가
                        logger.info(f"연결 오류로 인해 {wait_time}초 후 재시도합니다...")
                        sys.stdout.flush()
                        time.sleep(wait_time)
                        continue
                    return None
                elif openai and isinstance(e, openai.APIError):
                    logger.error(f"GMS API 오류: {e}")
                    if attempt < max_retries:
                        time.sleep(1)
                        continue
                    return None
                else:
                    # 타임아웃 관련 키워드 체크
                    if any(keyword in str(e).lower() for keyword in ['timeout', 'timed out', 'time out']):
                        logger.warning(f"타임아웃 관련 오류 감지 (시도 {attempt + 1}): {e}")
                        logger.warning(f"GMS 서버 응답이 느릴 수 있습니다. 타임아웃을 60초로 증가했습니다.")
                    else:
                        logger.error(f"예상치 못한 AI 요약 생성 오류 (시도 {attempt + 1}): {e}")
                    
                    sys.stdout.flush()
                    if attempt < max_retries:
                        logger.info(f"{1}초 후 재시도합니다...")
                        time.sleep(1)
                        continue
                    return None
        
        logger.error(f"모든 재시도 실패. 최대 {max_retries + 1}회 시도했습니다.")
        return None
    
    def is_available(self) -> bool:
        """AI 서비스 사용 가능 여부 확인"""
        return OPENAI_AVAILABLE and self.client is not None
