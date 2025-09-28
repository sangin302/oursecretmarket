package com.a306.osm.domain.advertisement.repository;

import com.a306.osm.domain.advertisement.entity.Advertisement;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.global.constants.TradeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AdvertisementRepository extends JpaRepository<Advertisement, Integer> {

    @Query("SELECT a FROM Advertisement a " +
            "JOIN FETCH a.product p " +
            "JOIN FETCH p.user u " +
            "WHERE p.type = :type " +
            "AND a.expiredAt > :now " +
            "AND p.boolActive = true " +
            "AND p.boolSold = false " +
            "AND u.school.id = :schoolId")
    List<Advertisement> findActiveAdvertisementsByProductType(@Param("type") TradeType type,
                                                              @Param("now") LocalDateTime now,
                                                              @Param("schoolId") Integer schoolId);

    Optional<Advertisement> findByProduct(Product product);
}