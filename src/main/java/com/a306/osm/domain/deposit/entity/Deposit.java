package com.a306.osm.domain.deposit.entity;

import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.global.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "deposits")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Deposit extends BaseEntity {

    @Column(name = "price", columnDefinition = "INT", nullable = false)
    private int price;

    @Column(name = "bool_processed", nullable = false)
    private boolean boolProcessed;

    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Builder
    public Deposit(final Product product, final User user, final int price) {
        this.product = product;
        this.user = user;
        this.price = price;
        this.boolProcessed = false;
    }

    public void processDeposit() {
        this.boolProcessed = true;
        this.processedAt = LocalDateTime.now();
    }
}
