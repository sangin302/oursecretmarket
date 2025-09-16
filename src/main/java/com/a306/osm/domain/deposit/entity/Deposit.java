package com.a306.osm.domain.deposit.entity;

import com.a306.osm.global.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

    @Column(name = "product_id", columnDefinition = "MEDIUMINT", nullable = false)
    private Integer productId;

    @Column(name = "user_id", columnDefinition = "MEDIUMINT", nullable = false)
    private Integer userId;

    @Column(name = "price", columnDefinition = "INT", nullable = false)
    private int price;

    @Column(name = "bool_processed", nullable = false)
    private boolean boolProcessed;

    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    @Builder
    public Deposit(final Integer productId, final Integer userId, final int price) {
        this.productId = productId;
        this.userId = userId;
        this.price = price;
        this.boolProcessed = false;
    }

    public void processDeposit() {
        this.boolProcessed = true;
        this.processedAt = LocalDateTime.now();
    }
}