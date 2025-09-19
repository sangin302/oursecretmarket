package com.a306.osm.domain.trade.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;

public record TradeHistoryRequest(

        @Schema(description = "페이지 번호 (기본값: 1)", example = "1", minimum = "1")
        @Min(value = 1, message = "페이지 번호는 1 이상이어야 합니다.")
        int page,

        @Schema(description = "페이지당 항목 수 (기본값: 20)", example = "20", minimum = "1")
        @Min(value = 1, message = "페이지당 항목 수는 1 이상이어야 합니다.")
        int pageSize,

        @Schema(description = "조회 시작 일시 (ISO 8601)")
        String fromDate,

        @Schema(description = "조회 종료 일시 (ISO 8601)")
        String toDate
) {
}

