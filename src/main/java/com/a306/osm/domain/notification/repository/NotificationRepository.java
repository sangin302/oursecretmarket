package com.a306.osm.domain.notification.repository;

import com.a306.osm.domain.notification.entity.Notification;
import com.a306.osm.domain.notification.entity.NotificationType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NotificationRepository extends JpaRepository<Notification, Integer> {

    @Query(value = "SELECT * FROM notifications n " +
            "WHERE n.subscriber_id = :subscriberId " +
            "AND (:unreadOnly = false OR n.bool_read = false) " +
            "ORDER BY n.bool_read ASC, n.created_at DESC " +
            "LIMIT :size OFFSET :offset",
            nativeQuery = true)
    List<Notification> findBySubscriberIdWithPaging(@Param("subscriberId") Integer subscriberId,
                                                    @Param("unreadOnly") boolean unreadOnly,
                                                    @Param("offset") int offset,
                                                    @Param("size") int size);

    @Query("SELECT COUNT(n) FROM Notification n " +
            "WHERE n.subscriber.id = :subscriberId " +
            "AND (:unreadOnly = false OR n.boolRead = false)")
    long countBySubscriberIdAndReadStatus(@Param("subscriberId") Integer subscriberId,
                                          @Param("unreadOnly") boolean unreadOnly);

    long countBySubscriber_IdAndBoolReadFalse(Integer subscriberId);

    @Query("SELECT n FROM Notification n " +
            "JOIN FETCH n.publisher p " +
            "JOIN FETCH n.subscriber s " +
            "LEFT JOIN FETCH n.product pr " +
            "WHERE n.id = :notificationId")
    Optional<Notification> findByIdWithDetails(@Param("notificationId") Integer notificationId);

    @Query("SELECT n FROM Notification n " +
            "JOIN FETCH n.publisher p " +
            "JOIN FETCH n.subscriber s " +
            "LEFT JOIN FETCH n.product pr " +
            "WHERE n.subscriber.id = :subscriberId " +
            "AND (:unreadOnly = false OR n.boolRead = false) " +
            "ORDER BY n.boolRead ASC, n.createdAt DESC")
    List<Notification> findBySubscriberIdWithFetchJoin(@Param("subscriberId") Integer subscriberId,
                                                       @Param("unreadOnly") boolean unreadOnly);

    @Query("SELECT n FROM Notification n " +
            "WHERE n.subscriber.id = :subscriberId " +
            "AND n.type = :type " +
            "ORDER BY n.createdAt DESC")
    List<Notification> findBySubscriberIdAndType(@Param("subscriberId") Integer subscriberId,
                                                 @Param("type") NotificationType type);

    @Query("SELECT n FROM Notification n " +
            "WHERE n.product.id = :productId " +
            "ORDER BY n.createdAt DESC")
    List<Notification> findByProductId(@Param("productId") Integer productId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Notification n SET n.boolRead = true, n.readAt = :readAt " +
            "WHERE n.subscriber.id = :subscriberId " +
            "AND n.boolRead = false")
    int markAllAsReadBySubscriberId(@Param("subscriberId") Integer subscriberId,
                                    @Param("readAt") LocalDateTime readAt);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Notification n SET n.boolRead = true, n.readAt = :readAt " +
            "WHERE n.id IN :notificationIds " +
            "AND n.subscriber.id = :subscriberId")
    int markAsReadByIds(@Param("notificationIds") List<Integer> notificationIds,
                        @Param("subscriberId") Integer subscriberId,
                        @Param("readAt") LocalDateTime readAt);

    @Query("SELECT n FROM Notification n " +
            "WHERE n.subscriber.id = :subscriberId " +
            "AND n.createdAt BETWEEN :startDate AND :endDate " +
            "ORDER BY n.createdAt DESC")
    List<Notification> findBySubscriberIdAndDateRange(@Param("subscriberId") Integer subscriberId,
                                                      @Param("startDate") LocalDateTime startDate,
                                                      @Param("endDate") LocalDateTime endDate);

    @Query("SELECT n FROM Notification n " +
            "WHERE n.subscriber.id = :subscriberId " +
            "AND LOWER(n.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "ORDER BY n.createdAt DESC")
    List<Notification> findBySubscriberIdAndTitleContaining(@Param("subscriberId") Integer subscriberId,
                                                            @Param("keyword") String keyword);

    @Query("SELECT n.type, COUNT(n) FROM Notification n " +
            "WHERE n.subscriber.id = :subscriberId " +
            "GROUP BY n.type")
    List<Object[]> countNotificationsByTypeForUser(@Param("subscriberId") Integer subscriberId);

    @Query("SELECT DATE(n.createdAt), COUNT(n) FROM Notification n " +
            "WHERE n.createdAt BETWEEN :startDate AND :endDate " +
            "GROUP BY DATE(n.createdAt) " +
            "ORDER BY DATE(n.createdAt)")
    List<Object[]> countNotificationsByDate(@Param("startDate") LocalDateTime startDate,
                                            @Param("endDate") LocalDateTime endDate);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM Notification n " +
            "WHERE n.boolRead = true " +
            "AND n.readAt < :beforeDate")
    int deleteOldReadNotifications(@Param("beforeDate") LocalDateTime beforeDate);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM Notification n " +
            "WHERE n.subscriber.id = :subscriberId " +
            "AND n.createdAt < :beforeDate")
    int deleteOldNotificationsByUser(@Param("subscriberId") Integer subscriberId,
                                     @Param("beforeDate") LocalDateTime beforeDate);

    boolean existsByIdAndSubscriber_Id(Integer notificationId, Integer subscriberId);

    @Query("SELECT COUNT(n) > 0 FROM Notification n " +
            "WHERE n.publisher.id = :publisherId " +
            "AND n.subscriber.id = :subscriberId " +
            "AND n.type = :type " +
            "AND (:productId IS NULL OR n.product.id = :productId) " +
            "AND n.createdAt > :afterDate")
    boolean existsSimilarRecentNotification(@Param("publisherId") Integer publisherId,
                                            @Param("subscriberId") Integer subscriberId,
                                            @Param("type") NotificationType type,
                                            @Param("productId") Integer productId,
                                            @Param("afterDate") LocalDateTime afterDate);

    @Query("SELECT COUNT(n) FROM Notification n " +
            "WHERE n.publisher.id = :publisherId " +
            "AND n.createdAt >= :fromDate")
    long countByPublisherIdAndCreatedAtAfter(@Param("publisherId") Integer publisherId,
                                             @Param("fromDate") LocalDateTime fromDate);

    @Query("SELECT COUNT(n) FROM Notification n " +
            "WHERE n.subscriber.id = :subscriberId " +
            "AND n.type = :type " +
            "AND n.createdAt >= :fromDate")
    long countBySubscriberIdAndTypeAndCreatedAtAfter(@Param("subscriberId") Integer subscriberId,
                                                     @Param("type") NotificationType type,
                                                     @Param("fromDate") LocalDateTime fromDate);
}
