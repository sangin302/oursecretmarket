package com.a306.osm.domain.product.entity;

import com.a306.osm.global.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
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
    private int productId;

    @Column(name = "user_id", columnDefinition = "MEDIUMINT", nullable = false)
    private int userId;

    @Column(name = "amount", columnDefinition = "MEDIUMINT", nullable = false)
    private int amount;

    @Column(name = "bool_active", nullable = false)
    private boolean boolActive;

    @Builder
    public Deposit(final int productId, final int userId, final int amount) {
        this.productId = productId;
        this.userId = userId;
        this.amount = amount;
        this.boolActive = true;
    }
}