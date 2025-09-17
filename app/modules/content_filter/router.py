from fastapi import APIRouter, HTTPException
from .schemas import ContentFilterRequest, ContentFilterResponse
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

        # 전송받은 content를 로그로 출력 (요구사항)
        logger.info(f"[ContentFilterRouter] 전송받은 content: {request.content}")

        # 서비스에서 콘텐츠 처리
        result = await filter_service.process_content(request)

        logger.info(f"[ContentFilterRouter] 콘텐츠 체크 완료")
        return result

    except Exception as e:
        logger.error(f"[ContentFilterRouter] 콘텐츠 체크 실패: {str(e)}")
        raise HTTPException(status_code=500, detail="콘텐츠 필터링 처리 중 오류가 발생했습니다.")
