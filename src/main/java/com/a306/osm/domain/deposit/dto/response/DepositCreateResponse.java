package com.a306.osm.domain.deposit.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

public record DepositCreateResponse(

        @Schema(description = "예치금 정보")
        DepositInfo deposit,

        @Schema(description = "지갑 스냅샷")
        WalletSnapshot walletSnapshot
) {

    public record DepositInfo(
            @Schema(description = "예치금 ID", example = "9876")
            Integer id,

            @Schema(description = "상품 ID", example = "1")
            Integer productId,

            @Schema(description = "예치금액", example = "5000")
            int price,

            @Schema(description = "처리 상태", example = "false")
            boolean boolProcessed,

            @Schema(description = "등록 일시", example = "2025-09-07T13:45:00Z")
            LocalDateTime createdAt
    ) {
    }

    public record WalletSnapshot(
            @Schema(description = "총 쌀", example = "30000")
            int ssalTotal,

            @Schema(description = "예치된 쌀", example = "5000")
            int ssalReserved,

            @Schema(description = "사용 가능한 쌀", example = "25000")
            int ssalAvailable
    ) {
    }
}
