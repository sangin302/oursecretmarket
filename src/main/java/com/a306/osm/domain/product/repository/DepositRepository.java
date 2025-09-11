package com.a306.osm.domain.product.repository;

import com.a306.osm.domain.product.entity.Deposit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DepositRepository extends JpaRepository<Deposit, Long> {

    @Query("SELECT d FROM Deposit d WHERE d.productId = :productId AND d.boolActive = true ORDER BY d.createdAt DESC")
    Page<Deposit> findActiveDepositsByProductId(@Param("productId") int productId, Pageable pageable);

    @Query("SELECT COUNT(d) > 0 FROM Deposit d WHERE d.productId = :productId AND d.boolActive = true")
    boolean existsActiveDepositsByProductId(@Param("productId") int productId);

    @Query("SELECT COALESCE(SUM(d.amount), 0) FROM Deposit d WHERE d.productId = :productId AND d.boolActive = true")
    int getTotalAmountByProductId(@Param("productId") int productId);
}