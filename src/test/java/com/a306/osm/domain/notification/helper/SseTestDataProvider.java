package com.a306.osm.domain.notification.helper;

import com.a306.osm.domain.school.entity.School;
import com.a306.osm.domain.user.entity.Provider;
import com.a306.osm.domain.user.entity.User;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * SSE 테스트용 데이터 생성 헬퍼 클래스
 */
public class SseTestDataProvider {

    /**
     * 테스트용 User 객체 생성
     *
     * @param id       사용자 ID
     * @param nickname 닉네임
     * @return 생성된 User 객체
     */
    public static User createTestUser(Integer id, String nickname) {
        School school = createTestSchool();

        User user = User.builder()
                .uuid(UUID.randomUUID())
                .email(nickname + "@test.com")
                .nickname(nickname)
                .name(nickname + "님")
                .password("password123!")
                .grade(3)
                .className("1반")
                .school(school)
                .provider(Provider.LOCAL)
                .ssal(1000)
                .accumulatedSsal(1000)
                .quizStreak(0)
                .boolBlocked(false)
                .build();

        // ID는 직접 설정 (JPA가 관리하지 않는 테스트 객체이므로)
        if (id != null) {
            ReflectionTestUtils.setField(user, "id", id);
        }

        return user;
    }

    /**
     * 테스트용 School 객체 생성
     *
     * @return 생성된 School 객체
     */
    public static School createTestSchool() {
        School school = School.builder()
                .name("테스트고등학교")
                .city("서울시")
                .boolMiddle(false)
                .build();

        ReflectionTestUtils.setField(school, "id", 1);
        return school;
    }

    /**
     * 여러 테스트 사용자 생성
     *
     * @param count 생성할 사용자 수
     * @return 생성된 사용자 리스트
     */
    public static List<User> createMultipleTestUsers(int count) {
        List<User> users = new ArrayList<>();

        for (int i = 1; i <= count; i++) {
            User user = createTestUser(i, "testuser" + i);
            users.add(user);
        }

        return users;
    }

    /**
     * 테스트용 SseEmitter 생성 (기본 타임아웃: 30분)
     *
     * @return 생성된 SseEmitter
     */
    public static SseEmitter createTestSseEmitter() {
        return new SseEmitter(30 * 60 * 1000L);
    }

    /**
     * 테스트용 SseEmitter 생성 (커스텀 타임아웃)
     *
     * @param timeout 타임아웃 시간(밀리초)
     * @return 생성된 SseEmitter
     */
    public static SseEmitter createTestSseEmitter(Long timeout) {
        return new SseEmitter(timeout);
    }

    /**
     * OAuth 사용자 생성
     *
     * @param id         사용자 ID
     * @param providerId OAuth 제공자 ID
     * @return 생성된 OAuth 사용자
     */
    public static User createOAuthUser(Integer id, String providerId) {
        School school = createTestSchool();

        User user = User.builder()
                .uuid(UUID.randomUUID())
                .email("oauth" + id + "@kakao.com")
                .nickname("oauth_user" + id)
                .name("OAuth사용자" + id)
                .school(school)
                .provider(Provider.KAKAO)
                .providerId(providerId)
                .ssal(1000)
                .grade(2)
                .className("3반")
                .build();

        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }

    /**
     * 차단된 사용자 생성
     *
     * @param id 사용자 ID
     * @return 차단된 사용자
     */
    public static User createBlockedUser(Integer id) {
        User user = createTestUser(id, "blocked_user" + id);
        ReflectionTestUtils.setField(user, "boolBlocked", true);
        return user;
    }

    /**
     * 다양한 학교의 사용자들 생성
     *
     * @param schoolCount 학교 수
     * @param usersPerSchool 학교당 사용자 수
     * @return 생성된 사용자 리스트
     */
    public static List<User> createUsersFromDifferentSchools(int schoolCount, int usersPerSchool) {
        List<User> users = new ArrayList<>();
        int userId = 1;

        for (int schoolIdx = 1; schoolIdx <= schoolCount; schoolIdx++) {
            School school = School.builder()
                    .name("테스트학교" + schoolIdx)
                    .city("도시" + schoolIdx)
                    .boolMiddle(schoolIdx % 2 == 0)
                    .build();
            ReflectionTestUtils.setField(school, "id", schoolIdx);

            for (int userIdx = 1; userIdx <= usersPerSchool; userIdx++) {
                User user = User.builder()
                        .uuid(UUID.randomUUID())
                        .email("user" + userId + "@school" + schoolIdx + ".com")
                        .nickname("user" + userId)
                        .name("사용자" + userId)
                        .password("password123!")
                        .grade((userIdx % 3) + 1)
                        .className(userIdx + "반")
                        .school(school)
                        .provider(Provider.LOCAL)
                        .ssal(1000 * userIdx)
                        .build();

                ReflectionTestUtils.setField(user, "id", userId);
                users.add(user);
                userId++;
            }
        }

        return users;
    }

    /**
     * 테스트용 SSE 이벤트 데이터 생성
     *
     * @param eventType 이벤트 타입
     * @param data      이벤트 데이터
     * @return SseEventBuilder 모의 객체를 위한 데이터 맵
     */
    public static SseEventData createTestSseEventData(String eventType, Object data) {
        return new SseEventData(eventType, data, "test-comment");
    }

    /**
     * SSE 이벤트 데이터 래퍼 클래스
     */
    public static class SseEventData {
        public final String eventType;
        public final Object data;
        public final String comment;

        public SseEventData(String eventType, Object data, String comment) {
            this.eventType = eventType;
            this.data = data;
            this.comment = comment;
        }
    }

    /**
     * 연결 시뮬레이션을 위한 테스트 시나리오 생성
     *
     * @param scenarioType 시나리오 타입 (normal, concurrent, reconnect, error)
     * @return 시나리오에 맞는 사용자 리스트
     */
    public static List<User> createScenarioUsers(String scenarioType) {
        switch (scenarioType) {
            case "normal":
                // 일반적인 연결 시나리오: 3명의 사용자
                return createMultipleTestUsers(3);

            case "concurrent":
                // 동시 연결 시나리오: 20명의 사용자
                return createMultipleTestUsers(20);

            case "reconnect":
                // 재연결 시나리오: 같은 사용자 3개 인스턴스
                User user = createTestUser(1, "reconnect_user");
                return List.of(user, user, user);

            case "error":
                // 에러 시나리오: 정상 사용자와 차단 사용자 혼합
                List<User> errorUsers = new ArrayList<>();
                errorUsers.add(createTestUser(1, "normal_user"));
                errorUsers.add(createBlockedUser(2));
                errorUsers.add(createTestUser(3, "another_normal"));
                return errorUsers;

            default:
                return createMultipleTestUsers(5);
        }
    }
}