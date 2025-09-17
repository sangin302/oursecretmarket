"""
요약 모니터링 서비스
TextRank, AI 요약 성능 추적 및 통계 수집
"""
import time
import logging
from typing import Dict, List, Optional
from datetime import datetime, timedelta
from dataclasses import dataclass, field
from enum import Enum


logger = logging.getLogger(__name__)


class SummaryMethod(Enum):
    TEXTRANK = "textrank"
    AI_GPT = "ai_gpt"
    SIMPLE = "simple"


class SummaryStatus(Enum):
    SUCCESS = "success"
    FAILURE = "failure"
    TIMEOUT = "timeout"
    ERROR = "error"


@dataclass
class SummaryMetrics:
    """요약 메트릭 데이터"""
    method: SummaryMethod
    status: SummaryStatus
    duration: float  # 처리 시간 (초)
    input_length: int
    output_length: int
    category: str = ""
    error_message: str = ""
    timestamp: datetime = field(default_factory=datetime.now)


class MonitoringService:
    """요약 성능 모니터링 서비스"""
    
    def __init__(self):
        self.metrics: List[SummaryMetrics] = []
        self.start_time = datetime.now()
        
        # 실시간 카운터
        self.counters = {
            "textrank_requests": 0,
            "textrank_success": 0,
            "textrank_failure": 0,
            "ai_requests": 0,
            "ai_success": 0,
            "ai_failure": 0,
            "total_requests": 0,
            "total_errors": 0
        }
        
        # 성능 임계값
        self.thresholds = {
            "max_response_time": 90.0,  # 90초 (GMS 응답 시간에 맞춰 조정)
            "min_success_rate": 0.8,    # 80%
            "max_error_rate": 0.5       # 50% (GMS API 불안정 상황 고려)
        }
        
        logger.info(f"모니터링 서비스 초기화 완료 - 에러율 임계값: {self.thresholds['max_error_rate']:.1%}, " +
                   f"응답시간 임계값: {self.thresholds['max_response_time']}초")
    
    def record_summary(self, metrics: SummaryMetrics):
        """요약 메트릭 기록"""
        self.metrics.append(metrics)
        self._update_counters(metrics)
        self._check_thresholds(metrics)
        
        logger.info(
            f"요약 기록: {metrics.method.value} - "
            f"{metrics.status.value} - {metrics.duration:.2f}s - "
            f"{metrics.input_length}→{metrics.output_length}자 - "
            f"카테고리: {metrics.category}" +
            (f" - 오류: {metrics.error_message}" if metrics.error_message else "")
        )
    
    def _update_counters(self, metrics: SummaryMetrics):
        """실시간 카운터 업데이트"""
        self.counters["total_requests"] += 1
        
        if metrics.method == SummaryMethod.TEXTRANK:
            self.counters["textrank_requests"] += 1
            if metrics.status == SummaryStatus.SUCCESS:
                self.counters["textrank_success"] += 1
                logger.debug(f"TextRank 성공: {metrics.category} - {metrics.input_length}→{metrics.output_length}자")
            else:
                self.counters["textrank_failure"] += 1
                logger.warning(f"TextRank 실패: {metrics.category} - 오류: {metrics.error_message}")
        
        elif metrics.method == SummaryMethod.AI_GPT:
            self.counters["ai_requests"] += 1
            if metrics.status == SummaryStatus.SUCCESS:
                self.counters["ai_success"] += 1
                logger.info(f"AI 요약 성공: {metrics.category} - {metrics.input_length}→{metrics.output_length}자")
            else:
                self.counters["ai_failure"] += 1
                logger.warning(f"AI 요약 실패: {metrics.category} - 오류: {metrics.error_message}")
        
        if metrics.status != SummaryStatus.SUCCESS:
            self.counters["total_errors"] += 1
            logger.error(f"에러 카운트 증가: 총 에러 {self.counters['total_errors']}/{self.counters['total_requests']} " +
                        f"({self.counters['total_errors']/self.counters['total_requests']:.2%}) - " +
                        f"방법: {metrics.method.value}, 상태: {metrics.status.value}, 오류: {metrics.error_message}")
    
    def _check_thresholds(self, metrics: SummaryMetrics):
        """임계값 체크 및 알림"""
        # 응답 시간 체크
        if metrics.duration > self.thresholds["max_response_time"]:
            logger.warning(
                f"느린 응답 시간 감지: {metrics.duration:.2f}s "
                f"(임계값: {self.thresholds['max_response_time']}s)"
            )
        
        # 에러율 체크
        if self.counters["total_requests"] >= 10:  # 최소 10건 이후 체크
            error_rate = self.counters["total_errors"] / self.counters["total_requests"]
            
            # 매 요청마다 현재 상태 로깅 (5건마다)
            if self.counters["total_requests"] % 5 == 0:
                logger.info(f"현재 요약 상태: 총 {self.counters['total_requests']}건 " +
                           f"(AI성공: {self.counters['ai_success']}, AI실패: {self.counters['ai_failure']}, " +
                           f"TextRank성공: {self.counters['textrank_success']}, TextRank실패: {self.counters['textrank_failure']}) " +
                           f"에러율: {error_rate:.2%}")
            
            if error_rate > self.thresholds["max_error_rate"]:
                logger.error(
                    f"높은 에러율 감지: {error_rate:.2%} "
                    f"(임계값: {self.thresholds['max_error_rate']:.2%}) - "
                    f"총 요청: {self.counters['total_requests']}, 총 에러: {self.counters['total_errors']}"
                )
                logger.error(f"에러 상세: AI실패 {self.counters['ai_failure']}건, TextRank실패 {self.counters['textrank_failure']}건")
    
    def get_summary_stats(self, hours: int = 24) -> Dict:
        """요약 통계 조회"""
        cutoff_time = datetime.now() - timedelta(hours=hours)
        recent_metrics = [m for m in self.metrics if m.timestamp >= cutoff_time]
        
        if not recent_metrics:
            return {
                "period_hours": hours,
                "total_requests": 0,
                "success_rate": 0.0,
                "average_response_time": 0.0,
                "methods": {},
                "categories": {}
            }
        
        # 전체 통계
        total = len(recent_metrics)
        successful = len([m for m in recent_metrics if m.status == SummaryStatus.SUCCESS])
        
        # 메서드별 통계
        method_stats = {}
        for method in SummaryMethod:
            method_metrics = [m for m in recent_metrics if m.method == method]
            if method_metrics:
                method_successful = len([m for m in method_metrics if m.status == SummaryStatus.SUCCESS])
                method_stats[method.value] = {
                    "total": len(method_metrics),
                    "successful": method_successful,
                    "success_rate": method_successful / len(method_metrics),
                    "avg_response_time": sum(m.duration for m in method_metrics) / len(method_metrics)
                }
        
        # 카테고리별 통계
        category_stats = {}
        for metrics in recent_metrics:
            if metrics.category:
                if metrics.category not in category_stats:
                    category_stats[metrics.category] = {"total": 0, "successful": 0}
                category_stats[metrics.category]["total"] += 1
                if metrics.status == SummaryStatus.SUCCESS:
                    category_stats[metrics.category]["successful"] += 1
        
        # 성공률 계산
        for category in category_stats:
            stats = category_stats[category]
            stats["success_rate"] = stats["successful"] / stats["total"] if stats["total"] > 0 else 0
        
        return {
            "period_hours": hours,
            "total_requests": total,
            "successful_requests": successful,
            "success_rate": successful / total if total > 0 else 0,
            "average_response_time": sum(m.duration for m in recent_metrics) / total,
            "methods": method_stats,
            "categories": category_stats,
            "recent_errors": [
                {
                    "timestamp": m.timestamp.isoformat(),
                    "method": m.method.value,
                    "error": m.error_message,
                    "category": m.category
                }
                for m in recent_metrics[-10:] if m.status != SummaryStatus.SUCCESS
            ]
        }
    
    def get_real_time_counters(self) -> Dict:
        """실시간 카운터 조회"""
        uptime = (datetime.now() - self.start_time).total_seconds()
        
        textrank_total = self.counters["textrank_success"] + self.counters["textrank_failure"]
        ai_total = self.counters["ai_success"] + self.counters["ai_failure"]
        
        return {
            "uptime_seconds": uptime,
            "total_requests": self.counters["total_requests"],
            "total_errors": self.counters["total_errors"],
            "overall_success_rate": (
                (self.counters["total_requests"] - self.counters["total_errors"]) 
                / max(self.counters["total_requests"], 1)
            ),
            "textrank": {
                "success": self.counters["textrank_success"],
                "failure": self.counters["textrank_failure"],
                "success_rate": (
                    self.counters["textrank_success"] / max(textrank_total, 1)
                )
            },
            "ai_gpt": {
                "success": self.counters["ai_success"],
                "failure": self.counters["ai_failure"], 
                "success_rate": (
                    self.counters["ai_success"] / max(ai_total, 1)
                )
            },
            "requests_per_minute": (
                self.counters["total_requests"] / max(uptime / 60, 1)
            )
        }
    
    def reset_counters(self):
        """카운터 리셋"""
        logger.info("모니터링 카운터를 리셋합니다")
        for key in self.counters:
            self.counters[key] = 0
        self.start_time = datetime.now()
    
    def cleanup_old_metrics(self, days: int = 7):
        """오래된 메트릭 정리"""
        cutoff_time = datetime.now() - timedelta(days=days)
        before_count = len(self.metrics)
        self.metrics = [m for m in self.metrics if m.timestamp >= cutoff_time]
        after_count = len(self.metrics)
        
        cleaned_count = before_count - after_count
        if cleaned_count > 0:
            logger.info(f"오래된 메트릭 {cleaned_count}개 정리 완료")
        
        return cleaned_count


# 싱글톤 인스턴스
monitoring_service = MonitoringService()
