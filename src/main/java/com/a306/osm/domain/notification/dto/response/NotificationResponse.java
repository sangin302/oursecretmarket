package com.a306.osm.domain.notification.dto.response;

import com.a306.osm.global.annotation.ExcludeFromLogging;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

public record NotificationResponse(

        @Schema(description = "알림 ID", example = "1")
        Integer notificationId,

        @Schema(description = "알림 제목", example = "새로운 댓글이 작성되었습니다")
        String title,

        @Schema(description = "알림 타입", example = "COMMENT")
        String type,

        @Schema(description = "읽음 여부", example = "false")
        boolean boolRead,

        @Schema(description = "읽은 일시")
        LocalDateTime readAt,

        @Schema(description = "클릭 시 이동 URL", example = "/products/123")
        String url,

        @Schema(description = "발행자 정보")
        PublisherInfo publisher,

        @Schema(description = "상품 정보")
        ProductInfo product,

        @Schema(description = "생성 일시")
        LocalDateTime createdAt
) {

    public record PublisherInfo(
            @Schema(description = "발행자 ID", example = "1")
            Integer userId,

            @Schema(description = "발행자 닉네임", example = "사용자123")
            String nickname
    ) {
    }

    public record ProductInfo(
            @Schema(description = "상품 ID", example = "1")
            Integer productId,

            @Schema(description = "상품명", example = "아이폰 13")
            String name,

            @ExcludeFromLogging
            @Schema(description = "대표 이미지")
            String thumbnailImage
    ) {
    }
}
