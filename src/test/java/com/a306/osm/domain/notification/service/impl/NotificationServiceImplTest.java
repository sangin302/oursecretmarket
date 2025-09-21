package com.a306.osm.domain.notification.service.impl;

import com.a306.osm.domain.notification.dto.request.NotificationListRequest;
import com.a306.osm.domain.notification.dto.response.NotificationListResponse;
import com.a306.osm.domain.notification.dto.response.NotificationMarkReadResponse;
import com.a306.osm.domain.notification.entity.Notification;
import com.a306.osm.domain.notification.entity.NotificationType;
import com.a306.osm.domain.notification.mapper.NotificationMapper;
import com.a306.osm.domain.notification.repository.NotificationRepository;
import com.a306.osm.domain.notification.service.SseNotificationService;
import com.a306.osm.domain.notification.validator.NotificationValidator;
import com.a306.osm.domain.product.entity.AdTier;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.product.entity.ProductCategory;
import com.a306.osm.domain.school.entity.School;
import com.a306.osm.domain.user.entity.Provider;
import com.a306.osm.domain.user.entity.User;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceImplTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private NotificationValidator notificationValidator;

    @Mock
    private NotificationMapper notificationMapper;

    @Mock
    private SseNotificationService sseNotificationService;

    @InjectMocks
    private NotificationServiceImpl notificationService;

    private User testUser;
    private User testPublisher;
    private Product testProduct;
    private School testSchool;
    private Notification testNotification;
    private NotificationListRequest testRequest;

    @BeforeEach
    void setUp() {
        testSchool = School.builder()
                .name("테스트 대학교")
                .address("서울시 강남구")
                .boolMiddle(false)
                .build();

        testUser = User.builder()
                .email("test@example.com")
                .nickname("테스트유저")
                .name("김테스트")
                .school(testSchool)
                .provider(Provider.LOCAL)
                .build();

        testPublisher = User.builder()
                .email("publisher@example.com")
                .nickname("발행자")
                .name("김발행")
                .school(testSchool)
                .provider(Provider.LOCAL)
                .build();

        testProduct = Product.builder()
                .name("테스트 상품")
                .text("테스트 상품 설명")
                .price(10000)
                .user(testPublisher)
                .category(ProductCategory.BOOKS)
                .adTierId(1)
                .build();

        testNotification = Notification.createCommentNotification(
                "새로운 댓글이 달렸습니다",
                testPublisher,
                testUser,
                testProduct
        );

        testRequest = new NotificationListRequest(1, 10, false);
    }

    @Test
    void 알림_목록_조회_성공() {
        // Given
        List<Notification> notifications = Arrays.asList(testNotification);
        NotificationListResponse expectedResponse = mock(NotificationListResponse.class);

        when(notificationRepository.findBySubscriberIdWithPaging(
                eq(testUser.getId()), eq(false), eq(0), eq(10)))
                .thenReturn(notifications);
        when(notificationRepository.countBySubscriberIdAndReadStatus(
                eq(testUser.getId()), eq(false)))
                .thenReturn(1L);
        when(notificationRepository.countBySubscriber_IdAndBoolReadFalse(testUser.getId()))
                .thenReturn(1L);
        when(notificationMapper.toNotificationListResponse(
                eq(notifications), eq(1), eq(10), eq(1L), eq(1)))
                .thenReturn(expectedResponse);

        // When
        NotificationListResponse result = notificationService.getNotifications(testRequest, testUser);

        // Then
        assertThat(result).isEqualTo(expectedResponse);
        verify(notificationValidator).validateNotificationListRequest(testRequest, testUser);
        verify(notificationRepository).findBySubscriberIdWithPaging(testUser.getId(), false, 0, 10);
        verify(notificationRepository).countBySubscriberIdAndReadStatus(testUser.getId(), false);
        verify(notificationRepository).countBySubscriber_IdAndBoolReadFalse(testUser.getId());
    }

    @Test
    void 알림_읽음_처리_성공() {
        // Given
        Integer notificationId = 1;
        NotificationMarkReadResponse expectedResponse = mock(NotificationMarkReadResponse.class);

        when(notificationValidator.validateNotificationExists(notificationId))
                .thenReturn(testNotification);
        when(notificationMapper.toNotificationMarkReadResponse(testNotification))
                .thenReturn(expectedResponse);

        // When
        NotificationMarkReadResponse result = notificationService.markNotificationAsRead(
                notificationId, testUser);

        // Then
        assertThat(result).isEqualTo(expectedResponse);
        verify(notificationValidator).validateNotificationExists(notificationId);
        verify(notificationValidator).validateNotificationOwnership(testNotification, testUser);
        verify(notificationValidator).validateMarkAsReadable(testNotification);
    }

    @Test
    void 전체_알림_읽음_처리_성공() {
        // Given
        int expectedUpdatedCount = 5;
        when(notificationRepository.markAllAsReadBySubscriberId(eq(testUser.getId()), any(LocalDateTime.class)))
                .thenReturn(expectedUpdatedCount);

        // When
        int result = notificationService.markAllNotificationsAsRead(testUser);

        // Then
        assertThat(result).isEqualTo(expectedUpdatedCount);
        verify(notificationRepository).markAllAsReadBySubscriberId(eq(testUser.getId()), any(LocalDateTime.class));
    }

    @Test
    void 읽지_않은_알림_개수_조회_성공() {
        // Given
        long expectedCount = 3L;
        when(notificationRepository.countBySubscriber_IdAndBoolReadFalse(testUser.getId()))
                .thenReturn(expectedCount);

        // When
        int result = notificationService.getUnreadNotificationCount(testUser);

        // Then
        assertThat(result).isEqualTo((int) expectedCount);
        verify(notificationRepository).countBySubscriber_IdAndBoolReadFalse(testUser.getId());
    }

    @Test
    void 댓글_알림_생성_성공() {
        // Given
        String title = "새로운 댓글이 달렸습니다";
        Notification savedNotification = mock(Notification.class);
        when(savedNotification.getId()).thenReturn(1);

        when(notificationRepository.existsSimilarRecentNotification(
                eq(testPublisher.getId()), eq(testUser.getId()),
                eq(NotificationType.COMMENT), eq(testProduct.getId()), any(LocalDateTime.class)))
                .thenReturn(false);
        when(notificationRepository.save(any(Notification.class)))
                .thenReturn(savedNotification);

        // When
        notificationService.createCommentNotification(testPublisher, testUser, testProduct, title);

        // Then
        verify(notificationValidator).validateNotificationCreation(
                title, testPublisher, testUser, NotificationType.COMMENT, null);
        verify(notificationRepository).save(any(Notification.class));
        verify(sseNotificationService).sendNotification(savedNotification);
    }

    @Test
    void 댓글_알림_생성_중복_방지() {
        // Given
        String title = "새로운 댓글이 달렸습니다";

        when(notificationRepository.existsSimilarRecentNotification(
                eq(testPublisher.getId()), eq(testUser.getId()),
                eq(NotificationType.COMMENT), eq(testProduct.getId()), any(LocalDateTime.class)))
                .thenReturn(true);

        // When
        notificationService.createCommentNotification(testPublisher, testUser, testProduct, title);

        // Then
        verify(notificationRepository, times(0)).save(any(Notification.class));
        verify(sseNotificationService, times(0)).sendNotification(any(Notification.class));
    }

    @Test
    void 거래_알림_생성_성공() {
        // Given
        String title = "거래 요청이 들어왔습니다";
        Notification savedNotification = mock(Notification.class);
        when(savedNotification.getId()).thenReturn(1);

        when(notificationRepository.save(any(Notification.class)))
                .thenReturn(savedNotification);

        // When
        notificationService.createTradeNotification(testPublisher, testUser, testProduct, title);

        // Then
        verify(notificationValidator).validateNotificationCreation(
                title, testPublisher, testUser, NotificationType.TRADE, null);
        verify(notificationRepository).save(any(Notification.class));
        verify(sseNotificationService).sendNotification(savedNotification);
    }

    @Test
    void 시스템_알림_생성_성공() {
        // Given
        String title = "시스템 점검 안내";
        String url = "/system/notice";
        Notification savedNotification = mock(Notification.class);
        when(savedNotification.getId()).thenReturn(1);

        when(notificationRepository.save(any(Notification.class)))
                .thenReturn(savedNotification);

        // When
        notificationService.createSystemNotification(testUser, title, url);

        // Then
        verify(notificationValidator).validateNotificationCreation(
                title, testUser, testUser, NotificationType.SYSTEM, url);
        verify(notificationRepository).save(any(Notification.class));
        verify(sseNotificationService).sendNotification(savedNotification);
    }

    @Test
    void 빈_알림_목록_조회_성공() {
        // Given
        List<Notification> emptyNotifications = Collections.emptyList();
        NotificationListResponse expectedResponse = mock(NotificationListResponse.class);

        when(notificationRepository.findBySubscriberIdWithPaging(
                eq(testUser.getId()), eq(false), eq(0), eq(10)))
                .thenReturn(emptyNotifications);
        when(notificationRepository.countBySubscriberIdAndReadStatus(
                eq(testUser.getId()), eq(false)))
                .thenReturn(0L);
        when(notificationRepository.countBySubscriber_IdAndBoolReadFalse(testUser.getId()))
                .thenReturn(0L);
        when(notificationMapper.toNotificationListResponse(
                eq(emptyNotifications), eq(1), eq(10), eq(0L), eq(0)))
                .thenReturn(expectedResponse);

        // When
        NotificationListResponse result = notificationService.getNotifications(testRequest, testUser);

        // Then
        assertThat(result).isEqualTo(expectedResponse);
        verify(notificationRepository).findBySubscriberIdWithPaging(testUser.getId(), false, 0, 10);
    }

    @Test
    void 읽지_않은_알림만_조회_성공() {
        // Given
        NotificationListRequest unreadOnlyRequest = new NotificationListRequest(1, 10, true);
        List<Notification> notifications = Arrays.asList(testNotification);
        NotificationListResponse expectedResponse = mock(NotificationListResponse.class);

        when(notificationRepository.findBySubscriberIdWithPaging(
                eq(testUser.getId()), eq(true), eq(0), eq(10)))
                .thenReturn(notifications);
        when(notificationRepository.countBySubscriberIdAndReadStatus(
                eq(testUser.getId()), eq(true)))
                .thenReturn(1L);
        when(notificationRepository.countBySubscriber_IdAndBoolReadFalse(testUser.getId()))
                .thenReturn(1L);
        when(notificationMapper.toNotificationListResponse(
                eq(notifications), eq(1), eq(10), eq(1L), eq(1)))
                .thenReturn(expectedResponse);

        // When
        NotificationListResponse result = notificationService.getNotifications(unreadOnlyRequest, testUser);

        // Then
        assertThat(result).isEqualTo(expectedResponse);
        verify(notificationRepository).findBySubscriberIdWithPaging(testUser.getId(), true, 0, 10);
        verify(notificationRepository).countBySubscriberIdAndReadStatus(testUser.getId(), true);
    }
}