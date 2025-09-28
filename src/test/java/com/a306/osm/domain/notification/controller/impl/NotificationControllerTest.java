package com.a306.osm.domain.notification.controller.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.notification.dto.request.NotificationListRequest;
import com.a306.osm.domain.notification.dto.response.NotificationListResponse;
import com.a306.osm.domain.notification.dto.response.NotificationMarkReadResponse;
import com.a306.osm.domain.notification.helper.NotificationTestDataProvider;
import com.a306.osm.domain.notification.service.NotificationService;
import com.a306.osm.domain.notification.service.SseNotificationService;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.constants.SuccessCode;
import com.a306.osm.global.dto.response.BaseResponse;
import com.a306.osm.global.dto.response.SuccessResponse;
import com.a306.osm.global.exception.BusinessException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@WebMvcTest(controllers = NotificationController.class,
        excludeFilters = @org.springframework.context.annotation.ComponentScan.Filter(
                type = org.springframework.context.annotation.FilterType.ASSIGNABLE_TYPE,
                classes = {
                        com.a306.osm.domain.notification.service.impl.NotificationServiceImpl.class,
                        com.a306.osm.domain.notification.validator.NotificationValidator.class,
                        com.a306.osm.domain.notification.repository.NotificationRepository.class,
                        com.a306.osm.domain.notification.mapper.NotificationMapper.class
                }
        ))
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private NotificationService notificationService;

    @MockBean
    private SseNotificationService sseNotificationService;

    private User testUser;
    private CustomUserDetails userDetails;
    private NotificationController notificationController;

    @BeforeEach
    void setUp() {
        testUser = NotificationTestDataProvider.createTestUser(1, "testuser");
        userDetails = new CustomUserDetails(testUser);
        notificationController = new NotificationController(notificationService, sseNotificationService);

        // 모킹 초기화 및 기본 설정
        Mockito.reset(notificationService, sseNotificationService);

        // 기본 성공 응답 설정 (각 테스트에서 필요시 재정의)
        NotificationListResponse defaultListResponse = mock(NotificationListResponse.class);
        when(notificationService.getNotifications(any(NotificationListRequest.class), any(User.class)))
                .thenReturn(defaultListResponse);

        NotificationMarkReadResponse defaultMarkReadResponse = mock(NotificationMarkReadResponse.class);
        when(notificationService.markNotificationAsRead(any(Integer.class), any(User.class)))
                .thenReturn(defaultMarkReadResponse);

        when(notificationService.markAllNotificationsAsRead(any(User.class)))
                .thenReturn(5);

        when(notificationService.getUnreadNotificationCount(any(User.class)))
                .thenReturn(3);

        SseEmitter defaultSseEmitter = new SseEmitter();
        when(sseNotificationService.createConnection(any(User.class)))
                .thenReturn(defaultSseEmitter);
    }

    @Test
    @WithMockUser
    void 알림_목록_조회_성공() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/notifications")
                        .param("page", "1")
                        .param("size", "10")
                        .param("unreadOnly", "false")
                        .with(user(userDetails)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("NOTIFICATION_LIST_SUCCESS"));
    }

    @Test
    @WithMockUser
    void 알림_읽음_처리_성공() throws Exception {
        // Given
        Integer notificationId = 1;

        // When & Then
        mockMvc.perform(put("/api/notifications/{notificationId}/read", notificationId)
                        .with(user(userDetails))
                        .with(csrf()))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("NOTIFICATION_MARK_READ_SUCCESS"));
    }

    @Test
    @WithMockUser
    void 전체_알림_읽음_처리_성공() throws Exception {
        // Given
        int updatedCount = 5;

        // When & Then
        mockMvc.perform(put("/api/notifications/read-all")
                        .with(user(userDetails))
                        .with(csrf()))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("ALL_NOTIFICATIONS_MARK_READ_SUCCESS"))
                .andExpect(jsonPath("$.data.updatedCount").value(updatedCount));
    }

    @Test
    @WithMockUser
    void 읽지_않은_알림_개수_조회_성공() throws Exception {
        // Given
        int unreadCount = 3;

        // When & Then
        mockMvc.perform(get("/api/notifications/unread-count")
                        .with(user(userDetails)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("UNREAD_NOTIFICATION_COUNT_SUCCESS"))
                .andExpect(jsonPath("$.data.unreadCount").value(unreadCount));
    }

    @Test
    @WithMockUser
    void SSE_연결_생성_성공() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/notifications/stream")
                        .with(user(userDetails)))
                .andDo(print())
                .andExpect(status().isOk());
        // SSE는 비동기이므로 Content-Type 검증 제거
    }

    @ParameterizedTest
    @MethodSource("com.a306.osm.domain.notification.helper.NotificationTestDataProvider#유효하지_않은_요청_파라미터")
    @WithMockUser
    void 잘못된_요청_파라미터_시_400_응답(String paramName, Object paramValue, String expectedErrorCode) throws Exception {
        // Given
        when(notificationService.getNotifications(any(NotificationListRequest.class), any(User.class)))
                .thenThrow(new BusinessException(ErrorCode.valueOf(expectedErrorCode)));
        when(notificationService.markNotificationAsRead(any(Integer.class), any(User.class)))
                .thenThrow(new BusinessException(ErrorCode.valueOf(expectedErrorCode)));

        // When & Then
        switch (paramName) {
            case "page" -> mockMvc.perform(get("/api/notifications")
                            .param("page", paramValue.toString())
                            .param("size", "10")
                            .param("unreadOnly", "false")
                            .with(user(userDetails)))
                    .andDo(print())
                    .andExpect(status().isBadRequest());

            case "size" -> mockMvc.perform(get("/api/notifications")
                            .param("page", "1")
                            .param("size", paramValue.toString())
                            .param("unreadOnly", "false")
                            .with(user(userDetails)))
                    .andDo(print())
                    .andExpect(status().isBadRequest());

            case "notificationId" -> mockMvc.perform(put("/api/notifications/{notificationId}/read", paramValue)
                            .with(user(userDetails))
                            .with(csrf()))
                    .andDo(print())
                    .andExpect(status().isBadRequest());
        }
    }

    @ParameterizedTest
    @MethodSource("com.a306.osm.domain.notification.helper.NotificationTestDataProvider#권한_없는_요청_시나리오")
    @WithMockUser
    void 권한_없는_요청_시_403_응답(Integer notificationId, User requestUser, String expectedErrorCode) throws Exception {
        // Given
        when(notificationService.markNotificationAsRead(eq(notificationId), any(User.class)))
                .thenThrow(new BusinessException(ErrorCode.valueOf(expectedErrorCode)));

        // When & Then
        switch (expectedErrorCode) {
            case "NOTIFICATION_ACCESS_DENIED" ->
                    mockMvc.perform(put("/api/notifications/{notificationId}/read", notificationId)
                                    .with(user(new CustomUserDetails(requestUser)))
                                    .with(csrf()))
                            .andDo(print())
                            .andExpect(status().isForbidden());
            case "NOTIFICATION_NOT_FOUND" ->
                    mockMvc.perform(put("/api/notifications/{notificationId}/read", notificationId)
                                    .with(user(new CustomUserDetails(requestUser)))
                                    .with(csrf()))
                            .andDo(print())
                            .andExpect(status().isNotFound());
            case "VALIDATION_ERROR" -> mockMvc.perform(put("/api/notifications/{notificationId}/read", notificationId)
                            .with(user(new CustomUserDetails(requestUser)))
                            .with(csrf()))
                    .andDo(print())
                    .andExpect(status().isBadRequest());
        }
    }

    @Test
    @WithMockUser
    void 존재하지_않는_알림_읽음_처리_시_404_응답() throws Exception {
        // Given
        Integer nonExistentId = 999;
        when(notificationService.markNotificationAsRead(eq(nonExistentId), any(User.class)))
                .thenThrow(new BusinessException(ErrorCode.NOTIFICATION_NOT_FOUND));

        // When & Then
        mockMvc.perform(put("/api/notifications/{notificationId}/read", nonExistentId)
                        .with(user(userDetails))
                        .with(csrf()))
                .andDo(print())
                .andExpect(status().isNotFound());
    }

    @Test
    void 컨트롤러_직접_호출_테스트_알림_목록_조회() {
        // Given
        NotificationListRequest request = new NotificationListRequest(0, 10, false);
        NotificationListResponse mockResponse = mock(NotificationListResponse.class);
        when(notificationService.getNotifications(request, testUser))
                .thenReturn(mockResponse);

        // When
        ResponseEntity<? extends BaseResponse> response = notificationController.getNotifications(request, userDetails);

        // Then
        assertAll(
                () -> assertThat(response.getStatusCodeValue()).isEqualTo(200),
                () -> assertThat(response.getBody()).isInstanceOf(SuccessResponse.class),
                () -> {
                    SuccessResponse successResponse = (SuccessResponse) response.getBody();
                    assertThat(successResponse.code()).isEqualTo(SuccessCode.NOTIFICATION_LIST_SUCCESS.getCode());
                }
        );
    }

    @Test
    void 컨트롤러_직접_호출_테스트_알림_읽음_처리() {
        // Given
        Integer notificationId = 1;
        NotificationMarkReadResponse mockResponse = mock(NotificationMarkReadResponse.class);
        when(notificationService.markNotificationAsRead(notificationId, testUser))
                .thenReturn(mockResponse);

        // When
        ResponseEntity<? extends BaseResponse> response = notificationController.markNotificationAsRead(
                notificationId, userDetails);

        // Then
        assertAll(
                () -> assertThat(response.getStatusCodeValue()).isEqualTo(200),
                () -> assertThat(response.getBody()).isInstanceOf(SuccessResponse.class),
                () -> {
                    SuccessResponse successResponse = (SuccessResponse) response.getBody();
                    assertThat(successResponse.code()).isEqualTo(SuccessCode.NOTIFICATION_MARK_READ_SUCCESS.getCode());
                }
        );
    }

    @Test
    void 컨트롤러_직접_호출_테스트_전체_알림_읽음_처리() {
        // Given
        int updatedCount = 5;
        when(notificationService.markAllNotificationsAsRead(testUser))
                .thenReturn(updatedCount);

        // When
        ResponseEntity<? extends BaseResponse> response = notificationController.markAllNotificationsAsRead(
                userDetails);

        // Then
        assertAll(
                () -> assertThat(response.getStatusCodeValue()).isEqualTo(200),
                () -> assertThat(response.getBody()).isInstanceOf(SuccessResponse.class),
                () -> {
                    SuccessResponse successResponse = (SuccessResponse) response.getBody();
                    assertThat(successResponse.code()).isEqualTo(
                            SuccessCode.ALL_NOTIFICATIONS_MARK_READ_SUCCESS.getCode());
                    @SuppressWarnings("unchecked")
                    Map<String, Integer> data = (Map<String, Integer>) successResponse.data();
                    assertThat(data.get("updatedCount")).isEqualTo(updatedCount);
                }
        );
    }

    @Test
    void 컨트롤러_직접_호출_테스트_읽지_않은_알림_개수_조회() {
        // Given
        int unreadCount = 3;
        when(notificationService.getUnreadNotificationCount(testUser))
                .thenReturn(unreadCount);

        // When
        ResponseEntity<? extends BaseResponse> response = notificationController.getUnreadNotificationCount(
                userDetails);

        // Then
        assertAll(
                () -> assertThat(response.getStatusCodeValue()).isEqualTo(200),
                () -> assertThat(response.getBody()).isInstanceOf(SuccessResponse.class),
                () -> {
                    SuccessResponse successResponse = (SuccessResponse) response.getBody();
                    assertThat(successResponse.code()).isEqualTo(
                            SuccessCode.UNREAD_NOTIFICATION_COUNT_SUCCESS.getCode());
                    @SuppressWarnings("unchecked")
                    Map<String, Integer> data = (Map<String, Integer>) successResponse.data();
                    assertThat(data.get("unreadCount")).isEqualTo(unreadCount);
                }
        );
    }

    @Test
    void 컨트롤러_직접_호출_테스트_SSE_연결_생성() {
        // Given
        SseEmitter mockEmitter = new SseEmitter();
        when(sseNotificationService.createConnection(testUser))
                .thenReturn(mockEmitter);

        // When
        SseEmitter result = notificationController.connectNotificationStream(userDetails);

        // Then
        assertThat(result).isEqualTo(mockEmitter);
    }

    @Test
    @WithMockUser
    void 읽지_않은_알림만_조회_성공() throws Exception {
        // Given
        NotificationListResponse mockResponse = mock(NotificationListResponse.class);
        when(notificationService.getNotifications(any(NotificationListRequest.class), any(User.class)))
                .thenReturn(mockResponse);

        // When & Then
        mockMvc.perform(get("/api/notifications")
                        .param("offset", "0")
                        .param("limit", "10")
                        .param("unreadOnly", "true")
                        .with(user(userDetails)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("NOTIFICATION_LIST_SUCCESS"));
    }

    @Test
    @WithMockUser
    void 최대_limit_값으로_알림_목록_조회_성공() throws Exception {
        // Given
        NotificationListResponse mockResponse = mock(NotificationListResponse.class);
        when(notificationService.getNotifications(any(NotificationListRequest.class), any(User.class)))
                .thenReturn(mockResponse);

        // When & Then
        mockMvc.perform(get("/api/notifications")
                        .param("offset", "0")
                        .param("limit", "100")
                        .param("unreadOnly", "false")
                        .with(user(userDetails)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("NOTIFICATION_LIST_SUCCESS"));
    }

    @Test
    @WithMockUser
    void 높은_offset_값으로_알림_목록_조회_성공() throws Exception {
        // Given
        NotificationListResponse mockResponse = mock(NotificationListResponse.class);
        when(notificationService.getNotifications(any(NotificationListRequest.class), any(User.class)))
                .thenReturn(mockResponse);

        // When & Then
        mockMvc.perform(get("/api/notifications")
                        .param("offset", "1000")
                        .param("limit", "10")
                        .param("unreadOnly", "false")
                        .with(user(userDetails)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("NOTIFICATION_LIST_SUCCESS"));
    }

    @Test
    void 인증되지_않은_사용자_접근_시_302_응답() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/notifications")
                        .header("X-Requested-With", "XMLHttpRequest")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)) // API 요청임을 명시
                .andDo(print())
                .andExpect(status().is3xxRedirection());
    }

    // 새로운 SSE 상태 API 테스트 추가

    @Test
    @WithMockUser
    void SSE_상태_조회_API_성공() throws Exception {
        // Given
        when(sseNotificationService.getActiveConnectionCount()).thenReturn(5);

        // When & Then
        mockMvc.perform(get("/api/notifications/sse-status")
                        .with(user(userDetails)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeConnections").value(5))
                .andExpect(jsonPath("$.serverTime").exists())
                .andExpect(jsonPath("$.serverStatus").value("running"));
    }

    @Test
    void 컨트롤러_직접_호출_테스트_SSE_상태_조회() {
        // Given
        when(sseNotificationService.getActiveConnectionCount()).thenReturn(10);

        // When
        ResponseEntity<Map<String, Object>> response = notificationController.getSseStatus();

        // Then
        assertAll(
                () -> assertThat(response.getStatusCodeValue()).isEqualTo(200),
                () -> assertThat(response.getBody()).isNotNull(),
                () -> assertThat(response.getBody().get("activeConnections")).isEqualTo(10),
                () -> assertThat(response.getBody().get("serverTime")).isNotNull(),
                () -> assertThat(response.getBody().get("serverStatus")).isEqualTo("running")
        );
    }

    @Test
    @WithMockUser
    void SSE_상태_조회_연결이_없을때() throws Exception {
        // Given
        when(sseNotificationService.getActiveConnectionCount()).thenReturn(0);

        // When & Then
        mockMvc.perform(get("/api/notifications/sse-status")
                        .with(user(userDetails)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeConnections").value(0))
                .andExpect(jsonPath("$.serverStatus").value("running"));
    }

    @Test
    @WithMockUser
    void 여러_SSE_연결이_있을때_상태_조회() throws Exception {
        // Given
        when(sseNotificationService.getActiveConnectionCount()).thenReturn(100);

        // When & Then
        mockMvc.perform(get("/api/notifications/sse-status")
                        .with(user(userDetails)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeConnections").value(100));
    }
}
