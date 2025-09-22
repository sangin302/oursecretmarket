package com.a306.osm.domain.notification.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public record NotificationListResponse(

        @Schema(description = "알림 목록")
        List<NotificationResponse> notifications,

        @Schema(description = "페이지네이션 정보")
        PaginationInfo pagination,

        @Schema(description = "읽지 않은 알림 개수", example = "5")
        int unreadCount
) {

    public record PaginationInfo(
            @Schema(description = "현재 페이지 번호", example = "1")
            int currentPage,

            @Schema(description = "페이지 크기", example = "20")
            int pageSize,

            @Schema(description = "조회된 알림 수", example = "20")
            int currentSize,

            @Schema(description = "전체 알림 수", example = "150")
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
