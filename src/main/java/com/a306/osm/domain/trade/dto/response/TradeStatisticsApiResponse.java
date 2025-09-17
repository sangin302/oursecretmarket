package com.a306.osm.domain.trade.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.util.List;

public record TradeStatisticsApiResponse(
        @Schema(description = "거래 요약 정보")
        SummaryInfo summary,

        @Schema(description = "거래 타입별 통계")
        List<TypeStatistics> byType,

        @Schema(description = "카테고리별 통계")
        List<CategoryStatistics> byCategory,

        @Schema(description = "시간대별 통계")
        List<TimelineStatistics> timeline,

        @Schema(description = "가격 분포")
        List<PriceDistribution> priceDistribution
) {

    public record SummaryInfo(
            @Schema(description = "총 거래 수", example = "245")
            long totalTrades,

            @Schema(description = "총 거래 금액", example = "3675000")
            long totalVolume,

            @Schema(description = "평균 거래 가격", example = "15000")
            int averagePrice,

            @Schema(description = "거래 완료율", example = "78.5")
            double completionRate
    ) {
    }

    public record TypeStatistics(
            @Schema(description = "거래 타입", example = "ITEM")
            String type,

            @Schema(description = "거래 수", example = "180")
            long count,

            @Schema(description = "거래 금액", example = "2700000")
            long volume,

            @Schema(description = "평균 가격", example = "15000")
            int averagePrice
    ) {
    }

    public record CategoryStatistics(
            @Schema(description = "상품 카테고리", example = "BOOKS")
            String category,

            @Schema(description = "거래 수", example = "85")
            long count,

            @Schema(description = "거래 금액", example = "1275000")
            long volume,

            @Schema(description = "평균 가격", example = "15000")
            int averagePrice
    ) {
    }

    public record TimelineStatistics(
            @Schema(description = "날짜", example = "2024-12-01")
            LocalDate date,

            @Schema(description = "거래 수", example = "25")
            long count,

            @Schema(description = "거래 금액", example = "375000")
            long volume
    ) {
    }

    public record PriceDistribution(
            @Schema(description = "가격 범위", example = "0-10000")
            String range,

            @Schema(description = "거래 수", example = "45")
            long count,

            @Schema(description = "비율", example = "18.4")
            double percentage
    ) {
    }
}
