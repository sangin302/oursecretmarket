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

public record ManitoCreateRequest(

        @NotBlank(message = "PRODUCT_NAME_REQUIRED")
        @Size(min = 1, max = 100, message = "PRODUCT_NAME_INVALID_LENGTH")
        @Pattern(regexp = "^[^<>]*(?<!script).*$", message = "PRODUCT_NAME_INVALID_FORMAT")
        @Schema(description = "마니또명", example = "개발 1팀 마니또")
        String name,

        @NotBlank(message = "PRODUCT_TEXT_REQUIRED")
        @Size(min = 1, max = 255, message = "PRODUCT_TEXT_INVALID_LENGTH")
        @Schema(description = "마니또 설명", example = "팀워크 증진을 위한 마니또 이벤트")
        String text,

        @ExcludeFromLogging
        @Size(max = 3, message = "PRODUCT_IMAGES_TOO_MANY")
        @Schema(description = "마니또 이미지 URL 배열 (최대 3개)", example = "[\"https://cdn.example.com/products/image1.jpg\"]")
        List<String> images,

        @NotNull(message = "PRODUCT_PRICE_REQUIRED")
        @Min(value = 100, message = "PRODUCT_PRICE_TOO_LOW")
        @Schema(description = "상품 가격 (100원 이상, 10원 단위)", example = "10000")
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
