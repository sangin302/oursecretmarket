package com.a306.osm.domain.notification.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

public record NotificationMarkReadResponse(

        @Schema(description = "알림 ID", example = "1")
        Integer notificationId,

        @Schema(description = "읽음 처리 성공 여부", example = "true")
        boolean success,

        @Schema(description = "읽은 일시")
        LocalDateTime readAt
) {
}
