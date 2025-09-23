package com.a306.osm.domain.advertisement.entity;

import com.a306.osm.domain.advertisement.converter.AdTierConverter;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.global.constants.AdTier;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;

@Entity
@Table(name = "advertisements")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Advertisement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", columnDefinition = "MEDIUMINT")
    private Integer id;

    @Column(name = "price", columnDefinition = "MEDIUMINT", nullable = false)
    private int price;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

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

    @PrePersist
    protected void onCreate() {
        this.price = this.product.getPrice();
        if (Objects.isNull(this.createdAt)) {
            this.createdAt = LocalDateTime.now();
        }
        this.expiredAt = this.createdAt.plusWeeks(1);   // 기본 만료 일시: 생성 일시 + 1주일
    }
}
