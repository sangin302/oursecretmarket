package com.a306.osm.domain.notification.controller;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.notification.dto.request.NotificationListRequest;
import com.a306.osm.domain.notification.dto.response.NotificationListResponse;
import com.a306.osm.domain.notification.dto.response.NotificationMarkReadResponse;
import com.a306.osm.global.config.swagger.annotation.ApiInternalServerError;
import com.a306.osm.global.config.swagger.annotation.ApiUnauthorizedError;
import com.a306.osm.global.dto.response.BaseResponse;
import com.a306.osm.global.dto.response.ErrorResponse;
import com.a306.osm.global.dto.response.SuccessResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@ApiUnauthorizedError
@ApiInternalServerError
@Tag(name = "Notification API", description = "알림 관련 API")
public interface NotificationApi {

    @Operation(
            summary = "알림 목록 조회",
            description = "사용자의 알림 목록을 페이지 단위로 조회합니다.",
            security = @SecurityRequirement(name = "BearerAuthentication"),
            responses = {
                    @ApiResponse(responseCode = "200", description = "알림 목록 조회 성공",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = NotificationListResponse.class),
                                    examples = @ExampleObject(name = "NotificationListSuccess",
                                            summary = "알림 목록 조회 성공 예시", value = """
                                            {
                                              "code": "NOTIFICATION_LIST_SUCCESS",
                                              "message": "알림 목록을 성공적으로 조회했습니다.",
                                              "status": 200,
                                              "data": {
                                                "notifications": [
                                                  {
                                                    "notificationId": 1,
                                                    "title": "새로운 댓글이 달렸습니다",
                                                    "type": "COMMENT",
                                                    "boolRead": false,
                                                    "url": "/products/123",
                                                    "publisher": {
                                                      "userId": 101,
                                                      "nickname": "사용자123"
                                                    },
                                                    "product": {
                                                      "productId": 123,
                                                      "name": "MacBook Pro M3",
                                                      "thumbnailImage": "https://cdn.example.com/product1.jpg"
                                                    },
                                                    "createdAt": "2025-01-01T10:00:00Z",
                                                    "readAt": null
                                                  }
                                                ],
                                                "pagination": {
                                                  "currentPage": 1,
                                                  "pageSize": 20,
                                                  "currentSize": 1,
                                                  "totalElements": 25,
                                                  "totalPages": 2,
                                                  "hasNext": true,
                                                  "hasPrevious": false
                                                },
                                                "unreadCount": 3
                                              },
                                              "timestamp": "2025-01-01T15:00:00Z"
                                            }
                                            """))),
                    @ApiResponse(responseCode = "400", description = "잘못된 요청 파라미터",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = ErrorResponse.class),
                                    examples = @ExampleObject(name = "NotificationListValidationFail",
                                            summary = "알림 목록 조회 유효성 검증 실패 예시", value = """
                                            {
                                              "code": "VALIDATION_FAILED",
                                              "message": "입력값이 유효하지 않습니다.",
                                              "status": 400,
                                              "timestamp": "2025-01-01T00:00:00Z"
                                            }
                                            """)))
            }
    )
    ResponseEntity<? extends BaseResponse> getNotifications(
            @Parameter(description = "알림 목록 조회 요청 정보")
            @Valid NotificationListRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    );

    @Operation(
            summary = "알림 읽음 처리",
            description = "특정 알림을 읽음 상태로 변경합니다.",
            security = @SecurityRequirement(name = "BearerAuthentication"),
            responses = {
                    @ApiResponse(responseCode = "200", description = "알림 읽음 처리 성공",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = NotificationMarkReadResponse.class),
                                    examples = @ExampleObject(name = "NotificationMarkReadSuccess",
                                            summary = "알림 읽음 처리 성공 예시", value = """
                                            {
                                              "code": "NOTIFICATION_MARK_READ_SUCCESS",
                                              "message": "알림이 성공적으로 읽음 처리되었습니다.",
                                              "status": 200,
                                              "data": {
                                                "notificationId": 1,
                                                "success": true,
                                                "readAt": "2025-01-01T15:30:00Z"
                                              },
                                              "timestamp": "2025-01-01T15:30:00Z"
                                            }
                                            """))),
                    @ApiResponse(responseCode = "403", description = "권한 없음 (알림 소유자가 아님)",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = ErrorResponse.class),
                                    examples = @ExampleObject(name = "NotificationAccessDenied",
                                            summary = "알림 접근 권한 없음 예시", value = """
                                            {
                                              "code": "FORBIDDEN",
                                              "message": "접근 권한이 없습니다.",
                                              "status": 403,
                                              "timestamp": "2025-01-01T00:00:00Z"
                                            }
                                            """))),
                    @ApiResponse(responseCode = "404", description = "알림을 찾을 수 없음",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = ErrorResponse.class),
                                    examples = @ExampleObject(name = "NotificationNotFound",
                                            summary = "알림을 찾을 수 없음 예시", value = """
                                            {
                                              "code": "NOTIFICATION_NOT_FOUND",
                                              "message": "알림을 찾을 수 없습니다.",
                                              "status": 404,
                                              "timestamp": "2025-01-01T00:00:00Z"
                                            }
                                            """)))
            }
    )
    ResponseEntity<? extends BaseResponse> markNotificationAsRead(
            @Parameter(description = "알림 ID", example = "1")
            @PathVariable Integer notificationId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    );

    @Operation(
            summary = "모든 알림 읽음 처리",
            description = "사용자의 모든 읽지 않은 알림을 읽음 상태로 변경합니다.",
            security = @SecurityRequirement(name = "BearerAuthentication"),
            responses = {
                    @ApiResponse(responseCode = "200", description = "모든 알림 읽음 처리 성공",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = SuccessResponse.class),
                                    examples = @ExampleObject(name = "AllNotificationsMarkReadSuccess",
                                            summary = "모든 알림 읽음 처리 성공 예시", value = """
                                            {
                                              "code": "ALL_NOTIFICATIONS_MARK_READ_SUCCESS",
                                              "message": "모든 알림이 성공적으로 읽음 처리되었습니다.",
                                              "status": 200,
                                              "data": {
                                                "updatedCount": 5
                                              },
                                              "timestamp": "2025-01-01T15:30:00Z"
                                            }
                                            """)))
            }
    )
    ResponseEntity<? extends BaseResponse> markAllNotificationsAsRead(
            @AuthenticationPrincipal CustomUserDetails userDetails
    );

    @Operation(
            summary = "읽지 않은 알림 개수 조회",
            description = "사용자의 읽지 않은 알림 개수를 조회합니다.",
            security = @SecurityRequirement(name = "BearerAuthentication"),
            responses = {
                    @ApiResponse(responseCode = "200", description = "읽지 않은 알림 개수 조회 성공",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = SuccessResponse.class),
                                    examples = @ExampleObject(name = "UnreadCountSuccess",
                                            summary = "읽지 않은 알림 개수 조회 성공 예시", value = """
                                            {
                                              "code": "UNREAD_NOTIFICATION_COUNT_SUCCESS",
                                              "message": "읽지 않은 알림 개수를 성공적으로 조회했습니다.",
                                              "status": 200,
                                              "data": {
                                                "unreadCount": 3
                                              },
                                              "timestamp": "2025-01-01T15:30:00Z"
                                            }
                                            """)))
            }
    )
    ResponseEntity<? extends BaseResponse> getUnreadNotificationCount(
            @AuthenticationPrincipal CustomUserDetails userDetails
    );

    @Operation(
            summary = "SSE 알림 스트림 연결",
            description = "실시간 알림을 받기 위한 Server-Sent Events 연결을 생성합니다.",
            security = @SecurityRequirement(name = "BearerAuthentication"),
            responses = {
                    @ApiResponse(responseCode = "200", description = "SSE 연결 성공",
                            content = @Content(mediaType = "text/event-stream",
                                    examples = @ExampleObject(name = "SseConnectionSuccess",
                                            summary = "SSE 연결 성공 예시", value = """
                                            event: connect
                                            data: Connected to notification stream
                                            
                                            event: notification
                                            data: {"notificationId": 1, "title": "새로운 댓글이 달렸습니다", "type": "COMMENT"}
                                            
                                            event: system
                                            data: {"title": "시스템 점검 안내", "message": "오늘 밤 12시부터 시스템 점검이 진행됩니다."}
                                            """))),
                    @ApiResponse(responseCode = "401", description = "인증되지 않은 사용자",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = ErrorResponse.class)))
            }
    )
    SseEmitter connectNotificationStream(
            @AuthenticationPrincipal CustomUserDetails userDetails
    );
}
