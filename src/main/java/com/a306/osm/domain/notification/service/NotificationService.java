package com.a306.osm.domain.notification.service;

import com.a306.osm.domain.notification.dto.request.NotificationListRequest;
import com.a306.osm.domain.notification.dto.response.NotificationListResponse;
import com.a306.osm.domain.notification.dto.response.NotificationMarkReadResponse;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.user.entity.User;

public interface NotificationService {

    /**
     * 사용자의 알림 목록을 조회합니다 (무한스크롤).
     *
     * @param request 알림 목록 조회 요청 DTO
     * @param user    현재 사용자
     * @return 알림 목록 응답 DTO
     */
    NotificationListResponse getNotifications(NotificationListRequest request, User user);

    /**
     * 알림을 읽음 처리합니다.
     *
     * @param notificationId 알림 ID
     * @param user           현재 사용자
     * @return 읽음 처리 응답 DTO
     */
    NotificationMarkReadResponse markNotificationAsRead(Integer notificationId, User user);

    /**
     * 모든 읽지 않은 알림을 읽음 처리합니다.
     *
     * @param user 현재 사용자
     * @return 처리된 알림 개수
     */
    int markAllNotificationsAsRead(User user);

    /**
     * 읽지 않은 알림 개수를 조회합니다.
     *
     * @param user 현재 사용자
     * @return 읽지 않은 알림 개수
     */
    int getUnreadNotificationCount(User user);

    /**
     * 댓글 알림을 생성합니다.
     *
     * @param publisher  알림 발행자
     * @param subscriber 알림 수신자
     * @param product    관련 상품
     * @param title      알림 제목
     */
    void createCommentNotification(User publisher, User subscriber, Product product, String title);

    /**
     * 거래 알림을 생성합니다.
     *
     * @param publisher  알림 발행자
     * @param subscriber 알림 수신자
     * @param product    관련 상품
     * @param title      알림 제목
     */
    void createTradeNotification(User publisher, User subscriber, Product product, String title);

    /**
     * 시스템 알림을 생성합니다.
     *
     * @param subscriber 알림 수신자
     * @param title      알림 제목
     * @param url        이동할 URL
     */
    void createSystemNotification(User subscriber, String title, String url);

    /**
     * 멘션 알림을 생성합니다.
     *
     * @param publisher  알림 발행자
     * @param subscriber 알림 수신자
     * @param product    관련 상품
     * @param title      알림 제목
     */
    void createMentionNotification(User publisher, User subscriber, Product product, String title);
}
