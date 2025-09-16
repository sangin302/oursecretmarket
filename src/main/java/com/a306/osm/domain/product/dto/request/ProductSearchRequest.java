package com.a306.osm.domain.product.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ProductSearchRequest(

        @NotBlank(message = "SEARCH_KEYWORD_REQUIRED")
        @Size(min = 1, max = 50, message = "SEARCH_KEYWORD_INVALID_LENGTH")
        @Schema(description = "검색 키워드", example = "아이폰")
        String keyword,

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

        @Pattern(regexp = "^(MANITO|ITEM)$", message = "PRODUCT_TYPE_INVALID")
        @Schema(description = "상품 타입 필터", example = "ITEM", allowableValues = {"MANITO", "ITEM"})
        String type,

        @Min(value = 0, message = "PRICE_MIN_INVALID")
        @Schema(description = "최소 가격", example = "10000")
        Integer priceMin,

        @Min(value = 0, message = "PRICE_MAX_INVALID")
        @Schema(description = "최대 가격", example = "100000")
        Integer priceMax
) {
}