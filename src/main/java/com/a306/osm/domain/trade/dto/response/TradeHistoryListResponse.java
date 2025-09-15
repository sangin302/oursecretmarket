package com.a306.osm.domain.trade.dto.response;

import com.a306.osm.domain.product.dto.response.ProductListResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "거래 내역 목록 조회 응답")
public record TradeHistoryListResponse(

        @Schema(description = "거래 내역 목록")
        List<TradeHistoryResponse> tradeHistories,

        @Schema(description = "페이지네이션 정보")
        ProductListResponse.PaginationInfo pagination
) {
}