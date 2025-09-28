package com.a306.osm.domain.product.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record SimilarProductsResponse(
        @Schema(description = "기준 상품 정보")
        BaseProductInfo baseProduct,

        @Schema(description = "유사 상품 목록")
        List<SimilarProductInfo> similarProducts,

        @Schema(description = "총 유사 상품 개수", example = "2")
        int totalCount,

        @Schema(description = "검색 조건")
        SearchCriteria searchCriteria
) {

    public record BaseProductInfo(
            @Schema(description = "상품 ID", example = "123")
            Integer id,

            @Schema(description = "상품명", example = "아이폰 15 프로")
            String name,

            @Schema(description = "카테고리", example = "기타")
            String category,

            @Schema(description = "타입", example = "아이템")
            String type
    ) {
    }

    public record SimilarProductInfo(
            @Schema(description = "상품 ID", example = "124")
            Integer id,

            @Schema(description = "상품명", example = "아이폰 15")
            String name,

            @Schema(description = "가격", example = "950000")
            int price,

            @Schema(description = "카테고리", example = "기타")
            String category,

            @Schema(description = "타입", example = "아이템")
            String type,

            @Schema(description = "대표 이미지", example = "https://cdn.example.com/products/iphone15.jpg")
            String imageUrl,

            @Schema(description = "판매자 정보")
            SellerInfo seller,

            @Schema(description = "유사도 점수", example = "0.95")
            double similarityScore,

            @Schema(description = "마니또 시작일", example = "2025-09-25")
            LocalDate fromDate,

            @Schema(description = "마니또 종료일", example = "2025-10-01")
            LocalDate toDate,

            @Schema(description = "등록일시", example = "2025-01-01T00:00:00Z")
            LocalDateTime createdAt
    ) {
    }

    public record SellerInfo(
            @Schema(description = "판매자 ID", example = "2")
            Integer id,

            @Schema(description = "판매자 닉네임", example = "판매자A")
            String nickname,

            @Schema(description = "판매자 학년", example = "3")
            int grade,

            @Schema(description = "판매자 반", example = "1반")
            String className
    ) {
    }

    public record SearchCriteria(
            @Schema(description = "카테고리 매치 여부", example = "true")
            boolean categoryMatch,

            @Schema(description = "타입 매치 여부", example = "true")
            boolean typeMatch,

            @Schema(description = "이름 키워드 목록", example = "[\"아이폰\", \"15\", \"프로\"]")
            List<String> nameKeywords
    ) {
    }
}
