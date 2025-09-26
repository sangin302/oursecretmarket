package com.a306.osm.domain.product.repository;

import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.global.constants.ProductCategory;
import com.a306.osm.global.constants.TradeType;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Integer> {

    Optional<Product> findByIdAndBoolActiveTrue(Integer id);

    @Query("SELECT p FROM Product p WHERE p.boolActive = true AND p.user.school.id = :schoolId " +
            "AND (:type IS NULL OR p.type = :type) " +
            "AND (:category IS NULL OR p.category = :category) " +
            "AND (:boolSold IS NULL OR p.boolSold = :boolSold) " +
            "ORDER BY " +
            "CASE WHEN :sortBy = 'CREATED_AT' AND :order = 'DESC' THEN p.createdAt END DESC, " +
            "CASE WHEN :sortBy = 'CREATED_AT' AND :order = 'ASC' THEN p.createdAt END ASC, " +
            "CASE WHEN :sortBy = 'PRICE' AND :order = 'DESC' THEN p.price END DESC, " +
            "CASE WHEN :sortBy = 'PRICE' AND :order = 'ASC' THEN p.price END ASC, " +
            "CASE WHEN :sortBy = 'AD_TIER' THEN p.adTierId END DESC NULLS LAST, " +
            "p.createdAt DESC")
    Page<Product> findProductsWithFilters(
            @Param("schoolId") Integer schoolId,
            @Param("type") TradeType type,
            @Param("category") ProductCategory category,
            @Param("boolSold") Boolean boolSold,
            @Param("sortBy") String sortBy,
            @Param("order") String order,
            Pageable pageable
    );

    @Query("SELECT p FROM Product p WHERE p.boolActive = true AND p.user.id = :userId " +
            "AND (:type IS NULL OR p.type = :type) " +
            "AND (:category IS NULL OR p.category = :category) " +
            "AND (:boolSold IS NULL OR p.boolSold = :boolSold) " +
            "ORDER BY " +
            "CASE WHEN :sortBy = 'CREATED_AT' AND :order = 'DESC' THEN p.createdAt END DESC, " +
            "CASE WHEN :sortBy = 'CREATED_AT' AND :order = 'ASC' THEN p.createdAt END ASC, " +
            "CASE WHEN :sortBy = 'PRICE' AND :order = 'DESC' THEN p.price END DESC, " +
            "CASE WHEN :sortBy = 'PRICE' AND :order = 'ASC' THEN p.price END ASC, " +
            "p.createdAt DESC")
    Page<Product> findMyProductsWithFilters(
            @Param("userId") Integer userId,
            @Param("type") TradeType type,
            @Param("category") ProductCategory category,
            @Param("boolSold") Boolean boolSold,
            @Param("sortBy") String sortBy,
            @Param("order") String order,
            Pageable pageable
    );

    @Query("SELECT p FROM Product p WHERE p.boolActive = true AND p.user.school.id = :schoolId " +
            "AND (LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "     OR LOWER(p.text) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
            "AND (:type IS NULL OR p.type = :type) " +
            "AND (:category IS NULL OR p.category = :category) " +
            "AND (:priceMin IS NULL OR p.price >= :priceMin) " +
            "AND (:priceMax IS NULL OR p.price <= :priceMax) " +
            "ORDER BY " +
            "CASE WHEN p.adTierId IS NOT NULL THEN p.adTierId END ASC, " +
            "p.createdAt DESC")
    Page<Product> searchProducts(
            @Param("schoolId") Integer schoolId,
            @Param("keyword") String keyword,
            @Param("type") TradeType type,
            @Param("category") ProductCategory category,
            @Param("priceMin") Integer priceMin,
            @Param("priceMax") Integer priceMax,
            Pageable pageable
    );

    Page<Product> findByUser_IdAndBoolActiveTrue(Integer userId, Pageable pageable);

    @Query("""
            SELECT DISTINCT p FROM Product p
            JOIN FETCH p.user u
            JOIN FETCH u.school s
            WHERE p.id != :productId
            AND p.boolActive = true
            AND p.boolSold = false
            AND u.school.id = :schoolId
            AND p.type = :type
            ORDER BY p.createdAt DESC
            """)
    List<Product> findSimilarProductsBySchool(
            @Param("productId") Integer productId,
            @Param("schoolId") Integer schoolId,
            @Param("type") TradeType type,
            Pageable pageable
    );

    @Query("SELECT p FROM Product p JOIN FETCH p.user WHERE p.id = :productId AND p.boolActive = true")
    Optional<Product> findActiveProductById(@Param("productId") Integer productId);

    @Query("SELECT p FROM Product p WHERE p.type = com.a306.osm.global.constants.TradeType.MANITO AND p.boolActive = true AND p.toDate < :today")
    List<Product> findExpiredManitos(@Param("today") LocalDate today);
}
