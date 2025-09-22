package com.a306.osm.domain.news.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;

public record NewsListRequest(

        @Pattern(regexp = "^(SECURITIES|REAL_ESTATES|ECONOMIES)$", // regular expression(정규표현식) : 문자열 패턴 검사
                message = "CATEGORY_INVALID")
        @Schema(description = "뉴스 카테고리",
                example = "ECONOMIES",
                allowableValues = {"SECURITIES", "REAL_ESTATES", "ECONOMIES"})
        String category,

        @Min(value = 1, message = "PAGE_TOO_SMALL")
        @Schema(description = "페이지 번호 (1부터 시작)", example = "1",
                defaultValue = "1")
        Integer page,

        @Min(value = 1, message = "SIZE_TOO_SMALL")
        @Max(value = 10, message = "SIZE_TOO_LARGE")
        @Schema(description = "페이지당 조회할 항목 수 (1-10)",
                example = "6",
                defaultValue = "6")
        Integer size
) {
}
