package com.a306.osm.domain.news.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record NewsListRequest(

        @Min(value = 1, message = "PAGE_TOO_SMALL")
        @Schema(description = "페이지 번호 (1부터 시작)", example = "1",
                defaultValue = "1")
        Integer page,

        @Min(value = 1, message = "SIZE_TOO_SMALL")
        @Max(value = 10, message = "SIZE_TOO_LARGE")
        @Schema(description = "페이지당 조회할 항목 수 (1-10)",
                example = "6",
                defaultValue = "6")
        Integer size,

        @NotNull(message = "START_DATE_REQUIRED")
        @Schema(description = "조회 시작일(포함) - YYYY-MM-DD", example = "2025-09-01", required = true)
        LocalDate startDate,

        @NotNull(message = "END_DATE_REQUIRED")
        @Schema(description = "조회 종료일(포함) - YYYY-MM-DD", example = "2025-09-03", required = true)
        LocalDate endDate
) {
}
