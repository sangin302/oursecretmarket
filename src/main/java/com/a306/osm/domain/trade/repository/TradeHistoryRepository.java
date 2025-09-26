package com.a306.osm.domain.trade.repository;

import com.a306.osm.domain.trade.entity.TradeHistory;
import com.a306.osm.global.constants.TradeType;
import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface TradeHistoryRepository extends JpaRepository<TradeHistory, Integer> {

    @Query("""
                   SELECT t FROM TradeHistory t
                   WHERE t.user.id = :userId
                   AND (:tradeType IS NULL OR t.tradeType = :tradeType)
                   AND (:fromDate IS NULL OR t.createdAt >= :fromDate)
                   AND (:toDate IS NULL OR t.createdAt <= :toDate)
                   ORDER BY t.createdAt DESC
            """)
    Page<TradeHistory> findTrades(
            Integer userId,
            TradeType tradeType,
            LocalDateTime fromDate,
            LocalDateTime toDate,
            Pageable pageable
    );
}