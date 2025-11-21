"""
요약 모니터링 및 설정 관리 API 라우터
통계, 설정 변경, 성능 모니터링 엔드포인트
"""
from fastapi import APIRouter, HTTPException, Query
from pydantic import BaseModel
from typing import Dict, Any, Optional
from datetime import datetime

from ...shared.services.monitoring_service import monitoring_service, SummaryMethod, SummaryStatus
from ...shared.services.summary_config import config_service, SUMMARY_MODE

router = APIRouter(tags=["모니터링"])


# 스키마 정의
class SummaryConfigUpdate(BaseModel):
    """요약 설정 업데이트 요청"""
    mode: Optional[str] = None
    textrank: Optional[Dict[str, Any]] = None
    ai: Optional[Dict[str, Any]] = None
    limits: Optional[Dict[str, Any]] = None
    quality_thresholds: Optional[Dict[str, Any]] = None


class MetricsResponse(BaseModel):
    """메트릭 응답"""
    success: bool
    data: Dict[str, Any]
    timestamp: datetime


@router.get("/stats", 
    response_model=MetricsResponse,
    summary="요약 통계 조회",
    description="지정된 시간 동안의 요약 성능 통계를 조회합니다."
)
async def get_summary_stats(
    hours: int = Query(24, ge=1, le=168, description="조회할 시간 범위 (1-168시간)")
):
    """요약 통계 조회"""
    try:
        stats = monitoring_service.get_summary_stats(hours=hours)
        
        return MetricsResponse(
            success=True,
            data=stats,
            timestamp=datetime.now()
        )
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"통계 조회 실패: {str(e)}")


@router.get("/realtime",
    response_model=MetricsResponse,
    summary="실시간 카운터 조회",
    description="실시간 요약 성능 카운터를 조회합니다."
)
async def get_realtime_metrics():
    """실시간 메트릭 조회"""
    try:
        metrics = monitoring_service.get_real_time_counters()
        
        return MetricsResponse(
            success=True,
            data=metrics,
            timestamp=datetime.now()
        )
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"실시간 메트릭 조회 실패: {str(e)}")


@router.get("/health",
    summary="요약 서비스 상태 체크",
    description="요약 서비스의 전반적인 상태를 확인합니다."
)
async def check_summary_health():
    """요약 서비스 헬스체크"""
    try:
        counters = monitoring_service.get_real_time_counters()
        stats = monitoring_service.get_summary_stats(hours=1)  # 최근 1시간
        
        # 상태 판정
        health_status = "healthy"
        issues = []
        
        # 성공률 체크 (80% 미만이면 경고)
        if counters["overall_success_rate"] < 0.8 and counters["total_requests"] >= 5:
            health_status = "warning"
            issues.append(f"낮은 성공률: {counters['overall_success_rate']:.2%}")
        
        # 에러율 체크 (20% 초과하면 경고)
        error_rate = counters["total_errors"] / max(counters["total_requests"], 1)
        if error_rate > 0.2 and counters["total_requests"] >= 5:
            health_status = "warning"
            issues.append(f"높은 에러율: {error_rate:.2%}")
        
        # 요청률 체크 (너무 높으면 경고)
        if counters["requests_per_minute"] > 60:  # 분당 60건 초과
            health_status = "warning"
            issues.append(f"높은 요청률: {counters['requests_per_minute']:.1f}/분")
        
        return {
            "status": health_status,
            "timestamp": datetime.now(),
            "issues": issues,
            "summary": {
                "total_requests": counters["total_requests"],
                "success_rate": f"{counters['overall_success_rate']:.2%}",
                "error_rate": f"{error_rate:.2%}",
                "uptime_hours": f"{counters['uptime_seconds'] / 3600:.1f}",
                "requests_per_minute": f"{counters['requests_per_minute']:.1f}"
            },
            "services": {
                "textrank": {
                    "status": "active",
                    "success_rate": f"{counters['textrank']['success_rate']:.2%}"
                },
                "ai_gpt": {
                    "status": "active" if config_service.get_ai_config().enable_fallback else "disabled",
                    "success_rate": f"{counters['ai_gpt']['success_rate']:.2%}"
                }
            }
        }
    except Exception as e:
        return {
            "status": "error",
            "timestamp": datetime.now(),
            "error": str(e)
        }


@router.get("/config",
    summary="요약 설정 조회",
    description="현재 요약 서비스 설정을 조회합니다."
)
async def get_summary_config():
    """요약 설정 조회"""
    try:
        config = config_service.get_all_configs()
        
        return {
            "success": True,
            "data": config,
            "timestamp": datetime.now()
        }
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"설정 조회 실패: {str(e)}")


@router.put("/config",
    summary="요약 설정 업데이트",
    description="요약 서비스 설정을 업데이트합니다."
)
async def update_summary_config(
    config_update: SummaryConfigUpdate,
    category: Optional[str] = Query(None, description="특정 카테고리 설정 (선택사항)")
):
    """요약 설정 업데이트"""
    try:
        updated_items = []
        
        # 모드 확인 (ai_preferred만 지원)
        if config_update.mode:
            if config_update.mode != SUMMARY_MODE:
                raise HTTPException(
                    status_code=400, 
                    detail=f"잘못된 모드: {config_update.mode}. 지원되는 모드: {SUMMARY_MODE}"
                )
            updated_items.append(f"mode: {config_update.mode} (확인됨)")
        
        # TextRank 설정 업데이트
        if config_update.textrank:
            config_service.update_textrank_config(config_update.textrank, category)
            updated_items.append("textrank")
        
        # AI 설정 업데이트
        if config_update.ai:
            config_service.update_ai_config(config_update.ai, category)
            updated_items.append("ai")
        
        # 제한 설정 업데이트
        if config_update.limits:
            config_service.update_limits(config_update.limits)
            updated_items.append("limits")
        
        # 품질 임계값 업데이트
        if config_update.quality_thresholds:
            config_service.update_quality_thresholds(config_update.quality_thresholds)
            updated_items.append("quality_thresholds")
        
        return {
            "success": True,
            "message": f"설정 업데이트 완료: {', '.join(updated_items)}",
            "category": category,
            "timestamp": datetime.now()
        }
    
    except HTTPException:
        raise
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"설정 업데이트 실패: {str(e)}")


@router.post("/config/reset",
    summary="설정 초기화",
    description="모든 요약 설정을 기본값으로 초기화합니다."
)
async def reset_config():
    """설정 기본값으로 리셋"""
    try:
        config_service.reset_to_defaults()
        
        return {
            "success": True,
            "message": "모든 설정이 기본값으로 초기화되었습니다",
            "timestamp": datetime.now()
        }
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"설정 초기화 실패: {str(e)}")


@router.post("/counters/reset",
    summary="카운터 리셋",
    description="실시간 모니터링 카운터를 리셋합니다."
)
async def reset_counters():
    """모니터링 카운터 리셋"""
    try:
        monitoring_service.reset_counters()
        
        return {
            "success": True,
            "message": "모니터링 카운터가 리셋되었습니다",
            "timestamp": datetime.now()
        }
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"카운터 리셋 실패: {str(e)}")


@router.post("/cleanup",
    summary="오래된 데이터 정리",
    description="지정된 일수보다 오래된 메트릭 데이터를 정리합니다."
)
async def cleanup_old_data(
    days: int = Query(7, ge=1, le=30, description="보관할 일수 (1-30일)")
):
    """오래된 메트릭 데이터 정리"""
    try:
        monitoring_service.cleanup_old_metrics(days=days)
        
        return {
            "success": True,
            "message": f"{days}일보다 오래된 데이터가 정리되었습니다",
            "timestamp": datetime.now()
        }
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"데이터 정리 실패: {str(e)}")


@router.get("/dashboard",
    summary="모니터링 대시보드 데이터",
    description="대시보드에 표시할 종합 모니터링 데이터를 조회합니다."
)
async def get_dashboard_data():
    """대시보드 데이터 조회"""
    try:
        # 실시간 카운터
        realtime = monitoring_service.get_real_time_counters()
        
        # 최근 24시간 통계
        stats_24h = monitoring_service.get_summary_stats(hours=24)
        
        # 최근 1시간 통계
        stats_1h = monitoring_service.get_summary_stats(hours=1)
        
        # 현재 설정
        config = config_service.get_all_configs()
        
        return {
            "success": True,
            "data": {
                "realtime": realtime,
                "stats_24h": stats_24h,
                "stats_1h": stats_1h,
                "config": {
                    "mode": config["mode"],
                    "ai_enabled": config["ai"]["enable_fallback"],
                    "max_tokens": config["ai"]["max_tokens"],
                    "temperature": config["ai"]["temperature"]
                }
            },
            "timestamp": datetime.now()
        }
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"대시보드 데이터 조회 실패: {str(e)}")
