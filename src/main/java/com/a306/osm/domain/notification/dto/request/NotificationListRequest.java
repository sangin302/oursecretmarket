package com.a306.osm.domain.notification.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.Objects;

public record NotificationListRequest(

        @Min(value = 1, message = "PAGE_TOO_SMALL")
        @Schema(description = "페이지 번호 (1부터 시작)", example = "1", defaultValue = "1")
        Integer page,

        @Min(value = 1, message = "SIZE_TOO_SMALL")
        @Max(value = 100, message = "SIZE_TOO_LARGE")
        @Schema(description = "페이지당 알림 수 (1-100)", example = "20", defaultValue = "20")
        Integer size,

        @Schema(description = "읽지 않은 알림만 조회", example = "false")
        Boolean unreadOnly
) {
    public NotificationListRequest {
        if (Objects.isNull(page)) {
            page = 1;
        }
        if (Objects.isNull(size)) {
            size = 20;
        }
        if (Objects.isNull(unreadOnly)) {
            unreadOnly = false;
        }
    }

    public int getOffset() {
        return (page - 1) * size;
    }

    public int getLimit() {
        return size;
    }
}
