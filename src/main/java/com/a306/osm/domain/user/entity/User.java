package com.a306.osm.domain.user.entity;

import com.a306.osm.domain.deposit.entity.Deposit;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.school.entity.School;
import com.a306.osm.domain.tax.entity.Tax;
import com.a306.osm.domain.tax.entity.TaxBracket;
import com.a306.osm.domain.trade.entity.TradeHistory;
import com.a306.osm.global.annotation.ExcludeFromLogging;
import com.a306.osm.global.annotation.Sensitive;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.entity.BaseEntity;
import com.a306.osm.global.exception.BusinessException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends BaseEntity {

    @Column(name = "uuid", columnDefinition = "BINARY(16)", nullable = false, unique = true)
    private UUID uuid;

    @Column(name = "name", length = 50, nullable = false)
    private String name;

    @Email
    @Column(name = "email", length = 100, nullable = false, unique = true)
    private String email;

    @Column(name = "nickname", length = 30, nullable = false, unique = true)
    private String nickname;

    @Sensitive
    @Column(name = "password", length = 64)
    private String password;

    @Column(name = "grade", columnDefinition = "TINYINT", nullable = false)
    private int grade;

    @Column(name = "class", length = 10, nullable = false)
    private String className;

    @ExcludeFromLogging
    @Column(name = "image_url", length = 255)
    private String imageUrl;

    @Column(name = "ssal", nullable = false)
    private int ssal;

    @Column(name = "accumulated_ssal", nullable = false)
    private int accumulatedSsal;

    @Enumerated(EnumType.STRING)
    @Column(name = "provider")
    private Provider provider;

    @Column(name = "provider_id")
    private String providerId;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "bool_blocked", nullable = false)
    private boolean boolBlocked;

    @Column(name = "block_started_at")
    private LocalDateTime blockStartedAt;

    @Column(name = "block_expired_at")
    private LocalDateTime blockExpiredAt;

    @Column(name = "quiz_streak", columnDefinition = "SMALLINT", nullable = false)
    private int quizStreak;

    @Column(name = "bool_active", nullable = false)
    private boolean boolActive;

    @Column(name = "accumulated_tax", nullable = false)
    private int accumulatedTax;

    @Enumerated(EnumType.STRING)
    @Column(name = "tax_bracket", nullable = false)
    private TaxBracket taxBracket;

    @Column(name = "monthly_quiz_income", nullable = false)
    private int monthlyQuizIncome;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "school_id")
    private School school;

    @OneToMany(mappedBy = "user", cascade = {
            CascadeType.PERSIST,
            CascadeType.MERGE,
            CascadeType.DETACH,
            CascadeType.REFRESH})
    private List<TradeHistory> tradeHistories = new ArrayList<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Product> products = new ArrayList<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Deposit> deposits = new ArrayList<>();

    @OneToMany(mappedBy = "user", cascade = {
            CascadeType.PERSIST,
            CascadeType.MERGE,
            CascadeType.DETACH,
            CascadeType.REFRESH}
    )
    private List<Tax> taxes = new ArrayList<>();

    @Builder
    public User(final UUID uuid, final String name, final String email, final String nickname, final String password,
                final int grade, final String className, final String imageUrl, final int ssal,
                final int accumulatedSsal, final Provider provider, final String providerId, final boolean boolBlocked,
                final int quizStreak, final boolean boolActive, final School school) {
        this.uuid = uuid;
        this.name = name;
        this.email = email;
        this.nickname = nickname;
        this.password = password;
        this.grade = grade;
        this.className = className;
        this.imageUrl = imageUrl;
        this.ssal = ssal;
        this.accumulatedSsal = accumulatedSsal;
        this.provider = provider;
        this.providerId = providerId;
        this.boolBlocked = boolBlocked;
        this.quizStreak = quizStreak;
        this.boolActive = boolActive;
        this.school = school;
        this.taxBracket = TaxBracket.BRACKET_1;
        this.monthlyQuizIncome = 0;
    }

    public void deductSsal(final int amount) {
        if (amount <= 0) {
            throw new BusinessException(ErrorCode.INVALID_TRADE_PRICE);
        }
        if (this.ssal < amount) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_SSAL);
        }
        this.ssal -= amount;
    }

    public void addSsal(final int amount) {
        if (amount <= 0) {
            throw new BusinessException(ErrorCode.INVALID_TRADE_PRICE);
        }
        this.ssal += amount;
    }

    public void updateAccumulatedSsal(final int amount) {
        if (amount > 0) {
            this.accumulatedSsal += amount;
        }
    }

    public void increaseAccumulatedTax(final int amount) {
        this.accumulatedTax += amount;
        if (!Objects.isNull(this.school)) {
            this.school.increaseTotalTax(amount);
        }
    }

    public boolean hasSufficientSsal(final int amount) {
        return this.ssal >= amount;
    }

    public void updateQuizStreak(final boolean hasYesterdayRecord) {
        if (hasYesterdayRecord) {
            this.quizStreak += 1;
        } else {
            this.quizStreak = 1; // 오늘 첫 퀴즈이므로 1로 설정
        }
    }

    public void updateOAuthInfo(final Provider provider, final String providerId) {
        this.provider = provider;
        this.providerId = providerId;
    }

    public void updateTaxBracket(TaxBracket taxBracket) {
        this.taxBracket = taxBracket;
    }

    public void addMonthlyQuizIncome(int income) {
        this.monthlyQuizIncome += income;
    }

    public void resetMonthlyQuizIncome() {
        this.monthlyQuizIncome = 0;
    }
}
