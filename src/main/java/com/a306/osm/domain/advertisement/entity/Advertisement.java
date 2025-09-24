package com.a306.osm.domain.advertisement.entity;

import com.a306.osm.domain.advertisement.converter.AdTierConverter;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.global.constants.AdTier;
import com.a306.osm.global.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@Table(name = "advertisements")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
public class Advertisement extends BaseEntity {

    @Column(name = "price", columnDefinition = "MEDIUMINT", nullable = false)
    private int price;

    @Column(name = "expired_at", nullable = false)
    private LocalDateTime expiredAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", columnDefinition = "INT", nullable = false)
    private Product product;

    @Convert(converter = AdTierConverter.class)
    @Column(name = "ad_tier_id", columnDefinition = "MEDIUMINT", nullable = false)
    private AdTier adTier;

    @Builder
    public Advertisement(final int price, final Product product, final AdTier adTier) {
        this.price = price;
        this.product = product;
        this.adTier = adTier;
    }

    public void updateAd(AdTier adTier) {
        this.adTier = adTier;
        this.expiredAt = LocalDateTime.now().plusWeeks(1);
    }

    @PrePersist
    protected void onCreate() {
        this.price = this.product.getPrice();
        this.expiredAt = LocalDateTime.now().plusWeeks(1);
    }
}