package com.a306.osm.domain.trade.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "거래 통계 응답")
public record TradeStatisticsResponse(

        @Schema(description = "총 수입", example = "150000")
        int totalIncome,

        @Schema(description = "총 지출", example = "80000")
        int totalExpense,

        @Schema(description = "순 금액 (수입 - 지출)", example = "70000")
        int netAmount,

        @Schema(description = "총 거래 횟수", example = "25")
        long totalTransactions,

        @Schema(description = "조회 기간", example = "month")
        String period,

        @Schema(description = "거래 타입별 통계")
        List<TradeTypeStatistics> tradeTypeStatistics
) {

    public record TradeTypeStatistics(
            @Schema(description = "거래 타입", example = "ITEM")
            String tradeType,

            @Schema(description = "거래 타입 설명", example = "아이템")
            String description,

            @Schema(description = "수입 금액", example = "100000")
            int income,

            @Schema(description = "지출 금액", example = "50000")
            int expense,

            @Schema(description = "거래 횟수", example = "15")
            long transactionCount
    ) {
    }
}