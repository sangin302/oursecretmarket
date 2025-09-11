package com.a306.osm.domain.product.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

public record ProductCreateRequest(

        @NotBlank(message = "PRODUCT_NAME_REQUIRED")
        @Size(min = 1, max = 100, message = "PRODUCT_NAME_INVALID_LENGTH")
        @Pattern(regexp = "^[^<>]*(?<!script).*$", message = "PRODUCT_NAME_INVALID_FORMAT")
        @Schema(description = "상품명", example = "아이폰 13")
        String name,

        @NotBlank(message = "PRODUCT_TEXT_REQUIRED")
        @Size(min = 1, max = 255, message = "PRODUCT_TEXT_INVALID_LENGTH")
        @Schema(description = "상품 설명", example = "깨끗한 상태의 아이폰입니다")
        String text,

        @Size(max = 3, message = "PRODUCT_IMAGES_TOO_MANY")
        @Schema(description = "상품 이미지 URL 목록 (최대 3개)", example = "[\"https://cdn.example.com/products/image1.jpg\", \"https://your-bucket.s3.ap-northeast-2.amazonaws.com/products/image2.png\"]")
        List<String> images,

        @NotBlank(message = "PRODUCT_TYPE_REQUIRED")
        @Pattern(regexp = "^(마니또|아이템)$", message = "PRODUCT_TYPE_INVALID")
        @Schema(description = "상품 타입", example = "아이템", allowableValues = {"마니또", "아이템"})
        String type,

        @NotBlank(message = "PRODUCT_CATEGORY_REQUIRED")
        @Pattern(regexp = "^(학용품|의류|취미|미용|도서|기타)$", message = "PRODUCT_CATEGORY_INVALID")
        @Schema(description = "상품 카테고리", example = "기타", allowableValues = {"학용품", "의류", "취미", "미용", "도서", "기타"})
        String category,

        @NotNull(message = "PRODUCT_PRICE_REQUIRED")
        @Min(value = 100, message = "PRODUCT_PRICE_TOO_LOW")
        @Schema(description = "상품 가격 (100원 이상, 10원 단위)", example = "50000")
        Integer price,

        @Schema(description = "광고 티어 ID (1: Premium, 2: Basic, 3: Light)", example = "1")
        Integer adTierId
) {
}