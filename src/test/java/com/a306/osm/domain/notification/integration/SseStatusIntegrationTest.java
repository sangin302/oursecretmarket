package com.a306.osm.domain.notification.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.a306.osm.domain.auth.jwt.JwtTokenProvider;
import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.notification.service.SseNotificationService;
import com.a306.osm.domain.school.entity.School;
import com.a306.osm.domain.school.repository.SchoolRepository;
import com.a306.osm.domain.user.entity.Provider;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.domain.user.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.support.AopUtils;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.annotation.DirtiesContext.ClassMode;

/**
 * SSE 상태 관리 통합 테스트
 * 실제 Spring 컨텍스트에서 SSE 연결 생성부터 상태 조회까지 전체 플로우를 테스트
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@DirtiesContext(classMode = ClassMode.BEFORE_EACH_TEST_METHOD)
class SseStatusIntegrationTest {

    private static final Logger log = LoggerFactory.getLogger(SseStatusIntegrationTest.class);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SseNotificationService sseNotificationService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SchoolRepository schoolRepository;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private ObjectMapper objectMapper;

    private School testSchool;
    private List<User> testUsers;
    private List<String> accessTokens;

    @BeforeEach
    void setUp() {
        // 테스트 격리를 위한 기존 연결 정리
        clearAllSseConnections();

        // 테스트 학교 생성
        testSchool = School.builder()
                .name("테스트고등학교")
                .city("서울시")
                .boolMiddle(false)
                .build();
        testSchool = schoolRepository.save(testSchool);

        // 테스트 사용자들 생성
        testUsers = new ArrayList<>();
        accessTokens = new ArrayList<>();

        for (int i = 1; i <= 3; i++) {
            User user = User.builder()
                    .uuid(UUID.randomUUID())
                    .email("test" + i + "@example.com")
                    .nickname("testuser" + i)
                    .name("테스트" + i)
                    .password("password123!")
                    .grade(3)
                    .className("1반")
                    .school(testSchool)
                    .provider(Provider.LOCAL)
                    .ssal(1000)
                    .accumulatedSsal(1000)
                    .quizStreak(0)
                    .boolBlocked(false)
                    .boolActive(true)
                    .build();
            user = userRepository.save(user);
            testUsers.add(user);

            // JWT 토큰 생성
            CustomUserDetails userDetails = new CustomUserDetails(user);
            Authentication authentication = new UsernamePasswordAuthenticationToken(
                    userDetails, null, userDetails.getAuthorities());
            String accessToken = jwtTokenProvider.generateAccessToken(authentication);
            accessTokens.add(accessToken);
        }
    }

    @AfterEach
    void tearDown() {
        // 테스트 후 안전장치로 연결 정리
        clearAllSseConnections();
    }

    /**
     * SSE 연결 정리 메서드
     *
     * 주의: @DirtiesContext(classMode = ClassMode.BEFORE_EACH_TEST_METHOD)가 설정되어 있어
     * 각 테스트 메서드 실행 전에 Spring 컨텍스트가 재시작되므로,
     * 이 메서드는 추가적인 안전장치 역할만 합니다.
     */
    private void clearAllSseConnections() {
        // 현재 활성 연결 수를 확인
        int activeConnections = sseNotificationService.getActiveConnectionCount();
        if (activeConnections > 0) {
            log.warn("테스트 시작 전 {} 개의 기존 SSE 연결이 감지되었습니다. 정리합니다.", activeConnections);

            try {
                // Spring AOP 프록시를 고려하여 실제 타겟 클래스 접근
                Class<?> targetClass = AopUtils.getTargetClass(sseNotificationService);
                Field connectionsField = targetClass.getDeclaredField("connections");
                connectionsField.setAccessible(true);

                @SuppressWarnings("unchecked")
                Map<Integer, ?> connections = (Map<Integer, ?>) connectionsField.get(sseNotificationService);

                // 모든 연결 정리 (null 안전성 검사 추가)
                if (connections != null) {
                    connections.clear();
                    log.info("모든 SSE 연결이 정리되었습니다. 정리 후 연결 수: {}",
                            sseNotificationService.getActiveConnectionCount());
                } else {
                    log.warn("connections 필드가 null입니다. @DirtiesContext로 인한 컨텍스트 재시작으로 정상적인 상황입니다.");
                }

            } catch (Exception e) {
                log.error("SSE 연결 정리 중 오류 발생. Reflection을 통한 정리 실패: {}", e.getMessage());
                log.info("@DirtiesContext가 설정되어 있으므로 각 테스트는 깨끗한 컨텍스트에서 실행됩니다.");
                // Reflection 실패 시에도 테스트는 계속 진행 (@DirtiesContext가 보장함)
            }
        } else {
            log.debug("기존 SSE 연결이 없습니다. 깨끗한 상태로 테스트를 시작합니다.");
        }
    }

    @Test
    void SSE_연결_생성부터_상태_조회까지_전체_플로우() throws Exception {
        // Given: 초기 상태 확인
        MvcResult initialResult = mockMvc.perform(get("/api/notifications/sse-status")
                        .header("Authorization", "Bearer " + accessTokens.get(0)))
                .andDo(print())
                .andExpect(status().isOk())
                .andReturn();

        String initialResponse = initialResult.getResponse().getContentAsString();
        assertThat(initialResponse).contains("\"activeConnections\":0");

        // When: SSE 연결 생성
        User user1 = testUsers.get(0);
        CustomUserDetails userDetails1 = new CustomUserDetails(user1);
        SseEmitter emitter1 = sseNotificationService.createConnection(user1);

        // Then: 연결 후 상태 확인
        mockMvc.perform(get("/api/notifications/sse-status")
                        .header("Authorization", "Bearer " + accessTokens.get(0)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeConnections").value(1))
                .andExpect(jsonPath("$.serverStatus").value("running"));

        // 연결 종료
        sseNotificationService.closeConnection(user1.getId());

        // 종료 후 상태 확인
        mockMvc.perform(get("/api/notifications/sse-status")
                        .header("Authorization", "Bearer " + accessTokens.get(0)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeConnections").value(0));
    }

    @Test
    void 다중_사용자_SSE_연결_상태_추적() throws Exception {
        // Given & When: 여러 사용자가 순차적으로 연결
        for (int i = 0; i < testUsers.size(); i++) {
            User user = testUsers.get(i);
            sseNotificationService.createConnection(user);

            // 각 연결 후 상태 확인
            mockMvc.perform(get("/api/notifications/sse-status")
                            .header("Authorization", "Bearer " + accessTokens.get(i)))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.activeConnections").value(i + 1));
        }

        // Then: 모든 연결이 활성화되어 있는지 확인
        assertThat(sseNotificationService.getActiveConnectionCount()).isEqualTo(testUsers.size());

        // 중간 사용자 연결 종료
        sseNotificationService.closeConnection(testUsers.get(1).getId());

        // 연결 수 감소 확인
        mockMvc.perform(get("/api/notifications/sse-status")
                        .header("Authorization", "Bearer " + accessTokens.get(0)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeConnections").value(testUsers.size() - 1));
    }

    @Test
    void 동시_다발적인_SSE_연결_생성_및_상태_조회() throws Exception {
        // Given
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch endLatch = new CountDownLatch(threadCount);

        List<CompletableFuture<Void>> futures = new ArrayList<>();

        // When: 동시에 여러 연결 생성 시도
        for (int i = 0; i < threadCount; i++) {
            final int index = i % testUsers.size(); // 사용자 순환
            CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                try {
                    startLatch.await(); // 모든 스레드가 준비될 때까지 대기
                    User user = testUsers.get(index);
                    sseNotificationService.createConnection(user);
                    endLatch.countDown();
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }, executor);
            futures.add(future);
        }

        // 모든 스레드 동시 시작
        startLatch.countDown();

        // 모든 연결이 완료될 때까지 대기
        boolean completed = endLatch.await(10, TimeUnit.SECONDS);
        assertThat(completed).isTrue();

        // Then: 최종 연결 수 확인 (사용자가 3명이므로 최대 3개)
        mockMvc.perform(get("/api/notifications/sse-status")
                        .header("Authorization", "Bearer " + accessTokens.get(0)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeConnections").value(testUsers.size()));

        executor.shutdown();
    }

    @Test
    void SSE_연결_재연결_시_상태_업데이트() throws Exception {
        // Given
        User user = testUsers.get(0);
        String token = accessTokens.get(0);

        // 첫 번째 연결
        SseEmitter firstEmitter = sseNotificationService.createConnection(user);

        mockMvc.perform(get("/api/notifications/sse-status")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeConnections").value(1));

        // When: 같은 사용자가 재연결
        SseEmitter secondEmitter = sseNotificationService.createConnection(user);

        // Then: 연결 수는 여전히 1 (교체됨)
        mockMvc.perform(get("/api/notifications/sse-status")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeConnections").value(1));

        assertThat(firstEmitter).isNotEqualTo(secondEmitter);
    }

    @Test
    void SSE_상태_API와_실제_서비스_상태_일치_검증() throws Exception {
        // Given
        User user1 = testUsers.get(0);
        User user2 = testUsers.get(1);

        // When: 서비스를 통해 연결 생성
        sseNotificationService.createConnection(user1);
        sseNotificationService.createConnection(user2);

        // Then: API 응답과 실제 서비스 상태 비교
        MvcResult result = mockMvc.perform(get("/api/notifications/sse-status")
                        .header("Authorization", "Bearer " + accessTokens.get(0)))
                .andExpect(status().isOk())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        int apiReportedCount = objectMapper.readTree(response).get("activeConnections").asInt();
        int actualServiceCount = sseNotificationService.getActiveConnectionCount();

        assertAll(
                () -> assertThat(apiReportedCount).isEqualTo(2),
                () -> assertThat(actualServiceCount).isEqualTo(2),
                () -> assertThat(apiReportedCount).isEqualTo(actualServiceCount)
        );
    }

    @Test
    void 연결_에러_시뮬레이션_후_상태_확인() throws Exception {
        // Given
        User user = testUsers.get(0);
        sseNotificationService.createConnection(user);

        // 초기 상태 확인
        assertThat(sseNotificationService.getActiveConnectionCount()).isEqualTo(1);

        // When: 연결 강제 종료
        sseNotificationService.closeConnection(user.getId());

        // Then: 상태가 즉시 업데이트되는지 확인
        mockMvc.perform(get("/api/notifications/sse-status")
                        .header("Authorization", "Bearer " + accessTokens.get(0)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeConnections").value(0));
    }
}