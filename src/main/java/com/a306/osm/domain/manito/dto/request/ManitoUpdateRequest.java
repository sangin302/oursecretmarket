package com.a306.osm.domain.manito.dto.request;

import com.a306.osm.global.annotation.ExcludeFromLogging;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;

public record ManitoUpdateRequest(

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

        @NotNull(message = "PRODUCT_PRICE_REQUIRED")
        @Min(value = 100, message = "PRODUCT_PRICE_TOO_LOW")
        @Schema(description = "상품 가격 (100원 이상, 10원 단위)", example = "50000")
        Integer price,

        @Schema(description = "광고 티어 ID (1: PREMIUM, 2: BASIC, 3: LITE)", example = "1")
        Integer adTierId,

        @NotNull(message = "MANITO_FROMDATE_REQUIRED")
        @FutureOrPresent(message = "MANITO_FROMDATE_IN_PAST")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        @Schema(description = "마니또 시작일", example = "2025-09-25")
        LocalDate fromDate,

        @NotNull(message = "MANITO_TODATE_REQUIRED")
        @Future(message = "MANITO_TODATE_IN_PAST")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        @Schema(description = "마니또 종료일", example = "2025-10-01")
        LocalDate toDate
) {
}
