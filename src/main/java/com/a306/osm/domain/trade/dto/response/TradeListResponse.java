package com.a306.osm.domain.trade.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;

public record TradeListResponse(
        @Schema(description = "거래 내역 목록")
        List<TradeInfo> trades,
        @Schema(description = "페이지네이션 정보")
        PaginationInfo pagination
) {

    public record TradeInfo(
            @Schema(description = "거래 ID", example = "201")
            Integer tradeId,
            @Schema(description = "사용자 ID", example = "1001")
            Integer userId,
            @Schema(description = "제목", example = "허니버터칩")
            String title,
            @Schema(description = "거래 쌀", example = "20000")
            int ssal,
            @Schema(description = "거래 후 총 쌀", example = "150000")
            int totalSsal,
            @Schema(description = "거래 타입", example = "ITEM")
            String tradeType,
            @Schema(description = "생성 일시", example = "2025-01-12T09:00:00Z")
            LocalDateTime createdAt
    ) {
    }

    public record PaginationInfo(
            @Schema(description = "현재 페이지", example = "1")
            int currentPage,
            @Schema(description = "페이지 크기", example = "10")
            int pageSize,
            @Schema(description = "전체 항목 수", example = "12")
            long totalElements,
            @Schema(description = "전체 페이지 수", example = "2")
            int totalPages,
            @Schema(description = "다음 페이지 존재 여부", example = "true")
            boolean hasNext,
            @Schema(description = "이전 페이지 존재 여부", example = "false")
            boolean hasPrevious
    ) {
    }
}
