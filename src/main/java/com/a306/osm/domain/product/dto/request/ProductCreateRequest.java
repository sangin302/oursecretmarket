package com.a306.osm.domain.product.dto.request;

import com.a306.osm.global.annotation.ExcludeFromLogging;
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

        @ExcludeFromLogging
        @Size(max = 3, message = "PRODUCT_IMAGES_TOO_MANY")
        @Schema(description = "상품 이미지 URL 배열 (최대 3개)", example = "[\"https://cdn.example.com/products/image1.jpg\", \"https://your-bucket.s3.ap-northeast-2.amazonaws.com/products/image2.png\"]")
        List<String> images,

        @NotBlank(message = "PRODUCT_TYPE_REQUIRED")
        @Pattern(regexp = "^(MANITO|ITEM)$", message = "PRODUCT_TYPE_INVALID")
        @Schema(description = "상품 타입", example = "ITEM", allowableValues = {"MANITO", "ITEM"})
        String type,

        @NotBlank(message = "PRODUCT_CATEGORY_REQUIRED")
        @Pattern(regexp = "^(STATIONERY|CLOTHING|HOBBIES|BEAUTY|BOOKS|OTHERS)$", message = "PRODUCT_CATEGORY_INVALID")
        @Schema(description = "상품 카테고리", example = "OTHERS", allowableValues = {"STATIONERY", "CLOTHING", "HOBBIES", "BEAUTY", "BOOKS", "OTHERS"})
        String category,

        @NotNull(message = "PRODUCT_PRICE_REQUIRED")
        @Min(value = 100, message = "PRODUCT_PRICE_TOO_LOW")
        @Schema(description = "상품 가격 (100원 이상, 10원 단위)", example = "50000")
        Integer price,

        @Schema(description = "광고 티어 ID (1: PREMIUM, 2: BASIC, 3: LITE)", example = "1")
        Integer adTierId
) {
}
