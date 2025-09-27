package com.a306.osm.domain.notification.entity;

import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.global.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.util.StringUtils;

@Entity
@Table(name = "notifications")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Notification extends BaseEntity {

    @Column(name = "title", length = 50, nullable = false)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private NotificationType type;

    @Column(name = "bool_read", nullable = false)
    private boolean boolRead;

    @Column(name = "read_at")
    private LocalDateTime readAt;

    @Column(name = "url", length = 255)
    private String url;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "publisher_id", nullable = false)
    private User publisher;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subscriber_id", nullable = false)
    private User subscriber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;

    @Builder
    public Notification(final String title, final NotificationType type, final String url,
                        final User publisher, final User subscriber, final Product product) {
        this.title = title;
        this.type = type;
        this.url = url;
        this.publisher = publisher;
        this.subscriber = subscriber;
        this.product = product;
        this.boolRead = false;
    }

    public void markAsRead() {
        if (!this.boolRead) {
            this.boolRead = true;
            this.readAt = LocalDateTime.now();
        }
    }

    public boolean isOwner(final User user) {
        if (Objects.isNull(this.subscriber) || Objects.isNull(user)) {
            return false;
        }

        Integer subscriberId = this.subscriber.getId();
        Integer userId = user.getId();

        if (Objects.isNull(subscriberId) || Objects.isNull(userId)) {
            return false;
        }

        return subscriberId.equals(userId);
    }

    public boolean canRead(final User user) {
        return isOwner(user) && !boolRead;
    }

    public boolean isUnread() {
        return !this.boolRead;
    }

    // 팩토리 메서드들
    public static Notification createCommentNotification(final String title, final User publisher,
                                                         final User subscriber, final Product product) {
        validateNotificationCreation(title, publisher, subscriber);

        String type = product.getType().toString().toLowerCase();

        return Notification.builder()
                .title(title)
                .type(NotificationType.COMMENT)
                .publisher(publisher)
                .subscriber(subscriber)
                .product(product)
                .url("/products/" + type + "/" + product.getId())
                .build();
    }

    public static Notification createTradeNotification(final String title, final User publisher,
                                                       final User subscriber, final Product product) {
        validateNotificationCreation(title, publisher, subscriber);

        String url;
        if (title != null && title.contains("예치금")) {
            String type = product.getType().toString().toLowerCase();
            url = "/products/" + type + "/" + product.getId();
        } else {
            url = "/trades";
        }

        return Notification.builder()
                .title(title)
                .type(NotificationType.TRADE)
                .publisher(publisher)
                .subscriber(subscriber)
                .product(product)
                .url(url)
                .build();
    }

    public static Notification createMentionNotification(final String title, final User publisher,
                                                         final User subscriber, final Product product) {
        validateNotificationCreation(title, publisher, subscriber);

        String type = product.getType().toString().toLowerCase();

        return Notification.builder()
                .title(title)
                .type(NotificationType.MENTION)
                .publisher(publisher)
                .subscriber(subscriber)
                .product(product)
                .url("/products/" + type + "/" + product.getId())
                .build();
    }

    public static Notification createSystemNotification(final String title, final User subscriber,
                                                        final String url) {
        if (!StringUtils.hasText(title)) {
            throw new IllegalArgumentException("알림 제목은 필수입니다.");
        }
        if (Objects.isNull(subscriber)) {
            throw new IllegalArgumentException("알림 수신자는 필수입니다.");
        }

        return Notification.builder()
                .title(title)
                .type(NotificationType.SYSTEM)
                .publisher(subscriber) // 시스템 알림의 경우 publisher를 subscriber와 동일하게 설정
                .subscriber(subscriber)
                .url(url)
                .build();
    }

    private static void validateNotificationCreation(final String title, final User publisher,
                                                     final User subscriber) {
        if (!StringUtils.hasText(title)) {
            throw new IllegalArgumentException("알림 제목은 필수입니다.");
        }
        if (Objects.isNull(publisher)) {
            throw new IllegalArgumentException("알림 발행자는 필수입니다.");
        }
        if (Objects.isNull(subscriber)) {
            throw new IllegalArgumentException("알림 수신자는 필수입니다.");
        }
    }
}
