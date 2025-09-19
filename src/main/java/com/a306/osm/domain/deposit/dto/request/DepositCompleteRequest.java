package com.a306.osm.domain.deposit.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record DepositCompleteRequest(

        @NotNull(message = "DEPOSIT_ID_REQUIRED")
        @Schema(description = "예치금 ID", example = "9876")
        Integer depositId
) {
}
