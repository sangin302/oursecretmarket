package com.a306.osm.domain.tax.repository;

import com.a306.osm.domain.tax.entity.Tax;
import com.a306.osm.domain.user.entity.User;
import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TaxRepository extends JpaRepository<Tax, Integer> {

    @Query("SELECT t FROM Tax t WHERE t.user = :user " +
            "AND (:fromDate IS NULL OR t.createdAt >= :fromDate) " +
            "AND (:toDate IS NULL OR t.createdAt <= :toDate)")
    Page<Tax> findByUserWithFilter(
            @Param("user") User user,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate,
            Pageable pageable
    );
}
