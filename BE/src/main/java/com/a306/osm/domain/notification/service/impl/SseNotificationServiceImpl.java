package com.a306.osm.domain.notification.service.impl;

import com.a306.osm.domain.notification.dto.response.SseNotificationResponse;
import com.a306.osm.domain.notification.entity.Notification;
import com.a306.osm.domain.notification.service.SseNotificationService;
import com.a306.osm.domain.user.entity.User;
import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Service
@RequiredArgsConstructor
@Slf4j
public class SseNotificationServiceImpl implements SseNotificationService {

    private static final String LOG_PREFIX = "[SseNotificationService] ";
    private static final long SSE_TIMEOUT = 30 * 60 * 1000L; // 30분

    // 사용자별 SSE 연결 관리
    private final Map<Integer, SseEmitter> connections = new ConcurrentHashMap<>();

    @Override
    public SseEmitter createConnection(final User user) {
        if (Objects.isNull(user) || Objects.isNull(user.getId())) {
            log.warn("{} SSE 연결 생성 실패: 사용자 또는 사용자 ID가 null", LOG_PREFIX);
            throw new IllegalArgumentException("사용자와 사용자 ID는 null일 수 없습니다");
        }

        log.info("{} SSE 연결 생성: userId={}", LOG_PREFIX, user.getId());

        SseEmitter emitter = new SseEmitter(SSE_TIMEOUT);
        connections.put(user.getId(), emitter);

        // 연결 종료 시 정리
        emitter.onCompletion(() -> {
            log.debug("{} SSE 연결 완료: userId={}", LOG_PREFIX, user.getId());
            connections.remove(user.getId());
        });

        emitter.onTimeout(() -> {
            log.debug("{} SSE 연결 타임아웃: userId={}", LOG_PREFIX, user.getId());
            connections.remove(user.getId());
        });

        emitter.onError((throwable) -> {
            log.warn("{} SSE 연결 오류: userId={}, error={}",
                    LOG_PREFIX, user.getId(), throwable.getMessage());
            connections.remove(user.getId());
        });

        // 연결 확인 메시지 전송
        try {
            emitter.send(SseEmitter.event()
                    .name("connect")
                    .data("Connected to notification stream")
                    .comment("SSE connection established"));
            log.debug("{} SSE 연결 확인 메시지 전송: userId={}", LOG_PREFIX, user.getId());
        } catch (IOException e) {
            log.error("{} 초기 메시지 전송 실패: userId={}", LOG_PREFIX, user.getId());
            connections.remove(user.getId());
        }

        return emitter;
    }

    @Override
    public void sendNotification(final Notification notification) {
        User subscriber = notification.getSubscriber();
        if (Objects.isNull(subscriber) || Objects.isNull(subscriber.getId())) {
            log.debug("{} 알림 수신자 또는 수신자 ID가 null: 전송 생략", LOG_PREFIX);
            return;
        }

        Integer subscriberId = subscriber.getId();
        SseEmitter emitter = connections.get(subscriberId);

        if (Objects.isNull(emitter)) {
            log.debug("{} SSE 연결 없음: subscriberId={}", LOG_PREFIX, subscriberId);
            return;
        }

        try {
            SseNotificationResponse response = SseNotificationResponse.from(notification);
            emitter.send(SseEmitter.event()
                    .id("notification_" + notification.getId())
                    .name("notification")
                    .data(response)
                    .comment("New notification received"));

            log.debug("{} SSE 알림 전송 완료: subscriberId={}, notificationId={}",
                    LOG_PREFIX, subscriberId, notification.getId());
        } catch (IOException e) {
            log.error("{} SSE 알림 전송 실패: subscriberId={}, error={}",
                    LOG_PREFIX, subscriberId, e.getMessage());
            connections.remove(subscriberId);
        }
    }

    @Override
    public void sendSystemNotificationToAll(final String title, final String message) {
        log.info("{} 전체 시스템 알림 전송 시작: title={}, connectedUsers={}",
                LOG_PREFIX, title, connections.size());

        connections.entrySet().removeIf(entry -> {
            Integer userId = entry.getKey();
            SseEmitter emitter = entry.getValue();

            try {
                emitter.send(SseEmitter.event()
                        .id("system_" + System.currentTimeMillis())
                        .name("system")
                        .data(Map.of("title", title, "message", message))
                        .comment("System notification"));
                return false; // 연결 유지
            } catch (IOException e) {
                log.warn("{} 시스템 알림 전송 실패: userId={}, error={}",
                        LOG_PREFIX, userId, e.getMessage());
                return true; // 연결 제거
            }
        });

        log.info("{} 전체 시스템 알림 전송 완료", LOG_PREFIX);
    }

    @Override
    public void closeConnection(final Integer userId) {
        if (Objects.isNull(userId)) {
            log.warn("{} SSE 연결 종료 실패: userId가 null", LOG_PREFIX);
            return;
        }

        log.info("{} SSE 연결 종료: userId={}", LOG_PREFIX, userId);

        SseEmitter emitter = connections.remove(userId);
        if (Objects.nonNull(emitter)) {
            try {
                emitter.complete();
            } catch (Exception e) {
                log.warn("{} SSE 연결 종료 중 오류: userId={}, error={}",
                        LOG_PREFIX, userId, e.getMessage());
            }
        }
    }

    @Override
    public int getActiveConnectionCount() {
        return connections.size();
    }
}
