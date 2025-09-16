package com.a306.osm.domain.deposit.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record DepositCompleteRequest(

        @NotNull(message = "DEPOSIT_ID_REQUIRED")
        @Schema(description = "예치금 ID", example = "9876")
        Integer depositId,

        @NotNull(message = "FINAL_PRICE_REQUIRED")
        @Min(value = 100, message = "FINAL_PRICE_TOO_LOW")
        @Schema(description = "최종 거래 가격 (100원 이상, 10원 단위)", example = "5000")
        Integer finalPrice
) {
}
