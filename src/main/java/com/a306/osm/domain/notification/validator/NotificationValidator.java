package com.a306.osm.domain.notification.validator;

import com.a306.osm.domain.notification.dto.request.NotificationListRequest;
import com.a306.osm.domain.notification.entity.Notification;
import com.a306.osm.domain.notification.entity.NotificationType;
import com.a306.osm.domain.notification.repository.NotificationRepository;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.domain.user.repository.UserRepository;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationValidator {

    private static final String LOG_PREFIX = "[NotificationValidator] ";

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public Notification validateNotificationExists(final Integer notificationId) {
        log.debug("{} 알림 존재 확인: notificationId={}", LOG_PREFIX, notificationId);
        return notificationRepository.findById(notificationId)
                .orElseThrow(() -> {
                    log.warn("{} 알림을 찾을 수 없음: notificationId={}", LOG_PREFIX, notificationId);
                    return new BusinessException(ErrorCode.NOTIFICATION_NOT_FOUND);
                });
    }

    public void validateNotificationOwnership(final Notification notification, final User currentUser) {
        if (Objects.isNull(currentUser)) {
            log.warn("{} 사용자 정보가 null", LOG_PREFIX);
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        log.debug("{} 알림 소유자 권한 검증: notificationId={}, userId={}",
                LOG_PREFIX, notification.getId(), currentUser.getId());

        if (!notification.isOwner(currentUser)) {
            log.warn("{} 알림 접근 권한 없음: notificationId={}, userId={}",
                    LOG_PREFIX, notification.getId(), currentUser.getId());
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        log.debug("{} 알림 소유자 권한 검증 완료", LOG_PREFIX);
    }

    public void validateMarkAsReadable(final Notification notification) {
        log.debug("{} 읽음 처리 가능 여부 검증: notificationId={}, boolRead={}",
                LOG_PREFIX, notification.getId(), notification.isBoolRead());

        if (notification.isBoolRead()) {
            log.warn("{} 이미 읽은 알림: notificationId={}", LOG_PREFIX, notification.getId());
            throw new BusinessException(ErrorCode.NOTIFICATION_ALREADY_READ);
        }
        log.debug("{} 읽음 처리 가능 검증 완료", LOG_PREFIX);
    }

    public void validatePaginationParams(final Integer page, final Integer size) {
        log.debug("{} 페이지네이션 파라미터 검증: page={}, size={}", LOG_PREFIX, page, size);

        if (page < 1) {
            log.warn("{} 잘못된 페이지 값: page={}", LOG_PREFIX, page);
            throw new BusinessException(ErrorCode.PAGE_TOO_SMALL);
        }

        if (size <= 0) {
            log.warn("{} 잘못된 크기 값: size={}", LOG_PREFIX, size);
            throw new BusinessException(ErrorCode.SIZE_TOO_SMALL);
        }

        if (size > 100) {
            log.warn("{} 크기 값이 최대치 초과: size={}", LOG_PREFIX, size);
            throw new BusinessException(ErrorCode.SIZE_TOO_LARGE);
        }
        log.debug("{} 페이지네이션 파라미터 검증 완료", LOG_PREFIX);
    }

    public void validateNotificationTitle(final String title) {
        log.debug("{} 알림 제목 검증 시작: title length={}",
                LOG_PREFIX, title != null ? title.length() : 0);

        if (!StringUtils.hasText(title)) {
            log.warn("{} 알림 제목이 비어있음", LOG_PREFIX);
            throw new BusinessException(ErrorCode.NOTIFICATION_TITLE_REQUIRED);
        }

        if (title.trim().length() > 50) {
            log.warn("{} 알림 제목이 너무 김: length={}", LOG_PREFIX, title.length());
            throw new BusinessException(ErrorCode.NOTIFICATION_TITLE_TOO_LONG);
        }

        log.debug("{} 알림 제목 검증 완료", LOG_PREFIX);
    }

    public User validateUserExists(final Integer userId) {
        log.debug("{} 사용자 존재 확인: userId={}", LOG_PREFIX, userId);
        return userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.warn("{} 사용자를 찾을 수 없음: userId={}", LOG_PREFIX, userId);
                    return new BusinessException(ErrorCode.USER_NOT_FOUND);
                });
    }

    public void validateNotificationUrl(final String url) {
        log.debug("{} 알림 URL 검증 시작: url={}", LOG_PREFIX, url);

        // URL은 선택사항이므로 null/empty는 허용
        if (!StringUtils.hasText(url)) {
            log.debug("{} URL이 비어있음: 검증 생략", LOG_PREFIX);
            return;
        }

        if (url.length() > 255) {
            log.warn("{} URL이 너무 김: length={}", LOG_PREFIX, url.length());
            throw new BusinessException(ErrorCode.NOTIFICATION_URL_TOO_LONG);
        }

        log.debug("{} 알림 URL 검증 완료", LOG_PREFIX);
    }

    public void validateNotificationCreation(final String title, final User publisher,
                                             final User subscriber, final NotificationType type,
                                             final String url) {
        log.debug("{} 알림 생성 종합 검증 시작: type={}", LOG_PREFIX, type);

        validateNotificationTitle(title);
        validateNotificationUrl(url);

        if (Objects.isNull(publisher)) {
            log.warn("{} 알림 발행자가 null", LOG_PREFIX);
            throw new BusinessException(ErrorCode.NOTIFICATION_PUBLISHER_REQUIRED);
        }

        if (Objects.isNull(subscriber)) {
            log.warn("{} 알림 수신자가 null", LOG_PREFIX);
            throw new BusinessException(ErrorCode.NOTIFICATION_SUBSCRIBER_REQUIRED);
        }

        if (Objects.isNull(type)) {
            log.warn("{} 알림 타입이 null", LOG_PREFIX);
            throw new BusinessException(ErrorCode.NOTIFICATION_TYPE_REQUIRED);
        }

        // 자기 자신에게 알림 방지 (시스템 알림 제외)
        if (!type.equals(NotificationType.SYSTEM) &&
                Objects.nonNull(publisher.getId()) && Objects.nonNull(subscriber.getId()) &&
                publisher.getId().equals(subscriber.getId())) {
            log.warn("{} 자기 자신에게 알림 시도: userId={}", LOG_PREFIX, publisher.getId());
            throw new BusinessException(ErrorCode.NOTIFICATION_SELF_NOT_ALLOWED);
        }

        log.debug("{} 알림 생성 종합 검증 완료", LOG_PREFIX);
    }

    public void validateNotificationListRequest(final NotificationListRequest request, final User user) {
        if (Objects.isNull(request)) {
            log.warn("{} 요청 정보가 null", LOG_PREFIX);
            throw new BusinessException(ErrorCode.BAD_REQUEST);
        }

        if (Objects.isNull(user)) {
            log.warn("{} 사용자 정보가 null", LOG_PREFIX);
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        log.debug("{} 알림 목록 조회 검증 시작: userId={}", LOG_PREFIX, user.getId());

        validatePaginationParams(request.page(), request.size());

        log.debug("{} 알림 목록 조회 검증 완료", LOG_PREFIX);
    }
}
