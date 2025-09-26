from fastapi import APIRouter, HTTPException
from .schemas import ContentFilterRequest, ContentFilterResponse, ProfanityFilterResponse
from .service import ContentFilterService
import logging
from typing import Optional

# 중앙화된 로거 사용
from app.core.logging import log as logger

router = APIRouter()

# 지연 초기화를 위한 전역 변수
_filter_service: Optional[ContentFilterService] = None

def get_filter_service() -> Optional[ContentFilterService]:
    """ContentFilterService 지연 초기화 팩토리 함수"""
    global _filter_service
    if _filter_service is None:
        try:
            logger.info("[ContentFilterRouter] ContentFilterService 초기화 시작")
            _filter_service = ContentFilterService()
            logger.info("[ContentFilterRouter] ContentFilterService 초기화 성공")
        except Exception as e:
            logger.error(f"[ContentFilterRouter] ContentFilterService 초기화 실패: {e}")
            logger.error(f"[ContentFilterRouter] ChromaDB 관련 에러 - 필터링 서비스 비활성화")
            # 에러 발생 시에도 None을 반환하여 앱 크래시 방지
            return None
    return _filter_service


@router.get("/health")
async def health_check():
    """콘텐츠 필터링 서비스 헬스체크"""
    try:
        service = get_filter_service()
        if service is None:
            return {
                "status": "degraded",
                "service": "content_filter",
                "chromadb": "failed",
                "message": "ChromaDB 초기화 실패 - 기본 기능만 사용 가능"
            }

        if service.vector_store is None:
            return {
                "status": "degraded",
                "service": "content_filter",
                "chromadb": "failed",
                "message": "VectorStore 초기화 실패 - 기본 기능만 사용 가능"
            }

        # ChromaDB 상태 확인
        stats = service.vector_store.get_collection_stats()
        return {
            "status": "healthy",
            "service": "content_filter",
            "chromadb": "active",
            "collections": {
                "profanity_words": stats['profanity_count'],
                "policy_documents": stats['policy_count']
            }
        }

    except Exception as e:
        logger.error(f"[ContentFilterRouter] 헬스체크 실패: {e}")
        return {
            "status": "unhealthy",
            "service": "content_filter",
            "error": str(e)
        }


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

        # 서비스 인스턴스 가져오기 (지연 초기화)
        service = get_filter_service()
        if service is None:
            logger.warning("[ContentFilterRouter] ChromaDB 서비스 초기화 실패 - 기본 처리로 fallback")
            # ChromaDB 실패 시 기본적인 공백 제거만 수행
            return ContentFilterResponse(
                content=request.content,
                processedContent=request.content.replace(" ", "")
            )

        # 서비스에서 콘텐츠 처리
        result = await service.process_content(request)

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

        # 서비스 인스턴스 가져오기 (지연 초기화)
        service = get_filter_service()
        if service is None:
            logger.warning("[ContentFilterRouter] ChromaDB 서비스 초기화 실패 - 필터링 비활성화")
            # ChromaDB 실패 시 안전한 기본 응답
            return ProfanityFilterResponse(
                isProfane=False,
                profaneReason="ChromaDB 서비스 초기화 실패로 필터링이 비활성화되었습니다",
                profaneCategory=None
            )

        # 제목과 내용을 개별적으로 검사
        title_result = await service.detect_profanity(request.title) if request.title.strip() else None
        content_result = await service.detect_profanity(request.content) if request.content.strip() else None

        # 둘 중 하나라도 부적절하면 부적절로 판단
        if (title_result and title_result.isProfane) or (content_result and content_result.isProfane):
            # 더 구체적인 결과를 우선 반환
            result = content_result if (content_result and content_result.isProfane) else title_result
        else:
            # 둘 다 적절하면 내용 결과를 반환 (또는 기본값)
            result = content_result if content_result else title_result if title_result else ProfanityFilterResponse(
                isProfane=False, profaneReason=None, profaneCategory=None
            )

        logger.info(f"[ContentFilterRouter] 욕설 필터링 완료 - 결과: {result.isProfane}")
        return result

    except Exception as e:
        logger.error(f"[ContentFilterRouter] 욕설 필터링 실패: {str(e)}")
        # ChromaDB 관련 에러 시에도 안전한 응답 반환
        return ProfanityFilterResponse(
            isProfane=False,
            profaneReason=f"필터링 처리 중 오류 발생: {str(e)}",
            profaneCategory=None
        )


@router.get("/debug")
async def debug_chromadb_status():
    """ChromaDB 초기화 상태 및 통계 디버깅 엔드포인트"""
    try:
        service = get_filter_service()
        if service is None:
            return {
                "status": "failed",
                "error": "ChromaDB 서비스 초기화 실패",
                "chromadb_available": False,
                "vector_store": None
            }

        if service.vector_store is None:
            return {
                "status": "partial",
                "error": "VectorStore 초기화 실패",
                "chromadb_available": False,
                "service_available": True
            }

        # 통계 정보 수집
        stats = service.vector_store.get_collection_stats()
        return {
            "status": "healthy",
            "chromadb_available": True,
            "service_available": True,
            "profanity_words_count": stats['profanity_count'],
            "policy_documents_count": stats['policy_count'],
            "first_stage_threshold": service.first_stage_threshold
        }

    except Exception as e:
        logger.error(f"[ContentFilterRouter] 디버깅 정보 조회 실패: {str(e)}")
        return {
            "status": "error",
            "error": str(e),
            "chromadb_available": False
        }

@router.get("/stats")
async def get_filter_stats():
    """필터링 시스템 통계 조회"""
    try:
        service = get_filter_service()
        if service is None or service.vector_store is None:
            return {
                "status": "inactive",
                "profanity_words_count": 0,
                "policy_documents_count": 0,
                "first_stage_threshold": 0.0,
                "error": "ChromaDB 서비스가 초기화되지 않았습니다"
            }

        stats = service.vector_store.get_collection_stats()
        return {
            "status": "active",
            "profanity_words_count": stats['profanity_count'],
            "policy_documents_count": stats['policy_count'],
            "first_stage_threshold": service.first_stage_threshold
        }
    except Exception as e:
        logger.error(f"[ContentFilterRouter] 통계 조회 실패: {str(e)}")
        raise HTTPException(status_code=500, detail="통계 조회 중 오류가 발생했습니다.")
