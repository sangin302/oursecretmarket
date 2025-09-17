package com.a306.osm.domain.trade.entity;

import com.a306.osm.domain.user.entity.User;
import com.a306.osm.global.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "trade_histories")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TradeHistory extends BaseEntity {

    @Column(name = "price", columnDefinition = "MEDIUMINT", nullable = false)
    private int price;

    @Enumerated(EnumType.STRING)
    @Column(name = "enum", nullable = false)
    private TradeType tradeType;

    @Column(name = "product_id", columnDefinition = "MEDIUMINT")
    private Integer productId;

    @Column(name = "deposit_id", columnDefinition = "MEDIUMINT")
    private Integer depositId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Builder
    public TradeHistory(final int price, final TradeType tradeType, final User user,
                        final Integer productId, final Integer depositId) {
        this.price = price;
        this.tradeType = tradeType;
        this.user = user;
        this.productId = productId;
        this.depositId = depositId;
    }

    public boolean isIncome() {
        return price > 0;
    }

    public boolean isExpense() {
        return price < 0;
    }

    public int getAbsoluteAmount() {
        return Math.abs(price);
    }
}
