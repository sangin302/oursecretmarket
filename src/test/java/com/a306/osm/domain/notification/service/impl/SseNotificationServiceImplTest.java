package com.a306.osm.domain.notification.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.a306.osm.domain.notification.dto.response.SseNotificationResponse;
import com.a306.osm.domain.notification.entity.Notification;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.school.entity.School;
import com.a306.osm.domain.user.entity.Provider;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.global.constants.ProductCategory;
import com.a306.osm.global.constants.TradeType;
import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@ExtendWith(MockitoExtension.class)
class SseNotificationServiceImplTest {

    private SseNotificationServiceImpl sseNotificationService;

    private User testUser;
    private User testPublisher;
    private Product testProduct;
    private School testSchool;
    private Notification testNotification;
    private ConcurrentHashMap<Integer, SseEmitter> connections;

    @Mock
    private SseEmitter mockEmitter;

    @BeforeEach
    void setUp() {
        sseNotificationService = new SseNotificationServiceImpl();
        connections = new ConcurrentHashMap<>();
        ReflectionTestUtils.setField(sseNotificationService, "connections", connections);

        testSchool = School.builder()
                .name("테스트 대학교")
                .city("서울시 강남구")
                .boolMiddle(false)
                .build();

        testUser = User.builder()
                .email("test@example.com")
                .nickname("테스트유저")
                .name("김테스트")
                .school(testSchool)
                .provider(Provider.LOCAL)
                .build();
        ReflectionTestUtils.setField(testUser, "id", 1);

        testPublisher = User.builder()
                .email("publisher@example.com")
                .nickname("발행자")
                .name("김발행")
                .school(testSchool)
                .provider(Provider.LOCAL)
                .build();
        ReflectionTestUtils.setField(testPublisher, "id", 2);

        testProduct = Product.builder()
                .name("테스트 상품")
                .text("테스트 상품 설명")
                .type(TradeType.ITEM)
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
    }

    @Test
    void SSE_연결_생성_성공() throws IOException {
        // Given
        SseEmitter.SseEventBuilder mockEventBuilder = mock(SseEmitter.SseEventBuilder.class);
        when(mockEventBuilder.name(anyString())).thenReturn(mockEventBuilder);
        when(mockEventBuilder.data(any())).thenReturn(mockEventBuilder);
        when(mockEventBuilder.comment(anyString())).thenReturn(mockEventBuilder);

        try (MockedStatic<SseEmitter> mockedSseEmitter = mockStatic(SseEmitter.class)) {
            mockedSseEmitter.when(SseEmitter::event).thenReturn(mockEventBuilder);

            // When
            SseEmitter result = sseNotificationService.createConnection(testUser);

            // Then
            assertThat(result).isNotNull();
            assertThat(connections).containsKey(testUser.getId());
            assertThat(connections.get(testUser.getId())).isEqualTo(result);
        }
    }

    @Test
    void 알림_전송_성공() throws IOException {
        // Given
        connections.put(testUser.getId(), mockEmitter);
        doNothing().when(mockEmitter).send(any(SseEmitter.SseEventBuilder.class));

        try (MockedStatic<SseNotificationResponse> mockedResponse = mockStatic(SseNotificationResponse.class)) {
            SseNotificationResponse mockResponse = mock(SseNotificationResponse.class);
            mockedResponse.when(() -> SseNotificationResponse.from(testNotification))
                    .thenReturn(mockResponse);

            // When
            sseNotificationService.sendNotification(testNotification);

            // Then
            verify(mockEmitter).send(any(SseEmitter.SseEventBuilder.class));
            assertThat(connections).containsKey(testUser.getId());
        }
    }

    @Test
    void 알림_전송_연결_없음() throws IOException {
        // Given - 연결이 없는 상태

        // When
        sseNotificationService.sendNotification(testNotification);

        // Then
        verify(mockEmitter, never()).send(any(SseEmitter.SseEventBuilder.class));
    }

    @Test
    void 알림_전송_실패시_연결_제거() throws IOException {
        // Given
        connections.put(testUser.getId(), mockEmitter);
        doThrow(new IOException("전송 실패")).when(mockEmitter).send(any(SseEmitter.SseEventBuilder.class));

        try (MockedStatic<SseNotificationResponse> mockedResponse = mockStatic(SseNotificationResponse.class)) {
            SseNotificationResponse mockResponse = mock(SseNotificationResponse.class);
            mockedResponse.when(() -> SseNotificationResponse.from(testNotification))
                    .thenReturn(mockResponse);

            // When
            sseNotificationService.sendNotification(testNotification);

            // Then
            assertThat(connections).doesNotContainKey(testUser.getId());
        }
    }

    @Test
    void 시스템_알림_전체_전송_성공() throws IOException {
        // Given
        String title = "시스템 점검 안내";
        String message = "오늘 밤 12시부터 시스템 점검이 진행됩니다.";

        SseEmitter mockEmitter1 = mock(SseEmitter.class);
        SseEmitter mockEmitter2 = mock(SseEmitter.class);

        connections.put(1, mockEmitter1);
        connections.put(2, mockEmitter2);

        doNothing().when(mockEmitter1).send(any(SseEmitter.SseEventBuilder.class));
        doNothing().when(mockEmitter2).send(any(SseEmitter.SseEventBuilder.class));

        // When
        sseNotificationService.sendSystemNotificationToAll(title, message);

        // Then
        verify(mockEmitter1).send(any(SseEmitter.SseEventBuilder.class));
        verify(mockEmitter2).send(any(SseEmitter.SseEventBuilder.class));
        assertThat(connections).hasSize(2);
    }

    @Test
    void 시스템_알림_전송_실패시_연결_제거() throws IOException {
        // Given
        String title = "시스템 점검 안내";
        String message = "오늘 밤 12시부터 시스템 점검이 진행됩니다.";

        SseEmitter mockEmitter1 = mock(SseEmitter.class);
        SseEmitter mockEmitter2 = mock(SseEmitter.class);

        connections.put(1, mockEmitter1);
        connections.put(2, mockEmitter2);

        doNothing().when(mockEmitter1).send(any(SseEmitter.SseEventBuilder.class));
        doThrow(new IOException("전송 실패")).when(mockEmitter2).send(any(SseEmitter.SseEventBuilder.class));

        // When
        sseNotificationService.sendSystemNotificationToAll(title, message);

        // Then
        verify(mockEmitter1).send(any(SseEmitter.SseEventBuilder.class));
        verify(mockEmitter2).send(any(SseEmitter.SseEventBuilder.class));
        assertThat(connections).hasSize(1);
        assertThat(connections).containsKey(1);
        assertThat(connections).doesNotContainKey(2);
    }

    @Test
    void 연결_종료_성공() {
        // Given
        connections.put(testUser.getId(), mockEmitter);
        doNothing().when(mockEmitter).complete();

        // When
        sseNotificationService.closeConnection(testUser.getId());

        // Then
        verify(mockEmitter).complete();
        assertThat(connections).doesNotContainKey(testUser.getId());
    }

    @Test
    void 연결_종료_연결_없음() {
        // Given - 연결이 없는 상태

        // When
        sseNotificationService.closeConnection(testUser.getId());

        // Then
        verify(mockEmitter, never()).complete();
        assertThat(connections).isEmpty();
    }

    @Test
    void 연결_종료_예외_발생() {
        // Given
        connections.put(testUser.getId(), mockEmitter);
        doThrow(new RuntimeException("종료 실패")).when(mockEmitter).complete();

        // When
        sseNotificationService.closeConnection(testUser.getId());

        // Then
        verify(mockEmitter).complete();
        assertThat(connections).doesNotContainKey(testUser.getId());
    }

    @Test
    void 빈_연결_목록에_시스템_알림_전송() {
        // Given
        String title = "시스템 점검 안내";
        String message = "오늘 밤 12시부터 시스템 점검이 진행됩니다.";

        // When
        sseNotificationService.sendSystemNotificationToAll(title, message);

        // Then
        assertThat(connections).isEmpty();
    }

    @Test
    void 다수_사용자_연결_관리() {
        // Given
        User user1 = User.builder().email("user1@test.com").nickname("user1").name("User1").provider(Provider.LOCAL)
                .build();
        User user2 = User.builder().email("user2@test.com").nickname("user2").name("User2").provider(Provider.LOCAL)
                .build();
        User user3 = User.builder().email("user3@test.com").nickname("user3").name("User3").provider(Provider.LOCAL)
                .build();

        ReflectionTestUtils.setField(user1, "id", 1);
        ReflectionTestUtils.setField(user2, "id", 2);
        ReflectionTestUtils.setField(user3, "id", 3);

        // When
        SseEmitter emitter1 = sseNotificationService.createConnection(user1);
        SseEmitter emitter2 = sseNotificationService.createConnection(user2);
        SseEmitter emitter3 = sseNotificationService.createConnection(user3);

        // Then
        assertAll(
                () -> assertThat(connections).hasSize(3),
                () -> assertThat(connections.get(1)).isEqualTo(emitter1),
                () -> assertThat(connections.get(2)).isEqualTo(emitter2),
                () -> assertThat(connections.get(3)).isEqualTo(emitter3)
        );
    }

    @Test
    void 동일_사용자_재연결시_기존_연결_교체() {
        // Given
        SseEmitter firstEmitter = sseNotificationService.createConnection(testUser);

        // When
        SseEmitter secondEmitter = sseNotificationService.createConnection(testUser);

        // Then
        assertAll(
                () -> assertThat(connections).hasSize(1),
                () -> assertThat(connections.get(testUser.getId())).isEqualTo(secondEmitter),
                () -> assertThat(connections.get(testUser.getId())).isNotEqualTo(firstEmitter)
        );
    }

    // 새로운 getActiveConnectionCount() 메서드 테스트 추가

    @Test
    void 초기_상태에서_활성_연결수는_0이어야_한다() {
        // When
        int count = sseNotificationService.getActiveConnectionCount();

        // Then
        assertThat(count).isEqualTo(0);
    }

    @Test
    void SSE_연결_생성시_활성_연결수가_증가해야_한다() {
        // Given & When
        sseNotificationService.createConnection(testUser);
        int count = sseNotificationService.getActiveConnectionCount();

        // Then
        assertThat(count).isEqualTo(1);
    }

    @Test
    void 여러_사용자_연결시_활성_연결수가_정확해야_한다() {
        // Given
        User user1 = User.builder().email("user1@test.com").nickname("user1").name("User1").provider(Provider.LOCAL).build();
        User user2 = User.builder().email("user2@test.com").nickname("user2").name("User2").provider(Provider.LOCAL).build();
        User user3 = User.builder().email("user3@test.com").nickname("user3").name("User3").provider(Provider.LOCAL).build();

        ReflectionTestUtils.setField(user1, "id", 10);
        ReflectionTestUtils.setField(user2, "id", 20);
        ReflectionTestUtils.setField(user3, "id", 30);

        // When
        sseNotificationService.createConnection(user1);
        sseNotificationService.createConnection(user2);
        sseNotificationService.createConnection(user3);
        int count = sseNotificationService.getActiveConnectionCount();

        // Then
        assertThat(count).isEqualTo(3);
    }

    @Test
    void SSE_연결_종료시_활성_연결수가_감소해야_한다() {
        // Given
        sseNotificationService.createConnection(testUser);
        assertThat(sseNotificationService.getActiveConnectionCount()).isEqualTo(1);

        // When
        sseNotificationService.closeConnection(testUser.getId());
        int count = sseNotificationService.getActiveConnectionCount();

        // Then
        assertThat(count).isEqualTo(0);
    }

    @Test
    void 동시_연결_생성_및_종료시_연결수가_정확해야_한다() {
        // Given
        User user1 = User.builder().email("user1@test.com").nickname("user1").name("User1").provider(Provider.LOCAL).build();
        User user2 = User.builder().email("user2@test.com").nickname("user2").name("User2").provider(Provider.LOCAL).build();

        ReflectionTestUtils.setField(user1, "id", 100);
        ReflectionTestUtils.setField(user2, "id", 200);

        // When
        sseNotificationService.createConnection(user1);
        sseNotificationService.createConnection(user2);
        assertThat(sseNotificationService.getActiveConnectionCount()).isEqualTo(2);

        sseNotificationService.closeConnection(user1.getId());
        int count = sseNotificationService.getActiveConnectionCount();

        // Then
        assertThat(count).isEqualTo(1);
        assertThat(connections).containsKey(user2.getId());
        assertThat(connections).doesNotContainKey(user1.getId());
    }

    @Test
    void 알림_전송_실패로_연결_제거시_활성_연결수가_감소해야_한다() throws IOException {
        // Given
        connections.put(testUser.getId(), mockEmitter);
        doThrow(new IOException("전송 실패")).when(mockEmitter).send(any(SseEmitter.SseEventBuilder.class));

        try (MockedStatic<SseNotificationResponse> mockedResponse = mockStatic(SseNotificationResponse.class)) {
            SseNotificationResponse mockResponse = mock(SseNotificationResponse.class);
            mockedResponse.when(() -> SseNotificationResponse.from(testNotification))
                    .thenReturn(mockResponse);

            // 초기 연결 수 확인
            assertThat(sseNotificationService.getActiveConnectionCount()).isEqualTo(1);

            // When
            sseNotificationService.sendNotification(testNotification);
            int count = sseNotificationService.getActiveConnectionCount();

            // Then
            assertThat(count).isEqualTo(0);
        }
    }
}
