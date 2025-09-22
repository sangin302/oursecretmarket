package com.a306.osm.domain.notification.dto.response;

import com.a306.osm.domain.notification.entity.Notification;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

public record SseNotificationResponse(

        @Schema(description = "이벤트 ID", example = "notification_123")
        String eventId,

        @Schema(description = "이벤트 타입", example = "notification")
        String eventType,

        @Schema(description = "알림 데이터")
        NotificationData data,

        @Schema(description = "타임스탬프")
        LocalDateTime timestamp
) {

    public record NotificationData(
            @Schema(description = "알림 ID", example = "1")
            Integer notificationId,

            @Schema(description = "알림 제목", example = "새로운 댓글")
            String title,

            @Schema(description = "알림 타입", example = "COMMENT")
            String type,

            @Schema(description = "URL", example = "/products/123")
            String url,

            @Schema(description = "발행자 닉네임", example = "사용자123")
            String publisherNickname
    ) {
    }

    public static SseNotificationResponse from(final Notification notification) {
        return new SseNotificationResponse(
                "notification_" + notification.getId(),
                "notification",
                new NotificationData(
                        notification.getId(),
                        notification.getTitle(),
                        notification.getType().name(),
                        notification.getUrl(),
                        notification.getPublisher().getNickname()
                ),
                LocalDateTime.now()
        );
    }
}
