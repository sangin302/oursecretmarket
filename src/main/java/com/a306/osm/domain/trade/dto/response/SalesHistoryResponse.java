package com.a306.osm.domain.trade.dto.response;

import com.a306.osm.domain.product.dto.response.ProductListResponse;
import com.a306.osm.global.annotation.ExcludeFromLogging;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;

public record SalesHistoryResponse(
        @Schema(description = "판매 상품 목록")
        List<SaleInfo> sales,

        @Schema(description = "페이지네이션 정보")
        ProductListResponse.PaginationInfo pagination
) {

    public record SaleInfo(
            @Schema(description = "상품 ID", example = "2001")
            Integer productId,

            @Schema(description = "상품명", example = "수학 문제집")
            String productName,

            @Schema(description = "상품 가격", example = "15000")
            int productPrice,

            @ExcludeFromLogging
            @Schema(description = "상품 이미지 URL 배열", example = "[\"https://cdn.example.com/image1.jpg\"]")
            String[] productImageUrl,

            @Schema(description = "거래 완료 일시", example = "2025-01-01T10:00:00Z")
            LocalDateTime completedAt,

            @Schema(description = "예치금 목록")
            List<DepositInfo> deposits
    ) {

        public record DepositInfo(
                @Schema(description = "예치금 ID", example = "3001")
                Integer id,

                @Schema(description = "예치금", example = "15000")
                int price,

                @Schema(description = "처리 여부", example = "true")
                boolean boolProcessed,

                @Schema(description = "등록 일시", example = "2024-12-31T15:00:00Z")
                LocalDateTime createdAt,

                @Schema(description = "처리 일시", example = "2025-01-01T10:00:00Z")
                LocalDateTime processedAt,

                @Schema(description = "구매자 ID", example = "1002")
                int buyerId
        ) {
        }
    }
}
