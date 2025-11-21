package com.a306.osm.domain.quiz.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

public record QuizHistoriesRequest(

        @Min(value = 1, message = "PAGE_TOO_SMALL")
        @Schema(description = "페이지 번호 (1부터 시작)", example = "1", defaultValue = "1")
        Integer page,

        @Min(value = 1, message = "SIZE_TOO_SMALL")
        @Max(value = 100, message = "SIZE_TOO_LARGE")
        @Schema(description = "페이지당 항목 수 (1-100)", example = "10", defaultValue = "10")
        Integer size,

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        @Schema(description = "조회 시작일 (YYYY-MM-DD)", example = "2024-01-01", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
        LocalDate fromDate,

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        @Schema(description = "조회 종료일 (YYYY-MM-DD)", example = "2024-01-31", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
        LocalDate toDate
) {
}
