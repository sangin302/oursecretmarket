package com.a306.osm.domain.notification.performance;

import static org.assertj.core.api.Assertions.assertThat;

import com.a306.osm.domain.notification.helper.SseConnectionSimulator;
import com.a306.osm.domain.notification.service.SseNotificationService;
import com.a306.osm.domain.school.entity.School;
import com.a306.osm.domain.school.repository.SchoolRepository;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.domain.user.repository.UserRepository;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/**
 * SSE 성능 및 부하 테스트
 * <p>
 * 주의: 이 테스트들은 시간이 오래 걸리므로 기본적으로 비활성화되어 있습니다. 필요시 @Disabled 애노테이션을 제거하고 실행하세요.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
@Disabled("성능 테스트는 배포 시 시간이 오래 걸리므로 비활성화")
class SseLoadTest {

    @Autowired
    private SseNotificationService sseNotificationService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SchoolRepository schoolRepository;

    private SseConnectionSimulator simulator;
    private ExecutorService executorService;
    private School testSchool;
    private MemoryMXBean memoryMXBean;

    @BeforeEach
    void setUp() {
        executorService = Executors.newFixedThreadPool(20);
        simulator = new SseConnectionSimulator(sseNotificationService, executorService);
        memoryMXBean = ManagementFactory.getMemoryMXBean();

        // 테스트 학교 생성
        testSchool = School.builder()
                .name("부하테스트고등학교")
                .city("서울시")
                .boolMiddle(false)
                .build();
        testSchool = schoolRepository.save(testSchool);
    }

    @AfterEach
    void tearDown() {
        simulator.shutdown();
        executorService.shutdown();
    }

    /**
     * 100개의 동시 SSE 연결 성능 테스트 주석 해제하여 실행: 약 5-10초 소요
     */
    // @Test
    @Disabled("배포 시간 단축을 위해 비활성화")
    void test_100_동시_SSE_연결_성능() throws Exception {
        // Given
        int userCount = 100;
        List<User> users = createAndSaveUsers(userCount);

        // 메모리 사용량 측정 시작
        MemoryUsage beforeMemory = memoryMXBean.getHeapMemoryUsage();
        long startTime = System.currentTimeMillis();

        // When
        CompletableFuture<SseConnectionSimulator.ConnectionResult> future =
                simulator.simulateConcurrentConnections(users);

        SseConnectionSimulator.ConnectionResult result = future.get(30, TimeUnit.SECONDS);

        // Then
        long elapsedTime = System.currentTimeMillis() - startTime;
        MemoryUsage afterMemory = memoryMXBean.getHeapMemoryUsage();
        long memoryUsed = (afterMemory.getUsed() - beforeMemory.getUsed()) / (1024 * 1024); // MB

        System.out.println("=== 100개 동시 연결 테스트 결과 ===");
        System.out.println("성공 연결: " + result.successCount);
        System.out.println("실패 연결: " + result.failCount);
        System.out.println("소요 시간: " + elapsedTime + "ms");
        System.out.println("메모리 증가량: " + memoryUsed + "MB");
        System.out.println("평균 연결 시간: " + (elapsedTime / (double) userCount) + "ms");

        // 성능 기준 검증
        assertThat(result.successCount).isEqualTo(userCount);
        assertThat(elapsedTime).isLessThan(10000); // 10초 이내
        assertThat(memoryUsed).isLessThan(100); // 100MB 이내
    }

    /**
     * 메모리 누수 테스트 주석 해제하여 실행: 약 30초 소요
     */
    // @Test
    @Disabled("배포 시간 단축을 위해 비활성화")
    void test_메모리_누수_검증() throws Exception {
        // Given
        int iterations = 10;
        int usersPerIteration = 50;
        List<User> users = createAndSaveUsers(usersPerIteration);

        // 초기 메모리 상태
        System.gc();
        Thread.sleep(1000);
        MemoryUsage initialMemory = memoryMXBean.getHeapMemoryUsage();

        // When: 반복적으로 연결 생성/해제
        for (int i = 0; i < iterations; i++) {
            // 연결 생성
            CompletableFuture<SseConnectionSimulator.ConnectionResult> connectFuture =
                    simulator.simulateConcurrentConnections(users);
            SseConnectionSimulator.ConnectionResult connectResult = connectFuture.get(10, TimeUnit.SECONDS);

            assertThat(connectResult.successCount).isEqualTo(usersPerIteration);

            // 잠시 대기
            Thread.sleep(500);

            // 연결 해제
            CompletableFuture<SseConnectionSimulator.DisconnectionResult> disconnectFuture =
                    simulator.simulateDisconnections(users);
            SseConnectionSimulator.DisconnectionResult disconnectResult = disconnectFuture.get(10, TimeUnit.SECONDS);

            assertThat(disconnectResult.disconnectedCount).isEqualTo(usersPerIteration);

            // 연결 수 확인
            assertThat(sseNotificationService.getActiveConnectionCount()).isEqualTo(0);

            System.out.println("Iteration " + (i + 1) + " completed");
        }

        // Then: 메모리 누수 확인
        System.gc();
        Thread.sleep(1000);
        MemoryUsage finalMemory = memoryMXBean.getHeapMemoryUsage();

        long memoryLeak = (finalMemory.getUsed() - initialMemory.getUsed()) / (1024 * 1024); // MB
        System.out.println("=== 메모리 누수 테스트 결과 ===");
        System.out.println("초기 메모리: " + (initialMemory.getUsed() / (1024 * 1024)) + "MB");
        System.out.println("최종 메모리: " + (finalMemory.getUsed() / (1024 * 1024)) + "MB");
        System.out.println("메모리 증가량: " + memoryLeak + "MB");

        // 메모리 누수가 50MB 이내여야 함
        assertThat(Math.abs(memoryLeak)).isLessThan(50);
    }

    /**
     * 웨이브 부하 테스트 주석 해제하여 실행: 약 20초 소요
     */
    // @Test
    @Disabled("배포 시간 단축을 위해 비활성화")
    void test_웨이브_방식_부하_테스트() throws Exception {
        // Given
        int totalUsers = 200;
        int waves = 4;
        long waveDelay = 2000; // 2초

        // When
        CompletableFuture<SseConnectionSimulator.LoadTestResult> future =
                simulator.simulateLoadInWaves(totalUsers, waves, waveDelay);

        SseConnectionSimulator.LoadTestResult result = future.get(30, TimeUnit.SECONDS);

        // Then
        System.out.println("=== 웨이브 부하 테스트 결과 ===");
        System.out.println("총 성공 연결: " + result.totalSuccess);
        System.out.println("평균 웨이브 지연: " + result.averageLatency + "ms");
        System.out.println("각 웨이브 지연: " + result.waveLatencies);
        System.out.println("최종 활성 연결: " + sseNotificationService.getActiveConnectionCount());

        assertThat(result.totalSuccess).isEqualTo(totalUsers);
        assertThat(result.averageLatency).isLessThan(5000); // 웨이브당 5초 이내
    }

    /**
     * 랜덤 활동 시뮬레이션 테스트 주석 해제하여 실행: 약 10초 소요
     */
    // @Test
    @Disabled("배포 시간 단축을 위해 비활성화")
    void test_랜덤_연결_활동_시뮬레이션() throws Exception {
        // Given
        int userCount = 30;
        int duration = 10; // 10초
        double connectionRate = 0.7; // 70% 확률로 연결
        List<User> users = createAndSaveUsers(userCount);

        // When
        CompletableFuture<SseConnectionSimulator.RandomSimulationResult> future =
                simulator.simulateRandomConnectionActivity(users, duration, connectionRate);

        SseConnectionSimulator.RandomSimulationResult result = future.get(15, TimeUnit.SECONDS);

        // Then
        System.out.println("=== 랜덤 활동 시뮬레이션 결과 ===");
        System.out.println("총 연결 시도: " + result.totalConnections);
        System.out.println("총 연결 해제: " + result.totalDisconnections);
        System.out.println("최종 활성 연결: " + result.finalActiveConnections);

        assertThat(result.totalConnections).isGreaterThan(0);
        assertThat(result.finalActiveConnections).isGreaterThanOrEqualTo(0);
        assertThat(result.finalActiveConnections).isLessThanOrEqualTo(userCount);
    }

    /**
     * 재연결 성능 테스트 주석 해제하여 실행: 약 5초 소요
     */
    // @Test
    @Disabled("배포 시간 단축을 위해 비활성화")
    void test_재연결_성능() throws Exception {
        // Given
        User user = createAndSaveUsers(1).get(0);
        int reconnectCount = 100;
        long delayMs = 10;

        long startTime = System.currentTimeMillis();

        // When
        CompletableFuture<SseConnectionSimulator.ReconnectionResult> future =
                simulator.simulateReconnections(user, reconnectCount, delayMs);

        SseConnectionSimulator.ReconnectionResult result = future.get(30, TimeUnit.SECONDS);

        // Then
        long elapsedTime = System.currentTimeMillis() - startTime;
        double avgReconnectTime = elapsedTime / (double) reconnectCount;

        System.out.println("=== 재연결 성능 테스트 결과 ===");
        System.out.println("재연결 횟수: " + reconnectCount);
        System.out.println("성공 횟수: " + result.successfulReconnects);
        System.out.println("총 소요 시간: " + elapsedTime + "ms");
        System.out.println("평균 재연결 시간: " + avgReconnectTime + "ms");

        assertThat(result.successfulReconnects).isEqualTo(reconnectCount);
        assertThat(avgReconnectTime).isLessThan(100); // 재연결당 100ms 이내
    }

    /**
     * 스트레스 테스트 - 최대 부하 주의: 시스템 리소스를 많이 사용하므로 주의해서 실행 주석 해제하여 실행: 약 60초 소요
     */
    // @Test
    @Disabled("시스템 리소스를 많이 사용하므로 기본 비활성화")
    void test_최대_부하_스트레스_테스트() throws Exception {
        // Given
        int maxUsers = 500;
        List<User> users = createAndSaveUsers(maxUsers);

        System.out.println("=== 스트레스 테스트 시작 ===");
        System.out.println("최대 사용자 수: " + maxUsers);

        // When
        long startTime = System.currentTimeMillis();
        CompletableFuture<SseConnectionSimulator.ConnectionResult> future =
                simulator.simulateConcurrentConnections(users);

        SseConnectionSimulator.ConnectionResult result = future.get(60, TimeUnit.SECONDS);
        long elapsedTime = System.currentTimeMillis() - startTime;

        // Then
        System.out.println("=== 스트레스 테스트 결과 ===");
        System.out.println("성공 연결: " + result.successCount);
        System.out.println("실패 연결: " + result.failCount);
        System.out.println("소요 시간: " + elapsedTime + "ms");
        System.out.println("활성 연결 수: " + sseNotificationService.getActiveConnectionCount());

        // 90% 이상 성공해야 함
        assertThat(result.successCount).isGreaterThanOrEqualTo((int) (maxUsers * 0.9));
    }

    // Helper 메서드

    private List<User> createAndSaveUsers(int count) {
        List<User> users = new ArrayList<>();

        for (int i = 1; i <= count; i++) {
            User user = User.builder()
                    .uuid(java.util.UUID.randomUUID())
                    .email("loadtest" + i + "@test.com")
                    .nickname("loaduser" + i)
                    .name("부하테스트" + i)
                    .password("password123!")
                    .grade(3)
                    .className("1반")
                    .school(testSchool)
                    .provider(com.a306.osm.domain.user.entity.Provider.LOCAL)
                    .ssal(1000)
                    .accumulatedSsal(1000)
                    .quizStreak(0)
                    .boolBlocked(false)
                    .boolActive(true)
                    .build();
            users.add(user);
        }

        // 실제 DB에 저장 (통합 테스트이므로)
        return userRepository.saveAll(users);
    }
}
