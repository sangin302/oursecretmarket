import logging
import os
from typing import Dict, Any, Optional
from openai import OpenAI
from .schemas import ContentFilterRequest, ContentFilterResponse, ProfanityFilterResponse
# from .vector_store import VectorStore  # Commented out - no longer using vector DB

# 중앙화된 로거 사용
from app.core.logging import log as logger
# GMS API 설정 가져오기
from ...core.config import GMS_KEY, GMS_BASE_URL, OPENAI_MODEL_FILTERING, OPENAI_TEMPERATURE_FILTERING


class ContentFilterService:
    """콘텐츠 필터링 서비스"""

    def __init__(self):
        # self.vector_store = VectorStore()  # Commented out - no longer using vector DB
        self.openai_client = None
        # self.first_stage_threshold = 0.95  # 1차 필터링 임계값 - no longer needed

        # OpenAI 클라이언트 초기화
        self._initialize_openai()

        # 데이터 로드 - commented out as we're not using vector DB
        # self._load_data()

        logger.info("[ContentFilterService] 콘텐츠 필터링 서비스 초기화")

    def _initialize_openai(self):
        """
        GMS를 통한 OpenAI 클라이언트 초기화
        GPT-5-mini 모델을 GMS API로 호출
        """
        try:
            if not GMS_KEY:
                logger.warning("[ContentFilterService] GMS_KEY가 설정되지 않음")
                self.openai_client = None
                return

            self.openai_client = OpenAI(
                api_key=GMS_KEY,
                base_url=GMS_BASE_URL
            )
            logger.info(f"[ContentFilterService] GMS 클라이언트 초기화 성공 - 엔드포인트: {GMS_BASE_URL}, 모델: {OPENAI_MODEL_FILTERING}")

        except Exception as e:
            logger.error(f"[ContentFilterService] GMS 클라이언트 초기화 실패: {e}")
            self.openai_client = None

    # def _load_data(self):
    #     """욕설 및 정책 데이터 로드 - Commented out as we're not using vector DB"""
    #     try:
    #         # 욕설 데이터 로드
    #         profanity_file = os.path.join(
    #             os.path.dirname(__file__), '..', '..', 'shared', 'data', 'Korean_profane_words.json'
    #         )
    #         profanity_file = os.path.abspath(profanity_file)
    #
    #         if os.path.exists(profanity_file):
    #             self.vector_store.load_profanity_data(profanity_file)
    #         else:
    #             logger.warning(f"[ContentFilterService] 욕설 데이터 파일을 찾을 수 없음: {profanity_file}")
    #
    #         # 정책 문서 로드
    #         policy_file = os.path.join(
    #             os.path.dirname(__file__), '..', '..', 'shared', 'data', 'service_policy.txt'
    #         )
    #         policy_file = os.path.abspath(policy_file)
    #
    #         if os.path.exists(policy_file):
    #             self.vector_store.load_policy_documents(policy_file)
    #         else:
    #             logger.warning(f"[ContentFilterService] 정책 문서 파일을 찾을 수 없음: {policy_file}")
    #
    #         # 통계 로그
    #         stats = self.vector_store.get_collection_stats()
    #         logger.info(f"[ContentFilterService] 데이터 로드 완료 - 욕설: {stats['profanity_count']}, 정책: {stats['policy_count']}")
    #
    #     except Exception as e:
    #         logger.error(f"[ContentFilterService] 데이터 로드 실패: {e}")

    async def process_content(self, request: ContentFilterRequest) -> ContentFilterResponse:
        """
        콘텐츠를 처리합니다.
        현재는 공백 제거만 수행하며, 향후 실제 필터링 로직이 추가될 예정입니다.
        """
        logger.info(f"[ContentFilterService] 콘텐츠 처리 시작: content 길이={len(request.content)}")

        # 전처리: 공백 제거
        processed_content = request.content.replace(" ", "")

        logger.info(f"[ContentFilterService] 콘텐츠 처리 완료: 처리된 content 길이={len(processed_content)}")

        return ContentFilterResponse(
            content=request.content,
            processedContent=processed_content
        )

    async def detect_profanity(self, content: str) -> ProfanityFilterResponse:
        """
        LLM 기반 욕설/비속어 탐지 로직
        기존 2단계 구조를 단순화하여 LLM으로 직접 판단
        """
        logger.info(f"[ContentFilterService] 욕설 탐지 시작: '{content[:50]}{'...' if len(content) > 50 else ''}'")

        try:
            # # 1차 필터링: 유사도 검색 - COMMENTED OUT
            # first_stage_result = await self._first_stage_filtering(content)
            #
            # if first_stage_result['isProfane']:
            #     logger.info(f"[ContentFilterService] 1차 필터링에서 욕설 탐지: {first_stage_result['reason']}")
            #     return ProfanityFilterResponse(
            #         isProfane=True,
            #         profaneReason=first_stage_result['reason'],
            #         profaneCategory="direct_profanity"
            #     )

            # LLM 기반 필터링 (기존 2차 필터링을 수정)
            if self.openai_client:
                llm_result = await self._llm_profanity_filtering(content)

                if llm_result['isProfane']:
                    logger.info(f"[ContentFilterService] LLM 필터링에서 욕설 탐지: {llm_result['reason']}")
                    return ProfanityFilterResponse(
                        isProfane=True,
                        profaneReason=llm_result['reason'],
                        profaneCategory=llm_result.get('category', 'contextual_profanity')
                    )

            logger.info("[ContentFilterService] 욕설이 탐지되지 않음")
            return ProfanityFilterResponse(
                isProfane=False,
                profaneReason=None,
                profaneCategory=None
            )

        except Exception as e:
            logger.error(f"[ContentFilterService] 욕설 탐지 중 오류 발생: {e}")
            # 오류 발생 시 안전을 위해 필터링하지 않음
            return ProfanityFilterResponse(
                isProfane=False,
                profaneReason=None,
                profaneCategory=None
            )

    # async def _first_stage_filtering(self, content: str) -> Dict[str, Any]:
    #     """1차 필터링: 고속 유사도 검색 - COMMENTED OUT"""
    #     try:
    #         # 임계값을 낮춰서 더 많은 결과 확인
    #         similar_words = self.vector_store.search_similar_profanity(
    #             content,
    #             threshold=0.7,  # 임시로 낮춤 (디버깅용)
    #             n_results=10
    #         )
    #
    #         # 디버깅: 상위 결과들 로그 출력
    #         logger.info(f"[ContentFilterService] 1차 필터링 디버깅 - 입력: '{content}'")
    #
    #         if not similar_words:
    #             logger.info(f"[ContentFilterService] 유사도 검색 결과 없음")
    #             return {'isProfane': False}
    #
    #         # 상위 5개 결과 로그 출력
    #         for i, word in enumerate(similar_words[:5]):
    #             logger.info(f"[ContentFilterService] 유사도 {i+1}: {word['similarity']:.3f} - '{word['word']}'")
    #
    #         # 실제 임계값으로 필터링
    #         high_similarity_words = [w for w in similar_words if w['similarity'] >= self.first_stage_threshold]
    #
    #         if high_similarity_words:
    #             best_match = high_similarity_words[0]
    #             logger.info(f"[ContentFilterService] 1차 필터링 탐지 - 유사도: {best_match['similarity']:.3f}, 단어: {best_match['word']}")
    #
    #             return {
    #                 'isProfane': True,
    #                 'reason': f"직접적인 욕설/비속어 탐지 (유사도: {best_match['similarity']:.3f})",
    #                 'matched_word': best_match['word'],
    #                 'similarity': best_match['similarity']
    #             }
    #
    #         # 최고 유사도 확인
    #         max_similarity = similar_words[0]['similarity'] if similar_words else 0
    #         logger.info(f"[ContentFilterService] 1차 필터링 통과 - 최고 유사도: {max_similarity:.3f} (임계값: {self.first_stage_threshold})")
    #         return {'isProfane': False}
    #
    #     except Exception as e:
    #         logger.error(f"[ContentFilterService] 1차 필터링 오류: {e}")
    #         return {'isProfane': False}

    async def _llm_profanity_filtering(self, content: str) -> Dict[str, Any]:
        """LLM 기반 욕설/비속어 필터링 (기존 2차 필터링 수정)"""
        try:
            # # 관련 정책 문서 검색 - COMMENTED OUT (no longer using RAG)
            # relevant_policies = self.vector_store.search_relevant_policy(content, n_results=3)
            #
            # if not relevant_policies:
            #     logger.warning("[ContentFilterService] 관련 정책 문서를 찾을 수 없음")
            #     return {'isProfane': False}
            #
            # # 정책 컨텍스트 구성
            # policy_context = "\n\n".join([
            #     f"정책 {i+1}: {policy['content']}"
            #     for i, policy in enumerate(relevant_policies)
            # ])

            # 정책 컨텍스트를 직접 정의
            policy_context = """정책 1: 13-18세 청소년이 주 이용 대상인 서비스입니다.
정책 2: 명백한 욕설, 비속어, 성적 표현은 금지됩니다.
정책 3: 특정 집단을 향한 차별이나 혐오 표현은 금지됩니다.
정책 4: 폭력이나 위협을 나타내는 표현은 금지됩니다.
정책 5: 초성이나 특수문자로 우회한 욕설도 금지됩니다."""

            # LLM 프롬프트 구성
            prompt = f"""다음 서비스 정책을 참고하여 사용자 입력이 명백한 욕설/비속어에 해당하는지 판단해주세요.

[서비스 정책]
{policy_context}

[사용자 입력]
"{content}"

[엄격한 판단 기준]
- 이 서비스는 13-18세 청소년이 주 이용 대상입니다
- 다음에만 해당하는 경우만 부적합으로 판단하세요:
  1. 명백하고 직접적인 욕설, 비속어, 성적 표현
  2. 특정 집단을 향한 명확한 차별이나 혐오 표현
  3. 폭력이나 위협을 직접적으로 나타내는 표현
  4. 초성이나 특수문자로 우회한 명백한 욕설

- 다음은 적합으로 판단하세요:
  1. 일반적인 감탄사나 간청 표현 ('제발', '제발요', '아' 등)
  2. 강조나 놀라움을 나타내는 일반 표현
  3. 단순히 '부적절할 수도 있다'는 모호한 경우
  4. 정상적인 대화에서 사용되는 표현들

다음 형식으로만 응답해주세요:
판단: [적합/부적합]
이유: [구체적인 이유]
카테고리: [해당하는 경우 차별/혐오/폭력/기타 중 하나]"""

            # GMS API 호출 (GPT-5-mini 사용)
            logger.info(f"[ContentFilterService] GMS API 호출 시작 - 모델: {OPENAI_MODEL_FILTERING}")

            # GMS API 호출 파라미터 설정 (ai_service.py와 동일한 방식)
            params = {
                "model": OPENAI_MODEL_FILTERING,
                "messages": [
                    {"role": "system", "content": "당신은 청소년 대상 서비스의 콘텐츠 검토 전문가입니다. 명백한 욕설이나 부적절한 표현만을 엄격하게 필터링하고, 일반적인 표현은 허용해야 합니다. 의심스러운 경우에는 적합으로 판단하세요."},
                    {"role": "user", "content": prompt}
                ],
                "timeout": 180.0  # 180초 타임아웃 (GMS 서버 불안정 상황 고려)
            }

            # gpt-5-mini 모델은 temperature 기본값(1.0)만 지원
            if OPENAI_MODEL_FILTERING != "gpt-5-mini":
                params["temperature"] = OPENAI_TEMPERATURE_FILTERING
                logger.info(f"[ContentFilterService] temperature 설정: {OPENAI_TEMPERATURE_FILTERING} (모델: {OPENAI_MODEL_FILTERING})")
            else:
                logger.info(f"[ContentFilterService] gpt-5-mini 모델이므로 temperature 설정 안함 (기본값 1.0 사용)")

            # 파라미터 디버깅 로그
            logger.info(f"[ContentFilterService] 최종 API 파라미터: {list(params.keys())}")
            logger.debug(f"[ContentFilterService] 전체 파라미터: {params}")

            response = self.openai_client.chat.completions.create(**params)

            # GMS API 응답 처리 및 로깅
            if response and response.choices and response.choices[0].message.content:
                llm_response = response.choices[0].message.content.strip()
                logger.info(f"[ContentFilterService] GMS API 응답 성공 - 응답 길이: {len(llm_response)}자")
                logger.debug(f"[ContentFilterService] LLM 응답: {llm_response}")
            else:
                logger.warning("[ContentFilterService] GMS API 응답이 비어있습니다.")
                return {'isProfane': False}

            # 응답 파싱
            return self._parse_llm_response(llm_response)

        except Exception as e:
            logger.error(f"[ContentFilterService] LLM 필터링 오류: {e}")
            return {'isProfane': False}

    def _parse_llm_response(self, response: str) -> Dict[str, Any]:
        """LLM 응답 파싱"""
        try:
            lines = response.split('\n')
            result = {'isProfane': False}

            for line in lines:
                line = line.strip()
                if line.startswith('판단:'):
                    judgment = line.split(':', 1)[1].strip()
                    result['isProfane'] = '부적합' in judgment
                elif line.startswith('이유:'):
                    result['reason'] = line.split(':', 1)[1].strip()
                elif line.startswith('카테고리:'):
                    result['category'] = line.split(':', 1)[1].strip()

            return result

        except Exception as e:
            logger.error(f"[ContentFilterService] LLM 응답 파싱 오류: {e}")
            return {'isProfane': False}

    async def categorize_content(self, content: str) -> dict:
        """
        콘텐츠 카테고리 분류 로직 (향후 구현 예정)
        """
        # TODO: 콘텐츠 카테고리 분류 로직 구현
        pass
