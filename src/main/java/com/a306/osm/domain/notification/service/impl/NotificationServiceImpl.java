package com.a306.osm.domain.notification.service.impl;

import com.a306.osm.domain.notification.dto.request.NotificationListRequest;
import com.a306.osm.domain.notification.dto.response.NotificationListResponse;
import com.a306.osm.domain.notification.dto.response.NotificationMarkReadResponse;
import com.a306.osm.domain.notification.entity.Notification;
import com.a306.osm.domain.notification.entity.NotificationType;
import com.a306.osm.domain.notification.mapper.NotificationMapper;
import com.a306.osm.domain.notification.repository.NotificationRepository;
import com.a306.osm.domain.notification.service.NotificationService;
import com.a306.osm.domain.notification.service.SseNotificationService;
import com.a306.osm.domain.notification.validator.NotificationValidator;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.user.entity.User;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class NotificationServiceImpl implements NotificationService {

    private static final String LOG_PREFIX = "[NotificationService] ";

    private final NotificationRepository notificationRepository;
    private final NotificationValidator notificationValidator;
    private final NotificationMapper notificationMapper;
    private final SseNotificationService sseNotificationService;

    @Override
    public NotificationListResponse getNotifications(final NotificationListRequest request, final User user) {
        log.info("{} 알림 목록 조회 시작: userId={}, page={}, size={}, unreadOnly={}",
                LOG_PREFIX, user.getId(), request.page(), request.size(), request.unreadOnly());

        notificationValidator.validateNotificationListRequest(request, user);

        List<Notification> notifications = notificationRepository.findBySubscriberIdWithPaging(
                user.getId(), request.unreadOnly(), request.getOffset(), request.getLimit());

        long totalCount = notificationRepository.countBySubscriberIdAndReadStatus(
                user.getId(), request.unreadOnly());

        int unreadCount = (int) notificationRepository.countBySubscriber_IdAndBoolReadFalse(user.getId());

        log.debug("{} 알림 목록 조회 완료: userId={}, page={}, notificationCount={}, totalCount={}, unreadCount={}",
                LOG_PREFIX, user.getId(), request.page(), notifications.size(), totalCount, unreadCount);

        return notificationMapper.toNotificationListResponse(
                notifications, request.page(), request.size(), totalCount, unreadCount);
    }

    @Override
    @Transactional
    public NotificationMarkReadResponse markNotificationAsRead(final Integer notificationId, final User user) {
        log.info("{} 알림 읽음 처리 시작: notificationId={}, userId={}",
                LOG_PREFIX, notificationId, user.getId());

        Notification notification = notificationValidator.validateNotificationExists(notificationId);
        notificationValidator.validateNotificationOwnership(notification, user);
        notificationValidator.validateMarkAsReadable(notification);

        notification.markAsRead();

        log.info("{} 알림 읽음 처리 완료: notificationId={}", LOG_PREFIX, notificationId);
        return notificationMapper.toNotificationMarkReadResponse(notification);
    }

    @Override
    @Transactional
    public int markAllNotificationsAsRead(final User user) {
        log.info("{} 전체 알림 읽음 처리 시작: userId={}", LOG_PREFIX, user.getId());

        int updatedCount = notificationRepository.markAllAsReadBySubscriberId(
                user.getId(), LocalDateTime.now());

        log.info("{} 전체 알림 읽음 처리 완료: userId={}, updatedCount={}",
                LOG_PREFIX, user.getId(), updatedCount);

        return updatedCount;
    }

    @Override
    public int getUnreadNotificationCount(final User user) {
        log.debug("{} 읽지 않은 알림 개수 조회: userId={}", LOG_PREFIX, user.getId());

        return (int) notificationRepository.countBySubscriber_IdAndBoolReadFalse(user.getId());
    }

    @Override
    @Transactional
    public void createCommentNotification(final User publisher, final User subscriber,
                                          final Product product, final String title) {
        log.info("{} 댓글 알림 생성 시작: publisherId={}, subscriberId={}, productId={}",
                LOG_PREFIX, publisher.getId(), subscriber.getId(), product.getId());

        // 중복 알림 방지 체크
        if (isDuplicateNotification(publisher, subscriber, NotificationType.COMMENT, product)) {
            log.debug("{} 중복 댓글 알림 방지: productId={}", LOG_PREFIX, product.getId());
            return;
        }

        notificationValidator.validateNotificationCreation(
                title, publisher, subscriber, NotificationType.COMMENT, null);

        Notification notification = Notification.createCommentNotification(
                title, publisher, subscriber, product);

        Notification savedNotification = notificationRepository.save(notification);

        // SSE 실시간 알림 발송
        sseNotificationService.sendNotification(savedNotification);

        log.info("{} 댓글 알림 생성 완료: notificationId={}", LOG_PREFIX, savedNotification.getId());
    }

    @Override
    @Transactional
    public void createTradeNotification(final User publisher, final User subscriber,
                                        final Product product, final String title) {
        log.info("{} 거래 알림 생성 시작: publisherId={}, subscriberId={}, productId={}",
                LOG_PREFIX, publisher.getId(), subscriber.getId(), product.getId());

        notificationValidator.validateNotificationCreation(
                title, publisher, subscriber, NotificationType.TRADE, null);

        Notification notification = Notification.createTradeNotification(
                title, publisher, subscriber, product);

        Notification savedNotification = notificationRepository.save(notification);

        // SSE 실시간 알림 발송
        sseNotificationService.sendNotification(savedNotification);

        log.info("{} 거래 알림 생성 완료: notificationId={}", LOG_PREFIX, savedNotification.getId());
    }

    @Override
    @Transactional
    public void createSystemNotification(final User subscriber, final String title, final String url) {
        log.info("{} 시스템 알림 생성 시작: subscriberId={}, title={}",
                LOG_PREFIX, subscriber.getId(), title);

        notificationValidator.validateNotificationCreation(
                title, subscriber, subscriber, NotificationType.SYSTEM, url);

        Notification notification = Notification.createSystemNotification(title, subscriber, url);

        Notification savedNotification = notificationRepository.save(notification);

        // SSE 실시간 알림 발송
        sseNotificationService.sendNotification(savedNotification);

        log.info("{} 시스템 알림 생성 완료: notificationId={}", LOG_PREFIX, savedNotification.getId());
    }

    @Override
    @Transactional
    public void createMentionNotification(final User publisher, final User subscriber,
                                          final Product product, final String title) {
        log.info("{} 멘션 알림 생성 시작: publisherId={}, subscriberId={}, productId={}",
                LOG_PREFIX, publisher.getId(), subscriber.getId(), product.getId());

        // 중복 알림 방지 체크
        if (isDuplicateNotification(publisher, subscriber, NotificationType.MENTION, product)) {
            log.debug("{} 중복 멘션 알림 방지: productId={}", LOG_PREFIX, product.getId());
            return;
        }

        notificationValidator.validateNotificationCreation(
                title, publisher, subscriber, NotificationType.MENTION, null);

        Notification notification = Notification.createMentionNotification(
                title, publisher, subscriber, product);

        Notification savedNotification = notificationRepository.save(notification);

        // SSE 실시간 알림 발송
        sseNotificationService.sendNotification(savedNotification);

        log.info("{} 멘션 알림 생성 완료: notificationId={}", LOG_PREFIX, savedNotification.getId());
    }

    private boolean isDuplicateNotification(final User publisher, final User subscriber,
                                            final NotificationType type, final Product product) {
        LocalDateTime recentTime = LocalDateTime.now().minusMinutes(5); // 5분 내 중복 방지

        return notificationRepository.existsSimilarRecentNotification(
                publisher.getId(), subscriber.getId(), type,
                Objects.nonNull(product) ? product.getId() : null, recentTime);
    }
}
