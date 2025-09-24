package com.a306.osm.domain.product.dto.response;

import com.a306.osm.global.annotation.ExcludeFromLogging;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record ProductListResponse(

        @Schema(description = "상품 목록")
        List<ProductSummary> products,

        @Schema(description = "페이지네이션 정보")
        PaginationInfo pagination
) {

    public record ProductSummary(
            @Schema(description = "상품 ID", example = "1")
            Integer productId,

            @Schema(description = "유저 ID", example = "1")
            Integer userId,

            @Schema(description = "상품명", example = "아이폰 13")
            String name,

            @ExcludeFromLogging
            @Schema(description = "대표 이미지 URL", example = "https://cdn.example.com/products/image1.jpg")
            String thumbnailImage,

            @Schema(description = "상품 타입", example = "ITEM")
            String type,

            @Schema(description = "상품 카테고리", example = "OTHERS")
            String category,

            @Schema(description = "상품 가격", example = "50000")
            int price,

            @Schema(description = "판매 상태", example = "false")
            boolean boolSold,

            @Schema(description = "광고 티어 ID", example = "1")
            Integer adTierId,

            @Schema(description = "마니또 시작일", example = "2025-09-25")
            LocalDate fromDate,

            @Schema(description = "마니또 종료일", example = "2025-10-01")
            LocalDate toDate,

            @Schema(description = "등록 일시", example = "2025-01-01T00:00:00Z")
            LocalDateTime createdAt
    ) {
    }

    public record PaginationInfo(
            @Schema(description = "현재 페이지", example = "1")
            int currentPage,

            @Schema(description = "페이지당 항목 수", example = "20")
            int pageSize,

            @Schema(description = "전체 항목 수", example = "150")
            long totalElements,

            @Schema(description = "전체 페이지 수", example = "8")
            int totalPages,

            @Schema(description = "다음 페이지 존재 여부", example = "true")
            boolean hasNext,

            @Schema(description = "이전 페이지 존재 여부", example = "false")
            boolean hasPrevious
    ) {
    }
}
