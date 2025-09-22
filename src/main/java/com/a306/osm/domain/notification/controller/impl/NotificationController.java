package com.a306.osm.domain.notification.controller.impl;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.notification.controller.NotificationApi;
import com.a306.osm.domain.notification.dto.request.NotificationListRequest;
import com.a306.osm.domain.notification.dto.response.NotificationListResponse;
import com.a306.osm.domain.notification.dto.response.NotificationMarkReadResponse;
import com.a306.osm.domain.notification.service.NotificationService;
import com.a306.osm.domain.notification.service.SseNotificationService;
import com.a306.osm.global.constants.SuccessCode;
import com.a306.osm.global.dto.response.ApiResponseFactory;
import com.a306.osm.global.dto.response.BaseResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController implements NotificationApi {

    private final NotificationService notificationService;
    private final SseNotificationService sseNotificationService;

    @Override
    @GetMapping
    public ResponseEntity<? extends BaseResponse> getNotifications(
            @Valid final NotificationListRequest request,
            @AuthenticationPrincipal final CustomUserDetails userDetails) {

        NotificationListResponse response = notificationService.getNotifications(
                request, userDetails.getUser());

        return ApiResponseFactory.success(SuccessCode.NOTIFICATION_LIST_SUCCESS, response);
    }

    @Override
    @PutMapping("/{notificationId}/read")
    public ResponseEntity<? extends BaseResponse> markNotificationAsRead(
            @PathVariable final Integer notificationId,
            @AuthenticationPrincipal final CustomUserDetails userDetails) {

        NotificationMarkReadResponse response = notificationService.markNotificationAsRead(
                notificationId, userDetails.getUser());

        return ApiResponseFactory.success(SuccessCode.NOTIFICATION_MARK_READ_SUCCESS, response);
    }

    @Override
    @PutMapping("/read-all")
    public ResponseEntity<? extends BaseResponse> markAllNotificationsAsRead(
            @AuthenticationPrincipal final CustomUserDetails userDetails) {

        int updatedCount = notificationService.markAllNotificationsAsRead(userDetails.getUser());

        return ApiResponseFactory.success(SuccessCode.ALL_NOTIFICATIONS_MARK_READ_SUCCESS,
                Map.of("updatedCount", updatedCount));
    }

    @Override
    @GetMapping("/unread-count")
    public ResponseEntity<? extends BaseResponse> getUnreadNotificationCount(
            @AuthenticationPrincipal final CustomUserDetails userDetails) {

        int unreadCount = notificationService.getUnreadNotificationCount(userDetails.getUser());

        return ApiResponseFactory.success(SuccessCode.UNREAD_NOTIFICATION_COUNT_SUCCESS,
                Map.of("unreadCount", unreadCount));
    }

    @Override
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @CrossOrigin(
            origins = {
                    "https://fintech-osm.store",
                    "https://api.fintech-osm.store",
                    "http://localhost:3000",
                    "http://127.0.0.1:3000",
                    "http://localhost:5173",
                    "http://127.0.0.1:5173"
            },
            allowCredentials = "true",
            exposedHeaders = {"Content-Type", "Cache-Control", "Connection"}
    )
    public SseEmitter connectNotificationStream(
            @AuthenticationPrincipal final CustomUserDetails userDetails) {

        return sseNotificationService.createConnection(userDetails.getUser());
    }
}
