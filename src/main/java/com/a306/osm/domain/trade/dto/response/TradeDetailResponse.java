package com.a306.osm.domain.trade.dto.response;

import com.a306.osm.global.annotation.ExcludeFromLogging;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

public record TradeDetailResponse(
        @Schema(description = "거래 ID", example = "8001")
        Integer id,

        @Schema(description = "거래 가격", example = "15000")
        int price,

        @Schema(description = "거래 타입", example = "ITEM")
        String type,

        @Schema(description = "생성 일시", example = "2025-01-01T10:00:00Z")
        LocalDateTime createdAt,

        @Schema(description = "수정 일시", example = "2025-01-01T10:00:00Z")
        LocalDateTime updatedAt,

        @Schema(description = "사용자 ID", example = "1001")
        int userId,

        @Schema(description = "상품 정보")
        ProductInfo product,

        @Schema(description = "예치금 정보")
        DepositInfo deposit,

        @Schema(description = "거래 참여자 정보")
        ParticipantsInfo participants
) {

    public record ProductInfo(
            @Schema(description = "상품 ID", example = "2001")
            Integer id,

            @Schema(description = "상품명", example = "수학 문제집")
            String name,

            @Schema(description = "상품 설명", example = "고등학교 2학년 수학 문제집입니다.")
            String text,

            @ExcludeFromLogging
            @Schema(description = "상품 이미지 URL 배열", example = "[\"https://cdn.example.com/image1.jpg\"]")
            String[] imageUrl,

            @Schema(description = "상품 카테고리", example = "BOOKS")
            String category,

            @Schema(description = "판매자 ID", example = "1001")
            int sellerId
    ) {
    }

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

    public record ParticipantsInfo(
            @Schema(description = "판매자 정보")
            UserInfo seller,

            @Schema(description = "구매자 정보")
            UserInfo buyer
    ) {

        public record UserInfo(
                @Schema(description = "사용자 ID", example = "1001")
                int id,

                @Schema(description = "닉네임", example = "판매자1")
                String nickname,

                @Schema(description = "학년", example = "2")
                int grade,

                @Schema(description = "반", example = "3반")
                String className
        ) {
        }
    }
}
