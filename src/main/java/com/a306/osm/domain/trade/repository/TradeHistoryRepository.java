package com.a306.osm.domain.trade.repository;

import com.a306.osm.domain.trade.entity.TradeHistory;
import com.a306.osm.domain.trade.entity.TradeType;
import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TradeHistoryRepository extends JpaRepository<TradeHistory, Long> {

    @Query("SELECT th FROM TradeHistory th WHERE th.userId = :userId " +
           "AND (:type IS NULL OR th.tradeType = :type) " +
           "AND (:startDate IS NULL OR th.createdAt >= :startDate) " +
           "AND (:endDate IS NULL OR th.createdAt <= :endDate) " +
           "ORDER BY th.createdAt DESC")
    Page<TradeHistory> findByUserIdWithFilters(@Param("userId") int userId,
                                             @Param("type") TradeType type,
                                             @Param("startDate") LocalDateTime startDate,
                                             @Param("endDate") LocalDateTime endDate,
                                             Pageable pageable);

    @Query("SELECT COALESCE(SUM(th.price), 0) FROM TradeHistory th " +
           "WHERE th.userId = :userId AND th.price > 0 " +
           "AND (:startDate IS NULL OR th.createdAt >= :startDate) " +
           "AND (:endDate IS NULL OR th.createdAt <= :endDate) " +
           "AND (:type IS NULL OR th.tradeType = :type)")
    int getTotalIncomeByPeriod(@Param("userId") int userId,
                              @Param("startDate") LocalDateTime startDate,
                              @Param("endDate") LocalDateTime endDate,
                              @Param("type") TradeType type);

    @Query("SELECT COALESCE(SUM(th.price), 0) FROM TradeHistory th " +
           "WHERE th.userId = :userId AND th.price < 0 " +
           "AND (:startDate IS NULL OR th.createdAt >= :startDate) " +
           "AND (:endDate IS NULL OR th.createdAt <= :endDate) " +
           "AND (:type IS NULL OR th.tradeType = :type)")
    int getTotalExpenseByPeriod(@Param("userId") int userId,
                               @Param("startDate") LocalDateTime startDate,
                               @Param("endDate") LocalDateTime endDate,
                               @Param("type") TradeType type);

    @Query("SELECT COUNT(th) FROM TradeHistory th " +
           "WHERE th.userId = :userId " +
           "AND (:startDate IS NULL OR th.createdAt >= :startDate) " +
           "AND (:endDate IS NULL OR th.createdAt <= :endDate) " +
           "AND (:type IS NULL OR th.tradeType = :type)")
    long getTransactionCountByPeriod(@Param("userId") int userId,
                                   @Param("startDate") LocalDateTime startDate,
                                   @Param("endDate") LocalDateTime endDate,
                                   @Param("type") TradeType type);

    @Query("SELECT th FROM TradeHistory th " +
           "WHERE th.productId = :productId " +
           "ORDER BY th.createdAt DESC")
    Page<TradeHistory> findByProductId(@Param("productId") int productId, Pageable pageable);

    @Query("SELECT th FROM TradeHistory th " +
           "WHERE th.depositId = :depositId " +
           "ORDER BY th.createdAt DESC")
    Page<TradeHistory> findByDepositId(@Param("depositId") int depositId, Pageable pageable);

    @Query("SELECT COUNT(th) FROM TradeHistory th " +
           "WHERE th.tradeType = :type " +
           "AND th.createdAt >= :startDate " +
           "AND th.createdAt <= :endDate")
    long countByTradeTypeAndDateRange(@Param("type") TradeType type,
                                    @Param("startDate") LocalDateTime startDate,
                                    @Param("endDate") LocalDateTime endDate);
}