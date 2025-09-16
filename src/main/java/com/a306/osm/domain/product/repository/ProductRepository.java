package com.a306.osm.domain.product.repository;

import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.product.entity.ProductCategory;
import com.a306.osm.domain.product.entity.ProductType;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Integer> {

    Optional<Product> findByIdAndBoolActiveTrue(Integer id);

    @Query("SELECT p FROM Product p WHERE p.boolActive = true " +
           "AND (:type IS NULL OR p.type = :type) " +
           "AND (:category IS NULL OR p.category = :category) " +
           "AND (:boolSold IS NULL OR p.boolSold = :boolSold) " +
           "ORDER BY " +
           "CASE WHEN :sortBy = 'CREATED_AT' AND :orderBy = 'DESC' THEN p.createdAt END DESC, " +
           "CASE WHEN :sortBy = 'CREATED_AT' AND :orderBy = 'ASC' THEN p.createdAt END ASC, " +
           "CASE WHEN :sortBy = 'PRICE' AND :orderBy = 'DESC' THEN p.price END DESC, " +
           "CASE WHEN :sortBy = 'PRICE' AND :orderBy = 'ASC' THEN p.price END ASC, " +
           "CASE WHEN :sortBy = 'AD_TIER' THEN p.adTierId END DESC NULLS LAST, " +
           "p.createdAt DESC")
    Page<Product> findProductsWithFilters(
            @Param("type") ProductType type,
            @Param("category") ProductCategory category,
            @Param("boolSold") Boolean boolSold,
            @Param("sortBy") String sortBy,
            @Param("orderBy") String orderBy,
            Pageable pageable
    );

    @Query("SELECT p FROM Product p WHERE p.boolActive = true " +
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
            @Param("keyword") String keyword,
            @Param("type") ProductType type,
            @Param("category") ProductCategory category,
            @Param("priceMin") Integer priceMin,
            @Param("priceMax") Integer priceMax,
            Pageable pageable
    );

    @Query("SELECT p FROM Product p WHERE p.userId = :userId AND p.boolActive = true " +
           "ORDER BY p.createdAt DESC")
    Page<Product> findByUserIdAndBoolActiveTrue(@Param("userId") Integer userId, Pageable pageable);
}
