package com.a306.osm.domain.notification.mapper;

import com.a306.osm.domain.notification.dto.response.NotificationListResponse;
import com.a306.osm.domain.notification.dto.response.NotificationMarkReadResponse;
import com.a306.osm.domain.notification.dto.response.NotificationResponse;
import com.a306.osm.domain.notification.entity.Notification;
import com.a306.osm.domain.notification.entity.NotificationType;
import com.a306.osm.domain.notification.helper.NotificationTestDataProvider;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.user.entity.User;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mapstruct.factory.Mappers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

class NotificationMapperTest {

    private final NotificationMapper notificationMapper = Mappers.getMapper(NotificationMapper.class);

    private User testPublisher;
    private User testSubscriber;
    private Product testProduct;
    private Notification testNotification;

    @BeforeEach
    void setUp() {
        testPublisher = NotificationTestDataProvider.createTestUser(1, "publisher");
        testSubscriber = NotificationTestDataProvider.createTestUser(2, "subscriber");
        testProduct = NotificationTestDataProvider.createTestProduct(1, "테스트 상품", testPublisher);

        testNotification = Notification.createCommentNotification(
                "새로운 댓글이 달렸습니다", testPublisher, testSubscriber, testProduct);
    }

    @Test
    void 알림_엔티티를_응답_DTO로_매핑_성공() {
        // When
        NotificationResponse response = notificationMapper.toNotificationResponse(testNotification);

        // Then
        assertAll(
                () -> assertThat(response.notificationId()).isEqualTo(testNotification.getId()),
                () -> assertThat(response.title()).isEqualTo(testNotification.getTitle()),
                () -> assertThat(response.type()).isEqualTo(testNotification.getType().name()),
                () -> assertThat(response.boolRead()).isEqualTo(testNotification.isBoolRead()),
                () -> assertThat(response.url()).isEqualTo(testNotification.getUrl()),
                () -> assertThat(response.createdAt()).isEqualTo(testNotification.getCreatedAt()),
                () -> assertThat(response.readAt()).isEqualTo(testNotification.getReadAt()),
                () -> assertThat(response.publisher()).isNotNull(),
                () -> assertThat(response.publisher().userId()).isEqualTo(testPublisher.getId()),
                () -> assertThat(response.publisher().nickname()).isEqualTo(testPublisher.getNickname()),
                () -> assertThat(response.product()).isNotNull(),
                () -> assertThat(response.product().productId()).isEqualTo(testProduct.getId()),
                () -> assertThat(response.product().name()).isEqualTo(testProduct.getName())
        );
    }

    @Test
    void 알림_목록을_응답_DTO로_매핑_성공() {
        // Given
        Notification notification1 = Notification.createCommentNotification(
                "첫 번째 알림", testPublisher, testSubscriber, testProduct);
        Notification notification2 = Notification.createTradeNotification(
                "두 번째 알림", testPublisher, testSubscriber, testProduct);

        List<Notification> notifications = Arrays.asList(notification1, notification2);
        int page = 1;
        int size = 10;
        long totalCount = 25L;
        int unreadCount = 3;

        // When
        NotificationListResponse response = notificationMapper.toNotificationListResponse(
                notifications, page, size, totalCount, unreadCount);

        // Then
        assertAll(
                () -> assertThat(response.notifications()).hasSize(2),
                () -> assertThat(response.pagination().currentPage()).isEqualTo(page),
                () -> assertThat(response.pagination().currentSize()).isEqualTo(notifications.size()),
                () -> assertThat(response.pagination().totalElements()).isEqualTo(totalCount),
                () -> assertThat(response.pagination().hasNext()).isTrue(),
                () -> assertThat(response.unreadCount()).isEqualTo(unreadCount)
        );
    }

    @Test
    void 알림_읽음_처리_응답_DTO_매핑_성공() {
        // Given
        testNotification.markAsRead();
        LocalDateTime readAt = testNotification.getReadAt();

        // When
        NotificationMarkReadResponse response = notificationMapper.toNotificationMarkReadResponse(testNotification);

        // Then
        assertAll(
                () -> assertThat(response.notificationId()).isEqualTo(testNotification.getId()),
                () -> assertThat(response.readAt()).isEqualTo(readAt)
        );
    }

    @ParameterizedTest
    @MethodSource("com.a306.osm.domain.notification.helper.NotificationTestDataProvider#다양한_알림_타입_데이터")
    void 알림_타입별_매핑_정상_처리(NotificationType type, String expectedTypeString) {
        // Given
        Notification notification;
        switch (type) {
            case COMMENT -> notification = Notification.createCommentNotification(
                    "댓글 알림", testPublisher, testSubscriber, testProduct);
            case TRADE -> notification = Notification.createTradeNotification(
                    "거래 알림", testPublisher, testSubscriber, testProduct);
            case SYSTEM -> notification = Notification.createSystemNotification(
                    "시스템 알림", testSubscriber, "/system");
            case MENTION -> notification = Notification.createMentionNotification(
                    "멘션 알림", testPublisher, testSubscriber, testProduct);
            default -> throw new IllegalArgumentException("Unknown type: " + type);
        }

        // When
        NotificationResponse response = notificationMapper.toNotificationResponse(notification);

        // Then
        assertThat(response.type()).isEqualTo(expectedTypeString);
    }

    @ParameterizedTest
    @MethodSource("com.a306.osm.domain.notification.helper.NotificationTestDataProvider#null_값_포함_알림_데이터")
    void null_값_포함_알림_매핑_시_안전한_처리(User publisher, Product product, String expectedDefault) {
        // Given
        Notification notification = Notification.createSystemNotification(
                "시스템 알림", testSubscriber, "/system");

        // publisher와 product를 테스트 시나리오에 맞게 설정
        if (publisher == null) {
            // publisher가 null인 경우를 시뮬레이션하기 위해 새로운 알림 생성
            notification = Notification.createSystemNotification(
                    "시스템 알림", testSubscriber, "/system");
        } else {
            notification = Notification.createCommentNotification(
                    "댓글 알림", publisher, testSubscriber,
                    product != null ? product : testProduct);
        }

        // When
        NotificationResponse response = notificationMapper.toNotificationResponse(notification);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.title()).isNotNull();
        assertThat(response.type()).isNotNull();
    }

    @Test
    void 빈_알림_목록_매핑_성공() {
        // Given
        List<Notification> emptyNotifications = Collections.emptyList();
        int page = 1;
        int size = 10;
        long totalCount = 0L;
        int unreadCount = 0;

        // When
        NotificationListResponse response = notificationMapper.toNotificationListResponse(
                emptyNotifications, page, size, totalCount, unreadCount);

        // Then
        assertAll(
                () -> assertThat(response.notifications()).isEmpty(),
                () -> assertThat(response.pagination().currentPage()).isEqualTo(page),
                () -> assertThat(response.pagination().currentSize()).isEqualTo(0),
                () -> assertThat(response.pagination().totalElements()).isEqualTo(totalCount),
                () -> assertThat(response.pagination().hasNext()).isFalse(),
                () -> assertThat(response.unreadCount()).isEqualTo(unreadCount)
        );
    }

    @Test
    void 페이지네이션_hasNext_계산_정확성_검증() {
        // Given
        List<Notification> notifications = Arrays.asList(testNotification);

        // Case 1: 다음 페이지가 있는 경우
        NotificationListResponse responseWithNext = notificationMapper.toNotificationListResponse(
                notifications, 1, 10, 25L, 3);

        // Case 2: 다음 페이지가 없는 경우 (마지막 페이지)
        NotificationListResponse responseWithoutNext = notificationMapper.toNotificationListResponse(
                notifications, 3, 10, 25L, 3);

        // Case 3: 정확히 마지막 요소까지인 경우
        NotificationListResponse responseExactEnd = notificationMapper.toNotificationListResponse(
                notifications, 3, 10, 25L, 3);

        // Then
        assertAll(
                () -> assertThat(responseWithNext.pagination().hasNext()).isTrue(),
                () -> assertThat(responseWithoutNext.pagination().hasNext()).isFalse(),
                () -> assertThat(responseExactEnd.pagination().hasNext()).isFalse()
        );
    }

    @Test
    void 시스템_알림_매핑_시_상품_정보_null_처리() {
        // Given
        Notification systemNotification = Notification.createSystemNotification(
                "시스템 알림", testSubscriber, "/system/notice");

        // When
        NotificationResponse response = notificationMapper.toNotificationResponse(systemNotification);

        // Then
        assertAll(
                () -> assertThat(response.product()).isNull(),
                () -> assertThat(response.publisher()).isNotNull(),
                () -> assertThat(response.type()).isEqualTo("SYSTEM")
        );
    }

    @Test
    void 읽은_알림과_읽지_않은_알림_상태_매핑_확인() {
        // Given
        Notification unreadNotification = Notification.createCommentNotification(
                "읽지 않은 알림", testPublisher, testSubscriber, testProduct);

        Notification readNotification = Notification.createCommentNotification(
                "읽은 알림", testPublisher, testSubscriber, testProduct);
        readNotification.markAsRead();

        // When
        NotificationResponse unreadResponse = notificationMapper.toNotificationResponse(unreadNotification);
        NotificationResponse readResponse = notificationMapper.toNotificationResponse(readNotification);

        // Then
        assertAll(
                () -> assertThat(unreadResponse.boolRead()).isFalse(),
                () -> assertThat(unreadResponse.readAt()).isNull(),
                () -> assertThat(readResponse.boolRead()).isTrue(),
                () -> assertThat(readResponse.readAt()).isNotNull()
        );
    }

    @Test
    void 대용량_알림_목록_매핑_성능_테스트() {
        // Given
        List<Notification> largeNotificationList = Collections.nCopies(100, testNotification);
        int page = 1;
        int size = 100;
        long totalCount = 1000L;
        int unreadCount = 50;

        // When
        long startTime = System.currentTimeMillis();
        NotificationListResponse response = notificationMapper.toNotificationListResponse(
                largeNotificationList, page, size, totalCount, unreadCount);
        long endTime = System.currentTimeMillis();

        // Then
        assertAll(
                () -> assertThat(response.notifications()).hasSize(100),
                () -> assertThat(endTime - startTime).isLessThan(1000), // 1초 이내 처리
                () -> assertThat(response.pagination().totalElements()).isEqualTo(totalCount)
        );
    }
}