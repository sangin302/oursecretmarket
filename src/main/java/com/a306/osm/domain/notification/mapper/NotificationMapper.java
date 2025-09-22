package com.a306.osm.domain.notification.mapper;

import com.a306.osm.domain.notification.dto.response.NotificationListResponse;
import com.a306.osm.domain.notification.dto.response.NotificationMarkReadResponse;
import com.a306.osm.domain.notification.dto.response.NotificationResponse;
import com.a306.osm.domain.notification.entity.Notification;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.user.entity.User;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.springframework.util.CollectionUtils;

// @formatter:off
/**
 * Notification 도메인의 Entity와 DTO 간 변환을 담당하는 MapStruct 매퍼
 *
 * @Mapping 어노테이션 사용 정책:
 * - 단순 Entity ↔ DTO 변환: @Mapping으로 명시적 매핑
 * - 복잡한 로직 (권한 계산, null 처리): default method 사용
 * - 헬퍼 메서드: private default method 사용
 */
// @formatter:on
@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface NotificationMapper {

    @Mapping(target = "notificationId", source = "id")
    @Mapping(target = "title", source = "title")
    @Mapping(target = "type", expression = "java(notification.getType().name())")
    @Mapping(target = "boolRead", source = "boolRead")
    @Mapping(target = "readAt", source = "readAt")
    @Mapping(target = "url", source = "url")
    @Mapping(target = "publisher", expression = "java(mapPublisherInfo(notification.getPublisher()))")
    @Mapping(target = "product", expression = "java(mapProductInfo(notification.getProduct()))")
    @Mapping(target = "createdAt", source = "createdAt")
    NotificationResponse toNotificationResponse(Notification notification);

    @Mapping(target = "notifications", expression = "java(mapNotificationResponses(notifications))")
    @Mapping(target = "pagination", expression = "java(mapPaginationInfo(notifications, page, size, totalCount))")
    @Mapping(target = "unreadCount", source = "unreadCount")
    NotificationListResponse toNotificationListResponse(List<Notification> notifications,
                                                        int page, int size, long totalCount, int unreadCount);

    @Mapping(target = "notificationId", source = "id")
    @Mapping(target = "success", constant = "true")
    @Mapping(target = "readAt", source = "readAt")
    NotificationMarkReadResponse toNotificationMarkReadResponse(Notification notification);

    default NotificationResponse.PublisherInfo mapPublisherInfo(final User publisher) {
        if (Objects.isNull(publisher)) {
            return new NotificationResponse.PublisherInfo(null, "알 수 없음");
        }
        return new NotificationResponse.PublisherInfo(
                publisher.getId(),
                publisher.getNickname()
        );
    }

    default NotificationResponse.ProductInfo mapProductInfo(final Product product) {
        if (Objects.isNull(product)) {
            return null;
        }
        return new NotificationResponse.ProductInfo(
                product.getId(),
                product.getName(),
                getThumbnailImage(product.getImageUrls())
        );
    }

    default List<NotificationResponse> mapNotificationResponses(final List<Notification> notifications) {
        return notifications.stream()
                .map(this::toNotificationResponse)
                .collect(Collectors.toList());
    }

    default NotificationListResponse.PaginationInfo mapPaginationInfo(final List<Notification> notifications,
                                                                      final int page, final int size,
                                                                      final long totalCount) {
        int totalPages = (int) Math.ceil((double) totalCount / size);
        return new NotificationListResponse.PaginationInfo(
                page,
                size,
                notifications.size(),
                totalCount,
                totalPages,
                page < totalPages,
                page > 1
        );
    }

    private String getThumbnailImage(final List<String> imageUrls) {
        if (CollectionUtils.isEmpty(imageUrls)) {
            return null;
        }
        return imageUrls.getFirst();
    }
}
