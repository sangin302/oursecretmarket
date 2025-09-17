package com.a306.osm.domain.trade.repository;

import com.a306.osm.domain.deposit.entity.Deposit;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.trade.entity.TradeHistory;
import com.a306.osm.domain.trade.entity.TradeType;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TradeHistoryRepository extends JpaRepository<TradeHistory, Integer> {

    @Query("SELECT th FROM TradeHistory th WHERE th.user.id = :userId " +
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
           "WHERE th.user.id = :userId AND th.price > 0 " +
           "AND (:startDate IS NULL OR th.createdAt >= :startDate) " +
           "AND (:endDate IS NULL OR th.createdAt <= :endDate) " +
           "AND (:type IS NULL OR th.tradeType = :type)")
    int getTotalIncomeByPeriod(@Param("userId") int userId,
                              @Param("startDate") LocalDateTime startDate,
                              @Param("endDate") LocalDateTime endDate,
                              @Param("type") TradeType type);

    @Query("SELECT COALESCE(SUM(th.price), 0) FROM TradeHistory th " +
           "WHERE th.user.id = :userId AND th.price < 0 " +
           "AND (:startDate IS NULL OR th.createdAt >= :startDate) " +
           "AND (:endDate IS NULL OR th.createdAt <= :endDate) " +
           "AND (:type IS NULL OR th.tradeType = :type)")
    int getTotalExpenseByPeriod(@Param("userId") int userId,
                               @Param("startDate") LocalDateTime startDate,
                               @Param("endDate") LocalDateTime endDate,
                               @Param("type") TradeType type);

    @Query("SELECT COUNT(th) FROM TradeHistory th " +
           "WHERE th.user.id = :userId " +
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

    // 판매 내역 조회를 위한 쿼리 (Product와 Deposit 조인)
    @Query("SELECT p FROM Product p " +
           "JOIN TradeHistory th ON p.id = th.productId " +
           "WHERE p.user.id = :userId AND th.price > 0 " +
           "ORDER BY th.createdAt DESC")
    Page<Product> findSalesProductsByUserId(@Param("userId") int userId, Pageable pageable);

    // 구매 내역 조회를 위한 쿼리 (Deposit 기준)
    @Query("SELECT d FROM Deposit d " +
           "WHERE d.user.id = :userId AND d.boolProcessed = true " +
           "ORDER BY d.processedAt DESC")
    Page<Deposit> findPurchasesByUserId(@Param("userId") int userId, Pageable pageable);

    // 거래 통계를 위한 전체 거래 수 조회
    @Query("SELECT COUNT(th) FROM TradeHistory th " +
           "WHERE th.user.id = :userId " +
           "AND (:startDate IS NULL OR th.createdAt >= :startDate) " +
           "AND (:endDate IS NULL OR th.createdAt <= :endDate)")
    long countTotalTradesByUserId(@Param("userId") int userId,
                                @Param("startDate") LocalDateTime startDate,
                                @Param("endDate") LocalDateTime endDate);

    // 거래 통계를 위한 총 거래 금액 조회
    @Query("SELECT COALESCE(SUM(ABS(th.price)), 0) FROM TradeHistory th " +
           "WHERE th.user.id = :userId " +
           "AND (:startDate IS NULL OR th.createdAt >= :startDate) " +
           "AND (:endDate IS NULL OR th.createdAt <= :endDate)")
    long sumTotalVolumeByUserId(@Param("userId") int userId,
                              @Param("startDate") LocalDateTime startDate,
                              @Param("endDate") LocalDateTime endDate);

    // 타입별 통계 조회
    @Query("SELECT th.tradeType, COUNT(th), COALESCE(SUM(ABS(th.price)), 0) " +
           "FROM TradeHistory th " +
           "WHERE th.user.id = :userId " +
           "AND (:startDate IS NULL OR th.createdAt >= :startDate) " +
           "AND (:endDate IS NULL OR th.createdAt <= :endDate) " +
           "GROUP BY th.tradeType")
    List<Object[]> findTypeStatisticsByUserId(@Param("userId") int userId,
                                            @Param("startDate") LocalDateTime startDate,
                                            @Param("endDate") LocalDateTime endDate);

    // 날짜별 거래 통계 조회
    @Query("SELECT DATE(th.createdAt), COUNT(th), COALESCE(SUM(ABS(th.price)), 0) " +
           "FROM TradeHistory th " +
           "WHERE th.user.id = :userId " +
           "AND (:startDate IS NULL OR th.createdAt >= :startDate) " +
           "AND (:endDate IS NULL OR th.createdAt <= :endDate) " +
           "GROUP BY DATE(th.createdAt) " +
           "ORDER BY DATE(th.createdAt)")
    List<Object[]> findTimelineStatisticsByUserId(@Param("userId") int userId,
                                                @Param("startDate") LocalDateTime startDate,
                                                @Param("endDate") LocalDateTime endDate);

    // 카테고리별 거래 통계 조회 (상품 카테고리 기준)
    @Query("SELECT p.category, COUNT(th), COALESCE(SUM(ABS(th.price)), 0) " +
           "FROM TradeHistory th " +
           "JOIN Product p ON th.productId = p.id " +
           "WHERE th.user.id = :userId " +
           "AND (:startDate IS NULL OR th.createdAt >= :startDate) " +
           "AND (:endDate IS NULL OR th.createdAt <= :endDate) " +
           "GROUP BY p.category")
    List<Object[]> findCategoryStatisticsByUserId(@Param("userId") int userId,
                                                @Param("startDate") LocalDateTime startDate,
                                                @Param("endDate") LocalDateTime endDate);

    // 가격 범위별 거래 분포 조회
    @Query("SELECT " +
           "  CASE " +
           "    WHEN ABS(th.price) BETWEEN 0 AND 10000 THEN '0-10000' " +
           "    WHEN ABS(th.price) BETWEEN 10001 AND 20000 THEN '10001-20000' " +
           "    WHEN ABS(th.price) BETWEEN 20001 AND 50000 THEN '20001-50000' " +
           "    WHEN ABS(th.price) BETWEEN 50001 AND 100000 THEN '50001-100000' " +
           "    ELSE '100001+' " +
           "  END as priceRange, " +
           "  COUNT(th) " +
           "FROM TradeHistory th " +
           "WHERE th.user.id = :userId " +
           "AND (:startDate IS NULL OR th.createdAt >= :startDate) " +
           "AND (:endDate IS NULL OR th.createdAt <= :endDate) " +
           "GROUP BY " +
           "  CASE " +
           "    WHEN ABS(th.price) BETWEEN 0 AND 10000 THEN '0-10000' " +
           "    WHEN ABS(th.price) BETWEEN 10001 AND 20000 THEN '10001-20000' " +
           "    WHEN ABS(th.price) BETWEEN 20001 AND 50000 THEN '20001-50000' " +
           "    WHEN ABS(th.price) BETWEEN 50001 AND 100000 THEN '50001-100000' " +
           "    ELSE '100001+' " +
           "  END")
    List<Object[]> findPriceDistributionByUserId(@Param("userId") int userId,
                                                @Param("startDate") LocalDateTime startDate,
                                                @Param("endDate") LocalDateTime endDate);

    // 거래 완료율 계산을 위한 처리된 예치금 수 조회
    @Query("SELECT COUNT(d) FROM Deposit d " +
           "JOIN TradeHistory th ON d.id = th.depositId " +
           "WHERE th.user.id = :userId " +
           "AND d.boolProcessed = true " +
           "AND (:startDate IS NULL OR th.createdAt >= :startDate) " +
           "AND (:endDate IS NULL OR th.createdAt <= :endDate)")
    long countCompletedTradesByUserId(@Param("userId") int userId,
                                    @Param("startDate") LocalDateTime startDate,
                                    @Param("endDate") LocalDateTime endDate);
}
