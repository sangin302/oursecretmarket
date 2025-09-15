package com.a306.osm.domain.trade.dto.request;

import com.a306.osm.domain.trade.entity.TradeType;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "거래 통계 조회 요청")
public record TradeStatisticsRequest(

        @Schema(description = "조회 기간 (month, year)", example = "month")
        String period,

        @Schema(description = "거래 타입 필터", example = "ITEM")
        TradeType type,

        @Schema(description = "시작 일시 (yyyy-MM-dd)", example = "2024-01-01")
        String startDate,

        @Schema(description = "종료 일시 (yyyy-MM-dd)", example = "2024-12-31")
        String endDate
) {
}