package com.a306.osm.domain.deposit.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record DepositCreateRequest(

        @NotNull(message = "PRODUCT_ID_REQUIRED")
        @Schema(description = "상품 ID", example = "1")
        Integer productId,

        @NotNull(message = "DEPOSIT_PRICE_REQUIRED")
        @Min(value = 100, message = "DEPOSIT_PRICE_TOO_LOW")
        @Schema(description = "예치금 (100원 이상, 10원 단위)", example = "5000")
        Integer price
) {
}
