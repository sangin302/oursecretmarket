package com.a306.osm.domain.product.entity;

import com.a306.osm.global.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "products")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Product extends BaseEntity {

    @Column(name = "name", length = 100, nullable = false)
    private String name;

    @Column(name = "text", length = 255, nullable = false)
    private String text;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "image_url")
    private List<String> imageUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private ProductType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private ProductCategory category;

    @Column(name = "price", columnDefinition = "MEDIUMINT", nullable = false)
    private int price;

    @Column(name = "bool_sold", nullable = false)
    private boolean boolSold;

    @Column(name = "user_id", columnDefinition = "MEDIUMINT", nullable = false)
    private int userId;

    @Column(name = "bool_active", nullable = false)
    private boolean boolActive;

    @Column(name = "ad_tier_id", columnDefinition = "TINYINT")
    private Integer adTierId;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Builder
    public Product(final String name, final String text, final List<String> imageUrl, final ProductType type,
                   final ProductCategory category, final int price, final int userId, final Integer adTierId) {
        this.name = name;
        this.text = text;
        this.imageUrl = imageUrl;
        this.type = type;
        this.category = category;
        this.price = price;
        this.userId = userId;
        this.adTierId = adTierId;
        this.boolSold = false;
        this.boolActive = true;
    }

    public void updateProduct(final String name, final String text, final List<String> imageUrl,
                              final ProductCategory category, final int price, final Integer adTierId) {
        this.name = name;
        this.text = text;
        this.imageUrl = imageUrl;
        this.category = category;
        this.price = price;
        this.adTierId = adTierId;
    }

    public void markAsSold() {
        this.boolSold = true;
    }

    public void softDelete() {
        this.boolActive = false;
        this.deletedAt = LocalDateTime.now();
    }

    public boolean isOwner(final int userId) {
        return this.userId == userId;
    }

    public boolean canBeModified() {
        return boolActive && !boolSold;
    }

    public boolean canBeDeleted() {
        return boolActive && !boolSold;
    }
}