package com.a306.osm.domain.trade.dto.request;

import com.a306.osm.domain.trade.entity.TradeType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "거래 내역 생성 요청")
public record TradeHistoryCreateRequest(

        @Schema(description = "거래 가격 (양수: 수입, 음수: 지출)", example = "50000")
        @NotNull(message = "거래 가격은 필수입니다")
        Integer price,

        @Schema(description = "거래 타입", example = "ITEM")
        @NotNull(message = "거래 타입은 필수입니다")
        TradeType tradeType,

        @Schema(description = "상품 ID (상품 거래인 경우)", example = "1")
        Integer productId,

        @Schema(description = "예치금 ID (예치금 거래인 경우)", example = "1")
        Integer depositId
) {
}