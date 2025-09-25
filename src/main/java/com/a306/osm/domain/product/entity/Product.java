package com.a306.osm.domain.product.entity;

import com.a306.osm.domain.deposit.entity.Deposit;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.global.constants.ProductCategory;
import com.a306.osm.global.constants.TradeType;
import com.a306.osm.global.entity.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * image_url은 배열 형태로 받지 말고, String 형태로 받아야 하나? String으로 받기로 했다. jpa의 create drop으로 설정했으니, entity class에서 table enum 속성값
 * 설정을 하면 되는건가?
 */

@Entity
@Table(name = "products")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Product extends BaseEntity {

    @Column(name = "name", length = 100, nullable = false)
    private String name;

    @Column(name = "text", length = 255, nullable = false)
    private String text;

    @ElementCollection
    @Column(name = "image_urls")
    private List<String> imageUrls;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private TradeType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private ProductCategory category;

    @Column(name = "price", columnDefinition = "MEDIUMINT", nullable = false)
    private int price;

    @Column(name = "bool_sold", nullable = false)
    private boolean boolSold;

    @Column(name = "bool_active", nullable = false)
    private boolean boolActive;

    @Column(name = "ad_tier_id", columnDefinition = "MEDIUMINT")
    private Integer adTierId;

    @Column(name = "from_date")
    private LocalDate fromDate;

    @Column(name = "to_date")
    private LocalDate toDate;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Deposit> deposits = new ArrayList<>();

    @Builder
    public Product(final String name, final String text, final List<String> imageUrls, final TradeType type,
                   final ProductCategory category, final int price, final User user, final Integer adTierId,
                   final LocalDate fromDate, final LocalDate toDate) {
        this.name = name;
        this.text = text;
        this.imageUrls = imageUrls;
        this.type = type;
        this.category = category;
        this.price = price;
        this.user = user;
        this.adTierId = adTierId;
        this.boolSold = false;
        this.boolActive = true;
        this.fromDate = fromDate;
        this.toDate = toDate;
    }

    public void updateProduct(final String name, final String text, final List<String> imageUrls,
                              final ProductCategory category, final int price, final Integer adTierId) {
        this.name = name;
        this.text = text;
        this.imageUrls = imageUrls;
        this.category = category;
        this.price = price;
        this.adTierId = adTierId;
    }

    public void updateDate(final LocalDate fromDate, final LocalDate toDate) {
        this.fromDate = fromDate;
        this.toDate = toDate;
    }

    public void markAsSold() {
        this.boolSold = true;
    }

    public void softDelete() {
        this.boolActive = false;
        this.deletedAt = LocalDateTime.now();
    }

    public boolean isOwner(final User user) {
        if (Objects.isNull(this.user) || Objects.isNull(user)) {
            return false;
        }
        return this.user.getId().equals(user.getId());
    }

    public boolean canBeModified() {
        return boolActive && !boolSold;
    }

    public boolean canBeDeleted() {
        return boolActive && !boolSold;
    }
}
