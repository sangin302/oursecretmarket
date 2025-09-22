package com.a306.osm.domain.notification.helper;

import com.a306.osm.domain.notification.entity.NotificationType;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.school.entity.School;
import com.a306.osm.domain.user.entity.Provider;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.global.constants.ProductCategory;
import com.a306.osm.global.constants.TradeType;
import java.util.Arrays;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.springframework.test.util.ReflectionTestUtils;

public class NotificationTestDataProvider {

    public static Stream<Arguments> 유효하지_않은_페이지네이션_파라미터() {
        return Stream.of(
                Arguments.of(0, 10, "PAGE_TOO_SMALL"),
                Arguments.of(1, 0, "SIZE_TOO_SMALL"),
                Arguments.of(1, 101, "SIZE_TOO_LARGE"),
                Arguments.of(-1, 10, "PAGE_TOO_SMALL"),
                Arguments.of(1, -1, "SIZE_TOO_SMALL")
        );
    }

    public static Stream<Arguments> 유효한_페이지네이션_파라미터() {
        return Stream.of(
                Arguments.of(1, 10),
                Arguments.of(1, 1),
                Arguments.of(1, 100),
                Arguments.of(50, 20),
                Arguments.of(2, 50)
        );
    }

    public static Stream<Arguments> 다양한_알림_타입_데이터() {
        return Arrays.stream(NotificationType.values())
                .map(type -> Arguments.of(type, type.name()));
    }

    public static Stream<Arguments> 유효하지_않은_알림_생성_요청() {
        User validUser = createTestUser(1, "validuser");

        return Stream.of(
                Arguments.of("", validUser, validUser, NotificationType.COMMENT, null, "NOTIFICATION_TITLE_REQUIRED"),
                Arguments.of("   ", validUser, validUser, NotificationType.COMMENT, null,
                        "NOTIFICATION_TITLE_REQUIRED"),
                Arguments.of("A".repeat(256), validUser, validUser, NotificationType.COMMENT, null,
                        "NOTIFICATION_TITLE_TOO_LONG"),
                Arguments.of("유효한 제목", null, validUser, NotificationType.COMMENT, null,
                        "NOTIFICATION_PUBLISHER_REQUIRED"),
                Arguments.of("유효한 제목", validUser, null, NotificationType.COMMENT, null,
                        "NOTIFICATION_SUBSCRIBER_REQUIRED"),
                Arguments.of("유효한 제목", validUser, validUser, NotificationType.SYSTEM, "A".repeat(256),
                        "NOTIFICATION_URL_TOO_LONG"),
                Arguments.of("유효한 제목", validUser, validUser, NotificationType.COMMENT, "A".repeat(256),
                        "NOTIFICATION_URL_TOO_LONG")
        );
    }

    public static Stream<Arguments> 유효한_알림_생성_요청() {
        User publisher = createTestUser(1, "publisher");
        User subscriber = createTestUser(2, "subscriber");

        return Stream.of(
                Arguments.of("댓글 알림", publisher, subscriber, NotificationType.COMMENT, null),
                Arguments.of("거래 알림", publisher, subscriber, NotificationType.TRADE, null),
                Arguments.of("시스템 알림", publisher, subscriber, NotificationType.SYSTEM, "/system/notice"),
                Arguments.of("멘션 알림", publisher, subscriber, NotificationType.MENTION, "/products/123")
        );
    }

    public static Stream<Arguments> null_값_포함_알림_데이터() {
        User validUser = createTestUser(1, "testuser");
        Product validProduct = createTestProduct(1, "테스트 상품", validUser);

        return Stream.of(
                Arguments.of(null, validProduct, "Unknown"),
                Arguments.of(validUser, null, "Unknown Product"),
                Arguments.of(null, null, "Unknown")
        );
    }

    public static Stream<Arguments> 사용자_조합_시나리오() {
        User user1 = createTestUser(1, "user1");
        User user2 = createTestUser(2, "user2");
        User user3 = createTestUser(3, "user3");

        return Stream.of(
                Arguments.of("동일_사용자_댓글작성", user1, user1, user1, false, false),
                Arguments.of("다른_사용자_댓글작성", user2, user1, user1, true, false),
                Arguments.of("다른_사용자_답글작성", user2, user1, user3, true, true),
                Arguments.of("상품소유자_답글작성", user1, user1, user2, false, true),
                Arguments.of("댓글작성자_답글작성", user2, user1, user2, true, false),
                Arguments.of("null_사용자_댓글작성", null, user1, user1, false, false)
        );
    }

    public static Stream<Arguments> 권한_없는_요청_시나리오() {
        User owner = createTestUser(1, "owner");
        User other = createTestUser(2, "other");

        return Stream.of(
                Arguments.of(1, other, "NOTIFICATION_ACCESS_DENIED"),
                Arguments.of(2, other, "NOTIFICATION_ACCESS_DENIED"),
                Arguments.of(999, owner, "NOTIFICATION_NOT_FOUND"),
                Arguments.of(-1, owner, "VALIDATION_ERROR")
        );
    }

    public static Stream<Arguments> 유효하지_않은_요청_파라미터() {
        return Stream.of(
                Arguments.of("page", 0, "PAGE_TOO_SMALL"),
                Arguments.of("size", 0, "SIZE_TOO_SMALL"),
                Arguments.of("size", 101, "SIZE_TOO_LARGE"),
                Arguments.of("notificationId", -1, "VALIDATION_ERROR"),
                Arguments.of("notificationId", 0, "VALIDATION_ERROR")
        );
    }

    public static Stream<Arguments> 다양한_알림_시나리오() {
        return Stream.of(
                Arguments.of(NotificationType.COMMENT, "댓글_알림_시나리오"),
                Arguments.of(NotificationType.TRADE, "거래_알림_시나리오"),
                Arguments.of(NotificationType.SYSTEM, "시스템_알림_시나리오"),
                Arguments.of(NotificationType.MENTION, "멘션_알림_시나리오")
        );
    }

    public static Stream<Arguments> SSE_연결_테스트_시나리오() {
        return Stream.of(
                Arguments.of("정상_연결", true, false),
                Arguments.of("연결_실패", false, true),
                Arguments.of("타임아웃_연결", true, true)
        );
    }

    public static User createTestUser(Integer id, String nickname) {
        School school = School.builder()
                .id(1)
                .name("테스트 대학교")
                .city("서울시 강남구")
                .boolMiddle(false)
                .build();

        User user = User.builder()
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

        // 테스트를 위해 ID 설정
        if (id != null) {
            ReflectionTestUtils.setField(user, "id", id);
        }

        return user;
    }

    public static Product createTestProduct(Integer id, String title, User seller) {
        return Product.builder()
                .name(title)
                .text(title + " 설명")
                .type(TradeType.ITEM)
                .price(10000)
                .user(seller)
                .category(ProductCategory.BOOKS)
                .adTierId(1)
                .build();
    }

    public static School createTestSchool(Integer id, String name) {
        return School.builder()
                .id(id)
                .name(name)
                .city("서울시 강남구")
                .boolMiddle(false)
                .build();
    }
}
