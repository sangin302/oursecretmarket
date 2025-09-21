package com.a306.osm.domain.trade.entity;

import com.a306.osm.domain.user.entity.User;
import com.a306.osm.global.constants.TradeType;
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "title", length = 100, nullable = false)
    private String title;

    @Column(name = "ssal", nullable = false)
    private int ssal;

    @Enumerated(EnumType.STRING)
    @Column(name = "trade_type", nullable = false)
    private TradeType tradeType;

    @Builder
    public TradeHistory(final User user, final String title, final int ssal, final TradeType tradeType) {
        this.user = user;
        this.title = title;
        this.ssal = ssal;
        this.tradeType = tradeType;
    }

    public boolean isIncome() {
        return ssal > 0;
    }

    public boolean isExpense() {
        return ssal < 0;
    }

    public int getAbsoluteAmount() {
        return Math.abs(ssal);
    }
}
