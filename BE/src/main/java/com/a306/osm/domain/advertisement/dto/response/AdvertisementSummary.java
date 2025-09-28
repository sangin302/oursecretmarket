package com.a306.osm.domain.advertisement.dto.response;

import com.a306.osm.global.annotation.ExcludeFromLogging;
import com.a306.osm.global.constants.ProductCategory;
import com.a306.osm.global.constants.TradeType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.time.LocalDateTime;

public record AdvertisementSummary(
        @Schema(description = "상품 ID", example = "1")
        Integer productId,

        @Schema(description = "상품명", example = "아이폰 13")
        String name,

        @ExcludeFromLogging
        @Schema(description = "대표 이미지 URL", example = "https://cdn.example.com/products/image1.jpg")
        String thumbnailImage,

        @Schema(description = "상품 타입", example = "ITEM")
        TradeType type,

        @Schema(description = "상품 카테고리", example = "OTHERS")
        ProductCategory category,

        @Min(value = 0, message = "PRICE_MIN_INVALID")
        @Schema(description = "상품 가격", example = "50000")
        int price,

        @Min(value = 1, message = "PRODUCT_AD_TIER_INVALID")
        @Max(value = 3, message = "PRODUCT_AD_TIER_INVALID")
        @Schema(description = "광고 티어 ID", example = "1")
        Integer adTierId,

        @Schema(description = "등록 일시", example = "2025-01-01T00:00:00Z")
        LocalDateTime createdAt
) {
}
