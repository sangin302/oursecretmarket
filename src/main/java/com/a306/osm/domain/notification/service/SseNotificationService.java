package com.a306.osm.domain.notification.service;

import com.a306.osm.domain.notification.entity.Notification;
import com.a306.osm.domain.user.entity.User;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface SseNotificationService {

    /**
     * SSE 연결을 생성합니다.
     *
     * @param user 연결할 사용자
     * @return SseEmitter
     */
    SseEmitter createConnection(User user);

    /**
     * 특정 사용자에게 알림을 전송합니다.
     *
     * @param notification 전송할 알림
     */
    void sendNotification(Notification notification);

    /**
     * 모든 연결된 사용자에게 시스템 알림을 전송합니다.
     *
     * @param title   알림 제목
     * @param message 알림 메시지
     */
    void sendSystemNotificationToAll(String title, String message);

    /**
     * 사용자의 SSE 연결을 종료합니다.
     *
     * @param userId 사용자 ID
     */
    void closeConnection(Integer userId);

    /**
     * 현재 활성 SSE 연결 수를 반환합니다.
     *
     * @return 활성 연결 수
     */
    int getActiveConnectionCount();
}
