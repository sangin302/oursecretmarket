package com.a306.osm.domain.notification.validator;

import com.a306.osm.domain.notification.dto.request.NotificationListRequest;
import com.a306.osm.domain.notification.entity.Notification;
import com.a306.osm.domain.notification.entity.NotificationType;
import com.a306.osm.domain.notification.helper.NotificationTestDataProvider;
import com.a306.osm.domain.notification.repository.NotificationRepository;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.global.exception.BusinessException;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationValidatorTest {

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private NotificationValidator notificationValidator;

    private User testUser;
    private User otherUser;
    private Notification testNotification;

    @BeforeEach
    void setUp() {
        testUser = NotificationTestDataProvider.createTestUser(1, "testuser");
        otherUser = NotificationTestDataProvider.createTestUser(2, "otheruser");

        testNotification = Notification.createSystemNotification(
                "테스트 알림", testUser, "/test");
    }

    @ParameterizedTest
    @MethodSource("com.a306.osm.domain.notification.helper.NotificationTestDataProvider#유효하지_않은_페이지네이션_파라미터")
    void 알림_목록_요청_유효성_검증_실패_시_예외_발생(int page, int size, String expectedErrorCode) {
        // Given
        NotificationListRequest request = new NotificationListRequest(page, size, false);

        // When & Then
        assertThatThrownBy(() -> notificationValidator.validateNotificationListRequest(request, testUser))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode.code")
                .isEqualTo(expectedErrorCode);
    }

    @ParameterizedTest
    @MethodSource("com.a306.osm.domain.notification.helper.NotificationTestDataProvider#유효한_페이지네이션_파라미터")
    void 알림_목록_요청_유효성_검증_성공(int page, int size) {
        // Given
        NotificationListRequest request = new NotificationListRequest(page, size, false);

        // When & Then
        assertThatCode(() -> notificationValidator.validateNotificationListRequest(request, testUser))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest
    @MethodSource("com.a306.osm.domain.notification.helper.NotificationTestDataProvider#유효하지_않은_알림_생성_요청")
    void 알림_생성_요청_유효성_검증_실패_시_예외_발생(String title, User publisher, User subscriber,
                                               NotificationType type, String url, String expectedErrorCode) {
        // When & Then
        assertThatThrownBy(() -> notificationValidator.validateNotificationCreation(
                title, publisher, subscriber, type, url))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode.code")
                .isEqualTo(expectedErrorCode);
    }

    @ParameterizedTest
    @MethodSource("com.a306.osm.domain.notification.helper.NotificationTestDataProvider#유효한_알림_생성_요청")
    void 알림_생성_요청_유효성_검증_성공(String title, User publisher, User subscriber,
                                   NotificationType type, String url) {
        // When & Then
        assertThatCode(() -> notificationValidator.validateNotificationCreation(
                title, publisher, subscriber, type, url))
                .doesNotThrowAnyException();
    }

    @Test
    void 존재하지_않는_알림_조회_시_예외_발생() {
        // Given
        Integer nonExistentId = 999;

        // When & Then
        assertThatThrownBy(() -> notificationValidator.validateNotificationExists(nonExistentId))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode.code")
                .isEqualTo("NOTIFICATION_NOT_FOUND");
    }

    @Test
    void 존재하는_알림_조회_성공() {
        // Given
        Integer existingId = 1;
        when(notificationRepository.findById(existingId))
                .thenReturn(Optional.of(testNotification));

        // When
        Notification result = notificationValidator.validateNotificationExists(existingId);

        // Then
        assertThat(result).isEqualTo(testNotification);
    }

    @Test
    void 알림_소유자가_아닌_경우_권한_없음_예외_발생() {
        // When & Then
        assertThatThrownBy(() -> notificationValidator.validateNotificationOwnership(testNotification, otherUser))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode.code")
                .isEqualTo("FORBIDDEN");
    }

    @Test
    void 알림_소유자인_경우_권한_검증_성공() {
        // When & Then
        assertThatCode(() -> notificationValidator.validateNotificationOwnership(testNotification, testUser))
                .doesNotThrowAnyException();
    }

    @Test
    void 이미_읽은_알림_읽음_처리_시_예외_발생() {
        // Given
        testNotification.markAsRead();

        // When & Then
        assertThatThrownBy(() -> notificationValidator.validateMarkAsReadable(testNotification))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode.code")
                .isEqualTo("NOTIFICATION_ALREADY_READ");
    }

    @Test
    void 읽지_않은_알림_읽음_처리_검증_성공() {
        // When & Then
        assertThatCode(() -> notificationValidator.validateMarkAsReadable(testNotification))
                .doesNotThrowAnyException();
    }

    @Test
    void 동일한_사용자에게_알림_생성_시_예외_발생() {
        // When & Then
        assertThatThrownBy(() -> notificationValidator.validateNotificationCreation(
                "테스트 알림", testUser, testUser, NotificationType.COMMENT, null))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode.code")
                .isEqualTo("NOTIFICATION_SELF_NOT_ALLOWED");
    }

    @Test
    void null_사용자로_알림_목록_요청_시_예외_발생() {
        // Given
        NotificationListRequest request = new NotificationListRequest(1, 10, false);

        // When & Then
        assertThatThrownBy(() -> notificationValidator.validateNotificationListRequest(request, null))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void null_요청으로_알림_목록_요청_시_예외_발생() {
        // When & Then
        assertThatThrownBy(() -> notificationValidator.validateNotificationListRequest(null, testUser))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void 너무_긴_URL_검증_실패() {
        // Given
        String longUrl = "A".repeat(256);

        // When & Then
        assertThatThrownBy(() -> notificationValidator.validateNotificationCreation(
                "시스템 알림", testUser, otherUser, NotificationType.SYSTEM, longUrl))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode.code")
                .isEqualTo("NOTIFICATION_URL_TOO_LONG");
    }

    @Test
    void 유효한_URL_형식_검증_성공() {
        // When & Then
        assertThatCode(() -> notificationValidator.validateNotificationCreation(
                "시스템 알림", testUser, otherUser, NotificationType.SYSTEM, "/valid/path"))
                .doesNotThrowAnyException();

        assertThatCode(() -> notificationValidator.validateNotificationCreation(
                "시스템 알림", testUser, otherUser, NotificationType.SYSTEM, "https://example.com/path"))
                .doesNotThrowAnyException();
    }

    @Test
    void 빈_문자열_제목_검증_실패() {
        // When & Then
        assertThatThrownBy(() -> notificationValidator.validateNotificationCreation(
                "", testUser, otherUser, NotificationType.COMMENT, null))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode.code")
                .isEqualTo("NOTIFICATION_TITLE_REQUIRED");
    }

    @Test
    void 공백만_포함된_제목_검증_실패() {
        // When & Then
        assertThatThrownBy(() -> notificationValidator.validateNotificationCreation(
                "   ", testUser, otherUser, NotificationType.COMMENT, null))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode.code")
                .isEqualTo("NOTIFICATION_TITLE_REQUIRED");
    }

    @Test
    void 너무_긴_제목_검증_실패() {
        // Given
        String longTitle = "A".repeat(256);

        // When & Then
        assertThatThrownBy(() -> notificationValidator.validateNotificationCreation(
                longTitle, testUser, otherUser, NotificationType.COMMENT, null))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode.code")
                .isEqualTo("NOTIFICATION_TITLE_TOO_LONG");
    }

    @Test
    void 최대_길이_제목_검증_성공() {
        // Given
        String maxLengthTitle = "A".repeat(50);

        // When & Then
        assertThatCode(() -> notificationValidator.validateNotificationCreation(
                maxLengthTitle, testUser, otherUser, NotificationType.COMMENT, null))
                .doesNotThrowAnyException();
    }
}
