package com.a306.osm.domain.comment.repository;

import com.a306.osm.domain.comment.entity.Comment;
import com.a306.osm.domain.user.entity.User;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CommentRepository extends JpaRepository<Comment, Integer> {

    @Query("SELECT c FROM Comment c " +
            "WHERE c.product.id = :productId " +
            "ORDER BY c.groupNo ASC, c.groupOrder ASC")
    List<Comment> findByProductIdOrderByGroupStructure(@Param("productId") Integer productId);

    @Query("SELECT c FROM Comment c " +
            "WHERE c.product.id = :productId " +
            "ORDER BY c.groupNo ASC, c.groupOrder ASC")
    Page<Comment> findByProductId(@Param("productId") Integer productId, Pageable pageable);

    long countByProductId(Integer productId);

    @Query("SELECT c FROM Comment c " +
            "JOIN FETCH c.user u " +
            "JOIN FETCH c.product p " +
            "WHERE c.id = :commentId")
    Optional<Comment> findByIdWithUserAndProduct(@Param("commentId") Integer commentId);

    @Query("SELECT c FROM Comment c " +
            "JOIN FETCH c.user u " +
            "JOIN FETCH c.product p " +
            "WHERE c.product.id = :productId " +
            "ORDER BY c.groupNo ASC, c.groupOrder ASC")
    List<Comment> findByProductIdWithFetchJoin(@Param("productId") Integer productId);

    boolean existsByIdAndUser_Id(Integer commentId, Integer userId);

    @Query("SELECT c FROM Comment c " +
            "WHERE c.groupNo = :groupNo " +
            "AND c.groupOrder > :groupOrder " +
            "ORDER BY c.groupOrder ASC")
    List<Comment> findCommentsAfterGroupOrder(@Param("groupNo") Integer groupNo,
                                              @Param("groupOrder") Integer groupOrder);

    @Modifying
    @Query("UPDATE Comment c SET c.groupOrder = c.groupOrder + 1 " +
            "WHERE c.groupNo = :groupNo AND c.groupOrder > :groupOrder")
    int incrementGroupOrderAfter(@Param("groupNo") Integer groupNo,
                                 @Param("groupOrder") Integer groupOrder);

    @Modifying
    @Query("UPDATE Comment c SET c.groupOrder = c.groupOrder + 1 " +
            "WHERE c.groupNo = :groupNo AND c.groupOrder >= :groupOrder")
    int incrementGroupOrderFrom(@Param("groupNo") Integer groupNo,
                                @Param("groupOrder") Integer groupOrder);

    @Query("SELECT COALESCE(MAX(c.groupOrder), -1) + 1 FROM Comment c " +
            "WHERE c.groupNo = :groupNo")
    Integer findNextGroupOrder(@Param("groupNo") Integer groupNo);

    @Query("SELECT COALESCE(MAX(c.depth), 0) FROM Comment c " +
            "WHERE c.groupNo = :groupNo")
    Integer findMaxDepthInGroup(@Param("groupNo") Integer groupNo);

    @Query("SELECT COUNT(c) > 0 FROM Comment c " +
            "WHERE c.groupNo = :groupNo AND c.depth >= :maxDepth")
    boolean hasReachedMaxDepth(@Param("groupNo") Integer groupNo,
                               @Param("maxDepth") Integer maxDepth);

    @Query("SELECT COUNT(c) > 0 FROM Comment c " +
            "WHERE c.groupNo = :groupNo AND c.groupOrder >= :maxOrder")
    boolean hasReachedMaxGroupOrder(@Param("groupNo") Integer groupNo,
                                    @Param("maxOrder") Integer maxOrder);

    long countByUser_Id(Integer userId);

    @Query("SELECT COUNT(c) FROM Comment c " +
            "WHERE c.createdAt BETWEEN :startDate AND :endDate")
    long countByDateRange(@Param("startDate") LocalDateTime startDate,
                          @Param("endDate") LocalDateTime endDate);

    @Query("SELECT c.product.id, COUNT(c) FROM Comment c " +
            "WHERE c.product.id IN :productIds " +
            "GROUP BY c.product.id")
    List<Object[]> countCommentsByProductIds(@Param("productIds") List<Integer> productIds);

    @Query("SELECT c FROM Comment c " +
            "WHERE c.groupNo = :groupNo " +
            "AND c.depth > :parentDepth " +
            "ORDER BY c.groupOrder ASC")
    List<Comment> findRepliesByGroupNoAndParentDepth(@Param("groupNo") Integer groupNo,
                                                     @Param("parentDepth") Integer parentDepth);

    long countByGroupNo(Integer groupNo);

    long countByUserAndCreatedAtAfter(User user, LocalDateTime createdAt);

    @Query("SELECT COALESCE(MAX(c.groupOrder), :parentGroupOrder) FROM Comment c " +
            "WHERE c.groupNo = :groupNo " +
            "AND c.depth = :targetDepth " +
            "AND c.groupOrder > :parentGroupOrder")
    Integer findMaxGroupOrderByDepth(@Param("groupNo") Integer groupNo,
                                     @Param("targetDepth") Integer targetDepth,
                                     @Param("parentGroupOrder") Integer parentGroupOrder);

    @Query("SELECT COALESCE(MAX(c.groupOrder), -1) FROM Comment c WHERE c.groupNo = :groupNo")
    Integer findMaxGroupOrderInGroup(@Param("groupNo") Integer groupNo);

    @Query("SELECT COALESCE(MAX(c.groupOrder), -1) FROM Comment c " +
            "WHERE c.groupNo = :groupNo " +
            "AND c.groupOrder >= :parentGroupOrder")
    Integer findMaxGroupOrderInParentThread(@Param("groupNo") Integer groupNo,
                                           @Param("parentGroupOrder") Integer parentGroupOrder);
}
