package com.a306.osm.domain.trade.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

public record TradeHistoryRequest(

        @Schema(description = "페이지 번호 (기본값: 1)", example = "1", minimum = "1")
        @Min(value = 1, message = "페이지 번호는 1 이상이어야 합니다.")
        int page,

        @Schema(description = "페이지당 항목 수 (기본값: 20)", example = "20", minimum = "1")
        @Min(value = 1, message = "페이지당 항목 수는 1 이상이어야 합니다.")
        int pageSize,

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        @Schema(description = "조회 시작일", example = "2025-01-01")
        LocalDate fromDate,

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        @Schema(description = "조회 종료일", example = "2025-01-31")
        LocalDate toDate
) {
}

