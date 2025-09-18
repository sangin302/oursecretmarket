package com.a306.osm.domain.trade.repository;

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

/**
 * TradeHistory 엔티티에 대한 데이터 접근을 처리하는 리포지토리입니다.
 */
@Repository
public interface TradeHistoryRepository extends JpaRepository<TradeHistory, Integer> {

    /**
     * 특정 사용자의 거래 내역을 필터(거래 유형, 기간)를 적용하여 페이지네이션과 함께 조회합니다.
     *
     * @param userId    사용자 ID
     * @param type      거래 유형 (NULL일 경우 전체)
     * @param startDate 조회 시작일 (NULL일 경우 무시)
     * @param endDate   조회 종료일 (NULL일 경우 무시)
     * @param pageable  페이지네이션 정보
     * @return 필터링된 거래 내역 페이지
     */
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

    /**
     * 특정 사용자의 주어진 기간 동안의 총 수입(price > 0)을 계산합니다.
     *
     * @param userId    사용자 ID
     * @param startDate 조회 시작일
     * @param endDate   조회 종료일
     * @param type      거래 유형
     * @return 총 수입액
     */
    @Query("SELECT COALESCE(SUM(th.price), 0) FROM TradeHistory th " +
            "WHERE th.user.id = :userId AND th.price > 0 " +
            "AND (:startDate IS NULL OR th.createdAt >= :startDate) " +
            "AND (:endDate IS NULL OR th.createdAt <= :endDate) " +
            "AND (:type IS NULL OR th.tradeType = :type)")
    int getTotalIncomeByPeriod(@Param("userId") int userId,
                               @Param("startDate") LocalDateTime startDate,
                               @Param("endDate") LocalDateTime endDate,
                               @Param("type") TradeType type);

    /**
     * 특정 사용자의 주어진 기간 동안의 총 지출(price < 0)을 계산합니다.
     *
     * @param userId    사용자 ID
     * @param startDate 조회 시작일
     * @param endDate   조회 종료일
     * @param type      거래 유형
     * @return 총 지출액
     */
    @Query("SELECT COALESCE(SUM(th.price), 0) FROM TradeHistory th " +
            "WHERE th.user.id = :userId AND th.price < 0 " +
            "AND (:startDate IS NULL OR th.createdAt >= :startDate) " +
            "AND (:endDate IS NULL OR th.createdAt <= :endDate) " +
            "AND (:type IS NULL OR th.tradeType = :type)")
    int getTotalExpenseByPeriod(@Param("userId") int userId,
                                @Param("startDate") LocalDateTime startDate,
                                @Param("endDate") LocalDateTime endDate,
                                @Param("type") TradeType type);

    /**
     * 특정 사용자의 주어진 기간 동안의 총 거래 횟수를 계산합니다.
     *
     * @param userId    사용자 ID
     * @param startDate 조회 시작일
     * @param endDate   조회 종료일
     * @param type      거래 유형
     * @return 총 거래 횟수
     */
    @Query("SELECT COUNT(th) FROM TradeHistory th " +
            "WHERE th.user.id = :userId " +
            "AND (:startDate IS NULL OR th.createdAt >= :startDate) " +
            "AND (:endDate IS NULL OR th.createdAt <= :endDate) " +
            "AND (:type IS NULL OR th.tradeType = :type)")
    long getTransactionCountByPeriod(@Param("userId") int userId,
                                     @Param("startDate") LocalDateTime startDate,
                                     @Param("endDate") LocalDateTime endDate,
                                     @Param("type") TradeType type);


    /**
     * 주어진 기간과 거래 유형에 해당하는 거래의 총 횟수를 계산합니다.
     *
     * @param type      거래 유형
     * @param startDate 조회 시작일
     * @param endDate   조회 종료일
     * @return 총 거래 횟수
     */
    @Query("SELECT COUNT(th) FROM TradeHistory th " +
            "WHERE th.tradeType = :type " +
            "AND th.createdAt >= :startDate " +
            "AND th.createdAt <= :endDate")
    long countByTradeTypeAndDateRange(@Param("type") TradeType type,
                                      @Param("startDate") LocalDateTime startDate,
                                      @Param("endDate") LocalDateTime endDate);

    /**
     * (판매 내역 조회용) 특정 사용자의 판매 내역(ITEM 타입, price > 0)을 페이지네이션과 함께 조회합니다.
     *
     * @param userId   사용자 ID
     * @param pageable 페이지네이션 정보
     * @return 판매 내역 페이지
     */
    @Query("SELECT th FROM TradeHistory th " +
            "WHERE th.user.id = :userId AND th.price > 0 AND th.tradeType = 'ITEM' " +
            "ORDER BY th.createdAt DESC")
    Page<TradeHistory> findSalesHistoryByUserId(@Param("userId") int userId, Pageable pageable);

    /**
     * (구매 내역 조회용) 특정 사용자의 구매 내역(ITEM 타입, price < 0)을 페이지네이션과 함께 조회합니다.
     *
     * @param userId   사용자 ID
     * @param pageable 페이지네이션 정보
     * @return 구매 내역 페이지
     */
    @Query("SELECT th FROM TradeHistory th " +
            "WHERE th.user.id = :userId AND th.price < 0 AND th.tradeType = 'ITEM' " +
            "ORDER BY th.createdAt DESC")
    Page<TradeHistory> findPurchasesHistoryByUserId(@Param("userId") int userId, Pageable pageable);

    /**
     * (거래 통계용) 특정 사용자의 주어진 기간 동안의 전체 거래 수를 조회합니다.
     *
     * @param userId    사용자 ID
     * @param startDate 조회 시작일
     * @param endDate   조회 종료일
     * @return 전체 거래 수
     */
    @Query("SELECT COUNT(th) FROM TradeHistory th " +
            "WHERE th.user.id = :userId " +
            "AND (:startDate IS NULL OR th.createdAt >= :startDate) " +
            "AND (:endDate IS NULL OR th.createdAt <= :endDate)")
    long countTotalTradesByUserId(@Param("userId") int userId,
                                  @Param("startDate") LocalDateTime startDate,
                                  @Param("endDate") LocalDateTime endDate);

    /**
     * (거래 통계용) 특정 사용자의 주어진 기간 동안의 총 거래 금액(절대값의 합)을 조회합니다.
     *
     * @param userId    사용자 ID
     * @param startDate 조회 시작일
     * @param endDate   조회 종료일
     * @return 총 거래 금액
     */
    @Query("SELECT COALESCE(SUM(ABS(th.price)), 0) FROM TradeHistory th " +
            "WHERE th.user.id = :userId " +
            "AND (:startDate IS NULL OR th.createdAt >= :startDate) " +
            "AND (:endDate IS NULL OR th.createdAt <= :endDate)")
    long sumTotalVolumeByUserId(@Param("userId") int userId,
                                @Param("startDate") LocalDateTime startDate,
                                @Param("endDate") LocalDateTime endDate);

    /**
     * (거래 통계용) 특정 사용자의 거래 유형별 통계(거래 수, 거래액 합계)를 조회합니다.
     *
     * @param userId    사용자 ID
     * @param startDate 조회 시작일
     * @param endDate   조회 종료일
     * @return [거래 유형, 거래 수, 거래액 합계]를 담은 Object 배열 리스트
     */
    @Query("SELECT th.tradeType, COUNT(th), COALESCE(SUM(ABS(th.price)), 0) " +
            "FROM TradeHistory th " +
            "WHERE th.user.id = :userId " +
            "AND (:startDate IS NULL OR th.createdAt >= :startDate) " +
            "AND (:endDate IS NULL OR th.createdAt <= :endDate) " +
            "GROUP BY th.tradeType")
    List<Object[]> findTypeStatisticsByUserId(@Param("userId") int userId,
                                              @Param("startDate") LocalDateTime startDate,
                                              @Param("endDate") LocalDateTime endDate);

    /**
     * (거래 통계용) 특정 사용자의 일별 거래 통계(거래 수, 거래액 합계)를 조회합니다.
     *
     * @param userId    사용자 ID
     * @param startDate 조회 시작일
     * @param endDate   조회 종료일
     * @return [날짜, 거래 수, 거래액 합계]를 담은 Object 배열 리스트
     */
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

    /**
     * (거래 통계용) 특정 사용자의 카테고리별 거래 통계를 조회합니다. (현재는 거래 유형별로 그룹화)
     *
     * @param userId    사용자 ID
     * @param startDate 조회 시작일
     * @param endDate   조회 종료일
     * @return [거래 유형, 거래 수, 거래액 합계]를 담은 Object 배열 리스트
     */
    @Query("SELECT th.tradeType, COUNT(th), COALESCE(SUM(ABS(th.price)), 0) " +
            "FROM TradeHistory th " +
            "WHERE th.user.id = :userId " +
            "AND (:startDate IS NULL OR th.createdAt >= :startDate) " +
            "AND (:endDate IS NULL OR th.createdAt <= :endDate) " +
            "GROUP BY th.tradeType")
    List<Object[]> findCategoryStatisticsByUserId(@Param("userId") int userId,
                                                  @Param("startDate") LocalDateTime startDate,
                                                  @Param("endDate") LocalDateTime endDate);

    /**
     * (거래 통계용) 특정 사용자의 거래 가격대별 분포(거래 수)를 조회합니다.
     *
     * @param userId    사용자 ID
     * @param startDate 조회 시작일
     * @param endDate   조회 종료일
     * @return [가격 범위, 거래 수]를 담은 Object 배열 리스트
     */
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

    /**
     * (거래 통계용) 특정 사용자의 완료된 거래 수(판매 거래)를 조회하여 거래 완료율 계산에 사용합니다.
     *
     * @param userId    사용자 ID
     * @param startDate 조회 시작일
     * @param endDate   조회 종료일
     * @return 완료된 거래 수
     */
    @Query("SELECT COUNT(th) FROM TradeHistory th " +
            "WHERE th.user.id = :userId " +
            "AND th.price > 0 " +
            "AND (:startDate IS NULL OR th.createdAt >= :startDate) " +
            "AND (:endDate IS NULL OR th.createdAt <= :endDate)")
    long countCompletedTradesByUserId(@Param("userId") int userId,
                                      @Param("startDate") LocalDateTime startDate,
                                      @Param("endDate") LocalDateTime endDate);
}
