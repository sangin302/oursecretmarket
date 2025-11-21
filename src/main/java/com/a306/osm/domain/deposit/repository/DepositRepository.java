package com.a306.osm.domain.deposit.repository;

import com.a306.osm.domain.deposit.entity.Deposit;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DepositRepository extends JpaRepository<Deposit, Integer> {

    @Query("SELECT d FROM Deposit d WHERE d.product.id = :productId AND d.boolProcessed = false ORDER BY d.createdAt DESC")
    Page<Deposit> findActiveDepositsByProductId(@Param("productId") int productId, Pageable pageable);

    @Query("SELECT COUNT(d) > 0 FROM Deposit d WHERE d.product.id = :productId AND d.boolProcessed = false")
    boolean existsActiveDepositsByProductId(@Param("productId") int productId);

    @Query("SELECT COALESCE(SUM(d.price), 0) FROM Deposit d WHERE d.product.id = :productId AND d.boolProcessed = false")
    int getTotalPriceByProductId(@Param("productId") int productId);

    // 메서드 이름 기반 -> 자동 JPQL 생성 (d.user.id, d.product.id 자동으로 변환됨)
    boolean existsByUser_IdAndProduct_IdAndBoolProcessedFalse(Integer userId, Integer productId);

    Optional<Deposit> findByIdAndBoolProcessedFalse(Integer id);

    Page<Deposit> findByUser_IdAndBoolProcessedFalse(Integer userId, Pageable pageable);

    @Query("SELECT COUNT(d) FROM Deposit d WHERE d.product.id = :productId AND d.boolProcessed = false")
    long countActiveDepositsByProductId(@Param("productId") int productId);

    @Query("SELECT d FROM Deposit d WHERE d.product.id = :productId AND d.boolProcessed = true ORDER BY d.processedAt DESC")
    List<Deposit> findByProductIdAndBoolProcessedTrue(@Param("productId") int productId);

    @Query("SELECT d FROM Deposit d WHERE d.product.id = :productId AND d.boolProcessed = false AND d.id != :excludeDepositId")
    List<Deposit> findRemainingDepositsByProductId(@Param("productId") Integer productId, @Param("excludeDepositId") Integer excludeDepositId);
}
