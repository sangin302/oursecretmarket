package com.a306.osm.domain.notification.helper;

import com.a306.osm.domain.notification.service.SseNotificationService;
import com.a306.osm.domain.user.entity.User;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * SSE 연결 시뮬레이터
 * 다양한 연결 시나리오를 시뮬레이션하여 테스트를 지원
 */
public class SseConnectionSimulator {

    private static final Logger log = LoggerFactory.getLogger(SseConnectionSimulator.class);
    private final SseNotificationService sseNotificationService;
    private final ExecutorService executorService;
    private final Random random = new Random();

    public SseConnectionSimulator(SseNotificationService sseNotificationService) {
        this(sseNotificationService, Executors.newFixedThreadPool(10));
    }

    public SseConnectionSimulator(SseNotificationService sseNotificationService, ExecutorService executorService) {
        this.sseNotificationService = sseNotificationService;
        this.executorService = executorService;
    }

    /**
     * 동시 연결 시뮬레이션
     *
     * @param users 연결할 사용자 리스트
     * @return 연결 완료 Future
     */
    public CompletableFuture<ConnectionResult> simulateConcurrentConnections(List<User> users) {
        return CompletableFuture.supplyAsync(() -> {
            CountDownLatch startLatch = new CountDownLatch(1);
            CountDownLatch endLatch = new CountDownLatch(users.size());
            AtomicInteger successCount = new AtomicInteger(0);
            AtomicInteger failCount = new AtomicInteger(0);
            List<SseEmitter> createdEmitters = new ArrayList<>();

            for (User user : users) {
                executorService.submit(() -> {
                    try {
                        startLatch.await(); // 모든 스레드가 동시에 시작
                        SseEmitter emitter = sseNotificationService.createConnection(user);
                        if (emitter != null) {
                            synchronized (createdEmitters) {
                                createdEmitters.add(emitter);
                            }
                            successCount.incrementAndGet();
                        } else {
                            failCount.incrementAndGet();
                        }
                    } catch (Exception e) {
                        log.error("Connection failed for user: " + user.getNickname(), e);
                        failCount.incrementAndGet();
                    } finally {
                        endLatch.countDown();
                    }
                });
            }

            // 모든 스레드 동시 시작
            startLatch.countDown();

            try {
                boolean completed = endLatch.await(30, TimeUnit.SECONDS);
                if (!completed) {
                    log.warn("Timeout waiting for all connections to complete");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("Interrupted while waiting for connections", e);
            }

            return new ConnectionResult(successCount.get(), failCount.get(), createdEmitters);
        });
    }

    /**
     * 연결 해제 시뮬레이션
     *
     * @param users 연결 해제할 사용자들
     */
    public CompletableFuture<DisconnectionResult> simulateDisconnections(List<User> users) {
        return CompletableFuture.supplyAsync(() -> {
            AtomicInteger disconnectedCount = new AtomicInteger(0);
            List<Integer> disconnectedUserIds = new ArrayList<>();

            for (User user : users) {
                try {
                    sseNotificationService.closeConnection(user.getId());
                    disconnectedUserIds.add(user.getId());
                    disconnectedCount.incrementAndGet();
                } catch (Exception e) {
                    log.error("Failed to disconnect user: " + user.getNickname(), e);
                }
            }

            return new DisconnectionResult(disconnectedCount.get(), disconnectedUserIds);
        });
    }

    /**
     * 타임아웃 시뮬레이션
     *
     * @param emitter 타임아웃 시킬 emitter
     * @param delayMs 지연 시간(밀리초)
     */
    public void simulateTimeout(SseEmitter emitter, long delayMs) {
        executorService.submit(() -> {
            try {
                Thread.sleep(delayMs);
                emitter.complete();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("Timeout simulation interrupted", e);
            }
        });
    }

    /**
     * 에러 시뮬레이션
     *
     * @param emitter 에러를 발생시킬 emitter
     * @param exception 발생시킬 예외
     */
    public void simulateError(SseEmitter emitter, Exception exception) {
        executorService.submit(() -> {
            try {
                Thread.sleep(100); // 약간의 지연
                emitter.completeWithError(exception);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("Error simulation interrupted", e);
            }
        });
    }

    /**
     * 재연결 시뮬레이션
     *
     * @param user 재연결할 사용자
     * @param reconnectCount 재연결 횟수
     * @param delayMs 재연결 간격(밀리초)
     */
    public CompletableFuture<ReconnectionResult> simulateReconnections(User user, int reconnectCount, long delayMs) {
        return CompletableFuture.supplyAsync(() -> {
            List<SseEmitter> emitters = new ArrayList<>();
            int successfulReconnects = 0;

            for (int i = 0; i < reconnectCount; i++) {
                try {
                    if (i > 0) {
                        Thread.sleep(delayMs);
                    }
                    SseEmitter emitter = sseNotificationService.createConnection(user);
                    if (emitter != null) {
                        emitters.add(emitter);
                        successfulReconnects++;
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    log.error("Reconnection interrupted", e);
                    break;
                } catch (Exception e) {
                    log.error("Reconnection failed for user: " + user.getNickname(), e);
                }
            }

            return new ReconnectionResult(successfulReconnects, emitters);
        });
    }

    /**
     * 랜덤 연결/해제 시뮬레이션
     *
     * @param users 사용자 리스트
     * @param duration 시뮬레이션 기간(초)
     * @param connectionRate 연결 생성 확률 (0.0 ~ 1.0)
     */
    public CompletableFuture<RandomSimulationResult> simulateRandomConnectionActivity(
            List<User> users, int duration, double connectionRate) {

        return CompletableFuture.supplyAsync(() -> {
            long endTime = System.currentTimeMillis() + (duration * 1000L);
            AtomicInteger totalConnections = new AtomicInteger(0);
            AtomicInteger totalDisconnections = new AtomicInteger(0);

            while (System.currentTimeMillis() < endTime) {
                for (User user : users) {
                    if (random.nextDouble() < connectionRate) {
                        // 연결 생성
                        try {
                            sseNotificationService.createConnection(user);
                            totalConnections.incrementAndGet();
                        } catch (Exception e) {
                            log.error("Random connection failed", e);
                        }
                    } else if (random.nextDouble() < 0.3) { // 30% 확률로 연결 해제
                        try {
                            sseNotificationService.closeConnection(user.getId());
                            totalDisconnections.incrementAndGet();
                        } catch (Exception e) {
                            log.error("Random disconnection failed", e);
                        }
                    }
                }

                try {
                    Thread.sleep(100); // 100ms 간격으로 시뮬레이션
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }

            int finalActiveConnections = sseNotificationService.getActiveConnectionCount();
            return new RandomSimulationResult(
                    totalConnections.get(),
                    totalDisconnections.get(),
                    finalActiveConnections
            );
        });
    }

    /**
     * 부하 테스트 시뮬레이션
     *
     * @param userCount 사용자 수
     * @param wavesCount 웨이브 수
     * @param waveDelayMs 웨이브 간격
     */
    public CompletableFuture<LoadTestResult> simulateLoadInWaves(int userCount, int wavesCount, long waveDelayMs) {
        return CompletableFuture.supplyAsync(() -> {
            int usersPerWave = userCount / wavesCount;
            List<Long> waveLatencies = new ArrayList<>();
            AtomicInteger totalSuccess = new AtomicInteger(0);

            for (int wave = 0; wave < wavesCount; wave++) {
                long waveStart = System.currentTimeMillis();
                List<User> waveUsers = SseTestDataProvider.createMultipleTestUsers(usersPerWave);

                simulateConcurrentConnections(waveUsers).join();
                totalSuccess.addAndGet(usersPerWave);

                long waveLatency = System.currentTimeMillis() - waveStart;
                waveLatencies.add(waveLatency);

                if (wave < wavesCount - 1) {
                    try {
                        Thread.sleep(waveDelayMs);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }

            double avgLatency = waveLatencies.stream()
                    .mapToLong(Long::longValue)
                    .average()
                    .orElse(0);

            return new LoadTestResult(totalSuccess.get(), avgLatency, waveLatencies);
        });
    }

    /**
     * 리소스 정리
     */
    public void shutdown() {
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    // Result 클래스들

    public static class ConnectionResult {
        public final int successCount;
        public final int failCount;
        public final List<SseEmitter> emitters;

        public ConnectionResult(int successCount, int failCount, List<SseEmitter> emitters) {
            this.successCount = successCount;
            this.failCount = failCount;
            this.emitters = emitters;
        }
    }

    public static class DisconnectionResult {
        public final int disconnectedCount;
        public final List<Integer> disconnectedUserIds;

        public DisconnectionResult(int disconnectedCount, List<Integer> disconnectedUserIds) {
            this.disconnectedCount = disconnectedCount;
            this.disconnectedUserIds = disconnectedUserIds;
        }
    }

    public static class ReconnectionResult {
        public final int successfulReconnects;
        public final List<SseEmitter> emitters;

        public ReconnectionResult(int successfulReconnects, List<SseEmitter> emitters) {
            this.successfulReconnects = successfulReconnects;
            this.emitters = emitters;
        }
    }

    public static class RandomSimulationResult {
        public final int totalConnections;
        public final int totalDisconnections;
        public final int finalActiveConnections;

        public RandomSimulationResult(int totalConnections, int totalDisconnections, int finalActiveConnections) {
            this.totalConnections = totalConnections;
            this.totalDisconnections = totalDisconnections;
            this.finalActiveConnections = finalActiveConnections;
        }
    }

    public static class LoadTestResult {
        public final int totalSuccess;
        public final double averageLatency;
        public final List<Long> waveLatencies;

        public LoadTestResult(int totalSuccess, double averageLatency, List<Long> waveLatencies) {
            this.totalSuccess = totalSuccess;
            this.averageLatency = averageLatency;
            this.waveLatencies = waveLatencies;
        }
    }
}