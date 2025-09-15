package com.a306.osm.domain.trade.dto.response;

import com.a306.osm.domain.trade.entity.TradeType;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "거래 내역 상세 정보")
public record TradeHistoryResponse(

        @Schema(description = "거래 내역 ID", example = "1")
        Long id,

        @Schema(description = "거래 가격 (양수: 수입, 음수: 지출)", example = "50000")
        int price,

        @Schema(description = "거래 타입", example = "ITEM")
        TradeType tradeType,

        @Schema(description = "거래 타입 설명", example = "아이템")
        String tradeTypeDescription,

        @Schema(description = "사용자 ID", example = "1")
        int userId,

        @Schema(description = "상품 ID", example = "1")
        Integer productId,

        @Schema(description = "예치금 ID", example = "1")
        Integer depositId,

        @Schema(description = "거래 일시", example = "2024-01-15T10:30:00Z")
        LocalDateTime createdAt,

        @Schema(description = "관련 상품 정보")
        ProductInfo productInfo
) {

    public record ProductInfo(
            @Schema(description = "상품 ID", example = "1")
            Long productId,

            @Schema(description = "상품명", example = "아이폰 13")
            String name,

            @Schema(description = "상품 이미지", example = "https://example.com/image.jpg")
            String imageUrl
    ) {
    }
}