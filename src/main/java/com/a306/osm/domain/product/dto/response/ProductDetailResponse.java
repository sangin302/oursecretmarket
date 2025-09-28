package com.a306.osm.domain.product.dto.response;

import com.a306.osm.global.annotation.ExcludeFromLogging;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record ProductDetailResponse(

        @Schema(description = "상품 ID", example = "1")
        Integer productId,

        @Schema(description = "상품명", example = "아이폰 13")
        String name,

        @Schema(description = "상품 설명", example = "깨끗한 상태의 아이폰입니다")
        String text,

        @ExcludeFromLogging
        @Schema(description = "상품 이미지 URL 배열", example = "[\"https://cdn.example.com/products/image1.jpg\", \"https://cdn.example.com/products/image2.jpg\"]")
        List<String> images,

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

        @Schema(description = "판매자 정보")
        SellerInfo seller,

        @Schema(description = "등록 일시", example = "2025-01-01T00:00:00Z")
        LocalDateTime createdAt,

        @Schema(description = "수정 일시", example = "2025-01-01T00:00:00Z")
        LocalDateTime updatedAt
) {

    public record SellerInfo(
            @Schema(description = "판매자 ID", example = "1")
            Integer userId,

            @Schema(description = "판매자 닉네임", example = "판매자123")
            String nickname,

            @Schema(description = "판매자 학년", example = "3")
            int grade,

            @Schema(description = "판매자 반", example = "1반")
            String className,

            @Schema(description = "판매자 프로필 이미지", example = "https://cdn.example.com/profiles/profile1.jpg")
            String profileImage
    ) {
    }
}
