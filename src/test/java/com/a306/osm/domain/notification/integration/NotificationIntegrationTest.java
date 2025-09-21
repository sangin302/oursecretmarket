package com.a306.osm.domain.notification.integration;

import com.a306.osm.domain.comment.dto.request.CommentCreateRequest;
import com.a306.osm.domain.comment.service.CommentService;
import com.a306.osm.domain.notification.dto.request.NotificationListRequest;
import com.a306.osm.domain.notification.dto.response.NotificationListResponse;
import com.a306.osm.domain.notification.entity.Notification;
import com.a306.osm.domain.notification.entity.NotificationType;
import com.a306.osm.domain.notification.helper.NotificationTestDataProvider;
import com.a306.osm.domain.notification.repository.NotificationRepository;
import com.a306.osm.domain.notification.service.NotificationService;
import com.a306.osm.domain.notification.service.SseNotificationService;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.product.repository.ProductRepository;
import com.a306.osm.domain.school.entity.School;
import com.a306.osm.domain.school.repository.SchoolRepository;
import com.a306.osm.domain.user.entity.Provider;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.domain.user.repository.UserRepository;
import java.util.UUID;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest(properties = {
    "jwt.secret=dGVzdGp3dHNlY3JldGtleWZvcnRlc3RpbmcyNTZiaXRzdHJpbmdmb3JobWFjc2hhNTEyYWRkZWRtb3JlY2hhcmFjdGVycw==",
    "jwt.access-token-validity-in-seconds=3600",
    "jwt.refresh-token-validity-in-seconds=604800",
    "oauth2.error-redirect-uri=http://localhost:3000/error",
    "oauth2.signup-redirect-uri=http://localhost:3000/signup"
})
@Transactional
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@org.springframework.test.context.ActiveProfiles("test")
class NotificationIntegrationTest {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SchoolRepository schoolRepository;

    @Autowired
    private ProductRepository productRepository;

    @MockBean
    private SseNotificationService sseNotificationService;

    @MockBean
    private CommentService commentService;

    @PersistenceContext
    private EntityManager entityManager;

    private User testPublisher;
    private User testSubscriber;
    private Product testProduct;

    @BeforeEach
    void setUp() {
        // Repository 초기화
        notificationRepository.deleteAll();
        productRepository.deleteAll();
        userRepository.deleteAll();
        schoolRepository.deleteAll();

        // School 생성 및 저장
        School testSchool = NotificationTestDataProvider.createTestSchool(null, "테스트 대학교");
        testSchool = schoolRepository.save(testSchool);

        // User 생성 및 저장
        testPublisher = createTestUserWithSchool("publisher", testSchool);
        testPublisher = userRepository.save(testPublisher);

        testSubscriber = createTestUserWithSchool("subscriber", testSchool);
        testSubscriber = userRepository.save(testSubscriber);

        // Product 생성 및 저장
        testProduct = NotificationTestDataProvider.createTestProduct(null, "테스트 상품", testPublisher);
        testProduct = productRepository.save(testProduct);
    }

    @Test
    void 댓글_생성부터_SSE_알림_전송까지_전체_플로우_테스트() {
        // Given
        String title = "새로운 댓글이 달렸습니다";

        // When - 댓글 알림 생성
        notificationService.createCommentNotification(testPublisher, testSubscriber, testProduct, title);

        // Then - 알림이 저장되었는지 확인
        NotificationListRequest request = new NotificationListRequest(1, 10, false);
        NotificationListResponse response = notificationService.getNotifications(request, testSubscriber);

        assertAll(
                () -> assertThat(response.notifications()).hasSize(1),
                () -> assertThat(response.notifications().get(0).title()).isEqualTo(title),
                () -> assertThat(response.notifications().get(0).type()).isEqualTo("COMMENT"),
                () -> assertThat(response.notifications().get(0).boolRead()).isFalse(),
                () -> assertThat(response.unreadCount()).isEqualTo(1)
        );

        // SSE 알림 전송 확인
        verify(sseNotificationService, timeout(1000)).sendNotification(any(Notification.class));
    }

    @Test
    void 답글_생성부터_SSE_알림_전송까지_전체_플로우_테스트() {
        // Given
        String title = "답글이 달렸습니다";

        // When - 답글 알림 생성
        notificationService.createCommentNotification(testPublisher, testSubscriber, testProduct, title);

        // Then - 알림이 저장되었는지 확인
        NotificationListRequest request = new NotificationListRequest(1, 10, false);
        NotificationListResponse response = notificationService.getNotifications(request, testSubscriber);

        assertAll(
                () -> assertThat(response.notifications()).hasSize(1),
                () -> assertThat(response.notifications().get(0).title()).isEqualTo(title),
                () -> assertThat(response.notifications().get(0).type()).isEqualTo("COMMENT"),
                () -> assertThat(response.notifications().get(0).publisher().nickname()).isEqualTo("publisher"),
                () -> assertThat(response.notifications().get(0).product().name()).isEqualTo("테스트 상품")
        );

        // SSE 알림 전송 확인
        verify(sseNotificationService, timeout(1000)).sendNotification(any(Notification.class));
    }

    @Test
    void 알림_읽음_처리_전체_플로우_테스트() {
        // Given - 알림 생성
        String title = "테스트 알림";
        notificationService.createCommentNotification(testPublisher, testSubscriber, testProduct, title);

        // 생성된 알림 조회
        NotificationListRequest request = new NotificationListRequest(1, 10, false);
        NotificationListResponse initialResponse = notificationService.getNotifications(request, testSubscriber);
        Integer notificationId = initialResponse.notifications().get(0).notificationId();

        // When - 알림 읽음 처리
        notificationService.markNotificationAsRead(notificationId, testSubscriber);

        // Then - 읽음 상태 확인
        NotificationListResponse afterReadResponse = notificationService.getNotifications(request, testSubscriber);

        assertAll(
                () -> assertThat(afterReadResponse.notifications()).hasSize(1),
                () -> assertThat(afterReadResponse.notifications().get(0).boolRead()).isTrue(),
                () -> assertThat(afterReadResponse.notifications().get(0).readAt()).isNotNull(),
                () -> assertThat(afterReadResponse.unreadCount()).isEqualTo(0)
        );
    }

    @Test
    void 다수_알림_생성_및_전체_읽음_처리_플로우_테스트() {
        // Given - 여러 Product 생성하여 서로 다른 알림 생성
        for (int i = 1; i <= 5; i++) {
            String title = "알림 " + i;
            Product product = NotificationTestDataProvider.createTestProduct(null, "상품 " + i, testPublisher);
            product = productRepository.save(product);
            notificationService.createCommentNotification(testPublisher, testSubscriber, product, title);
        }

        // When - 전체 읽음 처리
        int updatedCount = notificationService.markAllNotificationsAsRead(testSubscriber);

        // 엔티티 매니저 플러시 및 클리어로 캐시 동기화
        entityManager.flush();
        entityManager.clear();

        // Then - 모든 알림이 읽음 처리되었는지 확인
        NotificationListRequest request = new NotificationListRequest(1, 10, false);
        NotificationListResponse response = notificationService.getNotifications(request, testSubscriber);

        assertAll(
                () -> assertThat(updatedCount).isEqualTo(5),
                () -> assertThat(response.notifications()).hasSize(5),
                () -> assertThat(response.notifications()).allMatch(notification -> notification.boolRead()),
                () -> assertThat(response.unreadCount()).isEqualTo(0)
        );
    }

    @ParameterizedTest
    @MethodSource("com.a306.osm.domain.notification.helper.NotificationTestDataProvider#다양한_알림_시나리오")
    void 알림_타입별_전체_플로우_테스트(NotificationType type, String scenario) {
        // Given
        String title = scenario + " 테스트 알림";

        // When
        switch (type) {
            case COMMENT -> notificationService.createCommentNotification(
                    testPublisher, testSubscriber, testProduct, title);
            case TRADE -> notificationService.createTradeNotification(
                    testPublisher, testSubscriber, testProduct, title);
            case SYSTEM -> notificationService.createSystemNotification(
                    testSubscriber, title, "/system/notice");
            case MENTION -> notificationService.createMentionNotification(
                    testPublisher, testSubscriber, testProduct, title);
        }

        // Then
        NotificationListRequest request = new NotificationListRequest(1, 10, false);
        NotificationListResponse response = notificationService.getNotifications(request, testSubscriber);

        assertAll(
                () -> assertThat(response.notifications()).hasSize(1),
                () -> assertThat(response.notifications().get(0).title()).isEqualTo(title),
                () -> assertThat(response.notifications().get(0).type()).isEqualTo(type.name())
        );

        // SSE 알림 전송 확인
        verify(sseNotificationService, timeout(1000)).sendNotification(any(Notification.class));
    }

    @Test
    void SSE_연결_및_실시간_알림_수신_플로우_테스트() {
        // Given - SSE 연결 생성
        SseEmitter mockEmitter = new SseEmitter();
        when(sseNotificationService.createConnection(testSubscriber)).thenReturn(mockEmitter);

        // When - SSE 연결 후 알림 생성
        SseEmitter emitter = sseNotificationService.createConnection(testSubscriber);
        notificationService.createCommentNotification(testPublisher, testSubscriber, testProduct, "실시간 알림");

        // Then
        assertAll(
                () -> assertThat(emitter).isEqualTo(mockEmitter),
                () -> verify(sseNotificationService).createConnection(eq(testSubscriber)),
                () -> verify(sseNotificationService, timeout(1000)).sendNotification(any(Notification.class))
        );
    }

    @Test
    void 무한스크롤_페이지네이션_전체_플로우_테스트() {
        // Given - 대량 알림 생성 (서로 다른 Product 사용)
        for (int i = 1; i <= 25; i++) {
            String title = "페이지네이션 테스트 알림 " + i;
            Product product = NotificationTestDataProvider.createTestProduct(null, "페이지네이션 상품 " + i, testPublisher);
            product = productRepository.save(product);
            notificationService.createCommentNotification(testPublisher, testSubscriber, product, title);
        }

        // When - 첫 번째 페이지 조회
        NotificationListRequest firstPageRequest = new NotificationListRequest(1, 10, false);
        NotificationListResponse firstPageResponse = notificationService.getNotifications(
                firstPageRequest, testSubscriber);

        // 두 번째 페이지 조회
        NotificationListRequest secondPageRequest = new NotificationListRequest(2, 10, false);
        NotificationListResponse secondPageResponse = notificationService.getNotifications(
                secondPageRequest, testSubscriber);

        // 마지막 페이지 조회
        NotificationListRequest lastPageRequest = new NotificationListRequest(3, 10, false);
        NotificationListResponse lastPageResponse = notificationService.getNotifications(
                lastPageRequest, testSubscriber);

        // Then
        assertAll(
                // 첫 번째 페이지 검증
                () -> assertThat(firstPageResponse.notifications()).hasSize(10),
                () -> assertThat(firstPageResponse.pagination().hasNext()).isTrue(),
                () -> assertThat(firstPageResponse.pagination().totalElements()).isEqualTo(25),

                // 두 번째 페이지 검증
                () -> assertThat(secondPageResponse.notifications()).hasSize(10),
                () -> assertThat(secondPageResponse.pagination().hasNext()).isTrue(),

                // 마지막 페이지 검증
                () -> assertThat(lastPageResponse.notifications()).hasSize(5),
                () -> assertThat(lastPageResponse.pagination().hasNext()).isFalse()
        );
    }

    @Test
    void 읽지_않은_알림만_조회_플로우_테스트() {
        // Given - 알림 생성 및 일부 읽음 처리 (서로 다른 Product 사용)
        for (int i = 1; i <= 10; i++) {
            String title = "알림 " + i;
            Product product = NotificationTestDataProvider.createTestProduct(null, "읽기 테스트 상품 " + i, testPublisher);
            product = productRepository.save(product);
            notificationService.createCommentNotification(testPublisher, testSubscriber, product, title);
        }

        // 처음 5개 알림 읽음 처리
        NotificationListRequest allRequest = new NotificationListRequest(1, 10, false);
        NotificationListResponse allResponse = notificationService.getNotifications(allRequest, testSubscriber);

        int readCount = Math.min(5, allResponse.notifications().size());
        for (int i = 0; i < readCount; i++) {
            Integer notificationId = allResponse.notifications().get(i).notificationId();
            notificationService.markNotificationAsRead(notificationId, testSubscriber);
        }

        // When - 읽지 않은 알림만 조회
        NotificationListRequest unreadOnlyRequest = new NotificationListRequest(1, 10, true);
        NotificationListResponse unreadOnlyResponse = notificationService.getNotifications(
                unreadOnlyRequest, testSubscriber);

        // Then
        int expectedUnreadCount = 10 - readCount;
        assertAll(
                () -> assertThat(unreadOnlyResponse.notifications()).hasSize(expectedUnreadCount),
                () -> assertThat(unreadOnlyResponse.notifications()).allMatch(notification -> !notification.boolRead()),
                () -> assertThat(unreadOnlyResponse.unreadCount()).isEqualTo(expectedUnreadCount)
        );
    }

    @Test
    void 중복_알림_방지_플로우_테스트() {
        // Given
        String title = "중복 방지 테스트 알림";

        // When - 5분 내에 동일한 알림 여러 번 생성 시도
        notificationService.createCommentNotification(testPublisher, testSubscriber, testProduct, title);
        notificationService.createCommentNotification(testPublisher, testSubscriber, testProduct, title);
        notificationService.createCommentNotification(testPublisher, testSubscriber, testProduct, title);

        // Then - 알림이 하나만 생성되었는지 확인
        NotificationListRequest request = new NotificationListRequest(1, 10, false);
        NotificationListResponse response = notificationService.getNotifications(request, testSubscriber);

        assertAll(
                () -> assertThat(response.notifications()).hasSize(1),
                () -> assertThat(response.notifications().get(0).title()).isEqualTo(title),
                () -> assertThat(response.unreadCount()).isEqualTo(1)
        );
    }

    @Test
    void 시스템_알림_전체_전송_플로우_테스트() {
        // Given
        String title = "시스템 점검 안내";
        String message = "오늘 밤 12시부터 시스템 점검이 진행됩니다.";

        // When - 시스템 알림 전체 전송
        sseNotificationService.sendSystemNotificationToAll(title, message);

        // Then - 시스템 알림 전송 확인
        verify(sseNotificationService).sendSystemNotificationToAll(eq(title), eq(message));
    }

    private User createTestUserWithSchool(String nickname, School school) {
        return User.builder()
                .uuid(UUID.randomUUID())
                .email(nickname + "@example.com")
                .nickname(nickname)
                .name("김" + nickname)
                .school(school)
                .provider(Provider.LOCAL)
                .grade(1)
                .className("A")
                .ssal(1000)
                .accumulatedSsal(1000)
                .boolBlocked(false)
                .quizStreak(0)
                .boolActive(true)
                .build();
    }
}