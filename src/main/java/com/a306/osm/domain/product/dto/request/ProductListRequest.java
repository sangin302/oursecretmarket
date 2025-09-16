package com.a306.osm.domain.product.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;

public record ProductListRequest(

        @Min(value = 1, message = "PAGE_TOO_SMALL")
        @Schema(description = "페이지 번호 (1부터 시작)", example = "1", defaultValue = "1")
        Integer page,

        @Min(value = 1, message = "SIZE_TOO_SMALL")
        @Max(value = 100, message = "SIZE_TOO_LARGE")
        @Schema(description = "페이지당 항목 수 (1-100)", example = "20", defaultValue = "20")
        Integer size,

        @Pattern(regexp = "^(STATIONERY|CLOTHING|HOBBIES|BEAUTY|BOOKS|OTHERS)$", message = "PRODUCT_CATEGORY_INVALID")
        @Schema(description = "카테고리 필터", example = "OTHERS", allowableValues = {"STATIONERY", "CLOTHING", "HOBBIES", "BEAUTY", "BOOKS", "OTHERS"})
        String category,

        @Schema(description = "판매 상태 필터 (true: 판매완료, false: 판매중)", example = "false")
        Boolean boolSold,

        @Pattern(regexp = "^(CREATED_AT|PRICE|AD_TIER)$", message = "SORT_BY_INVALID")
        @Schema(description = "정렬 기준", example = "CREATED_AT", allowableValues = {"CREATED_AT", "PRICE", "AD_TIER"}, defaultValue = "CREATED_AT")
        String sortBy,

        @Pattern(regexp = "^(ASC|DESC)$", message = "ORDER_INVALID")
        @Schema(description = "정렬 순서", example = "DESC", allowableValues = {"ASC", "DESC"}, defaultValue = "DESC")
        String order
) {
}