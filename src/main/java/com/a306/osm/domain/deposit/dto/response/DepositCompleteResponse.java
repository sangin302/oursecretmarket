package com.a306.osm.domain.deposit.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

public record DepositCompleteResponse(

        @Schema(description = "완료된 거래 정보")
        TradeInfo trade,

        @Schema(description = "업데이트된 상품 정보")
        ProductInfo product
) {

    public record TradeInfo(
            @Schema(description = "예치금 ID", example = "9876")
            Integer depositId,

            @Schema(description = "최종 거래 가격", example = "5000")
            int finalPrice,

            @Schema(description = "거래 완료 일시", example = "2025-09-07T14:30:00Z")
            LocalDateTime processedAt,

            @Schema(description = "구매자 정보")
            UserInfo buyer,

            @Schema(description = "판매자 정보")
            UserInfo seller
    ) {
    }

    public record ProductInfo(
            @Schema(description = "상품 ID", example = "1")
            Integer productId,

            @Schema(description = "상품명", example = "아이폰 13")
            String name,

            @Schema(description = "판매 완료 상태", example = "true")
            boolean boolSold
    ) {
    }

    public record UserInfo(
            @Schema(description = "사용자 ID", example = "123")
            int userId,

            @Schema(description = "닉네임", example = "홍길동")
            String nickname
    ) {
    }
}
