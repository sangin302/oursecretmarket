from fastapi import APIRouter, HTTPException
from .schemas import ContentFilterRequest, ContentFilterResponse, ProfanityFilterResponse
from .service import ContentFilterService
import logging

# 중앙화된 로거 사용
from app.core.logging import log as logger

router = APIRouter()
filter_service = ContentFilterService()


@router.get("/health")
async def health_check():
    """콘텐츠 필터링 서비스 헬스체크"""
    return {"status": "healthy", "service": "content_filter"}


@router.post("/check", response_model=ContentFilterResponse)
async def check_content(request: ContentFilterRequest):
    """
    콘텐츠 필터링을 수행합니다.
    Spring 서버에서 전송받은 콘텐츠를 처리하여 결과를 반환합니다.
    """
    try:
        logger.info(f"[ContentFilterRouter] 콘텐츠 체크 요청 수신: title={request.title}")

        # 전송받은 content를 로그로 출력
        logger.info(f"[ContentFilterRouter] 전송받은 content: {request.content}")

        # 서비스에서 콘텐츠 처리
        result = await filter_service.process_content(request)

        logger.info(f"[ContentFilterRouter] 콘텐츠 체크 완료")
        return result

    except Exception as e:
        logger.error(f"[ContentFilterRouter] 콘텐츠 체크 실패: {str(e)}")
        raise HTTPException(status_code=500, detail="콘텐츠 필터링 처리 중 오류가 발생했습니다.")


@router.post("/profanity", response_model=ProfanityFilterResponse)
async def check_profanity(request: ContentFilterRequest):
    """
    욕설/비속어 필터링을 수행합니다.
    2단계 하이브리드 필터링 (1차: 유사도 검색, 2차: RAG + LLM)
    """
    try:
        logger.info(f"[ContentFilterRouter] 욕설 필터링 요청 수신: title={request.title}")

        logger.info(f"[ContentFilterRouter] 욕설 필터링 대상 - 제목: '{request.title}', 내용: '{request.content}'")

        # 제목과 내용을 개별적으로 검사
        title_result = await filter_service.detect_profanity(request.title) if request.title.strip() else None
        content_result = await filter_service.detect_profanity(request.content) if request.content.strip() else None

        # 둘 중 하나라도 부적절하면 부적절로 판단
        if (title_result and title_result.is_profane) or (content_result and content_result.is_profane):
            # 더 구체적인 결과를 우선 반환
            result = content_result if (content_result and content_result.is_profane) else title_result
        else:
            # 둘 다 적절하면 내용 결과를 반환 (또는 기본값)
            result = content_result if content_result else title_result if title_result else ProfanityFilterResponse(
                is_profane=False, profane_reason=None, profane_category=None
            )

        logger.info(f"[ContentFilterRouter] 욕설 필터링 완료 - 결과: {result.is_profane}")
        return result

    except Exception as e:
        logger.error(f"[ContentFilterRouter] 욕설 필터링 실패: {str(e)}")
        raise HTTPException(status_code=500, detail="욕설 필터링 처리 중 오류가 발생했습니다.")


# @router.get("/stats")
# async def get_filter_stats():
#     """필터링 시스템 통계 조회"""
#     try:
#         stats = filter_service.vector_store.get_collection_stats()
#         return {
#             "status": "active",
#             "profanity_words_count": stats['profanity_count'],
#             "policy_documents_count": stats['policy_count'],
#             "first_stage_threshold": filter_service.first_stage_threshold
#         }
#     except Exception as e:
#         logger.error(f"[ContentFilterRouter] 통계 조회 실패: {str(e)}")
#         raise HTTPException(status_code=500, detail="통계 조회 중 오류가 발생했습니다.")
