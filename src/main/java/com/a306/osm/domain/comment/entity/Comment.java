package com.a306.osm.domain.comment.entity;

import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.global.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "comments")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Comment extends BaseEntity {

    @Column(name = "content", length = 255, nullable = false)
    private String content;

    @Column(name = "group_no", columnDefinition = "MEDIUMINT", nullable = false)
    private Integer groupNo;

    @Column(name = "group_order", columnDefinition = "SMALLINT", nullable = false)
    private Integer groupOrder;

    @Column(name = "depth", columnDefinition = "SMALLINT", nullable = false)
    private Integer depth;

    @Column(name = "nickname", length = 30, nullable = false)
    private String nickname;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;

    @Builder
    public Comment(final String content, final Integer groupNo, final Integer groupOrder,
                   final Integer depth, final String nickname, final User user, final Product product) {
        this.content = content;
        this.groupNo = groupNo;
        this.groupOrder = groupOrder;
        this.depth = depth;
        this.nickname = nickname;
        this.user = user;
        this.product = product;
    }

    public static Comment createRootComment(final String content, final String nickname,
                                            final User user, final Product product) {
        validateContent(content);
        validateUser(user);
        validateProduct(product);

        return Comment.builder()
                .content(content.trim())
                .groupNo(0)  // 임시로 0으로 설정, save 후 ID로 업데이트됨
                .groupOrder(0)
                .depth(1)
                .nickname(nickname)
                .user(user)
                .product(product)
                .build();
    }

    public static Comment createReplyComment(final String content, final String nickname,
                                             final User user, final Product product,
                                             final Comment parentComment) {
        validateContent(content);
        validateUser(user);
        validateProduct(product);
        validateParentComment(parentComment);

        return Comment.builder()
                .content(content.trim())
                .groupNo(parentComment.getGroupNo())
                .groupOrder(parentComment.getGroupOrder() + 1)
                .depth(parentComment.getDepth() + 1)
                .nickname(nickname)
                .user(user)
                .product(product)
                .build();
    }

    public static Comment createReplyCommentWithGroupOrder(final String content, final String nickname,
                                                           final User user, final Product product,
                                                           final Comment parentComment, final Integer groupOrder) {
        validateContent(content);
        validateUser(user);
        validateProduct(product);
        validateParentComment(parentComment);

        return Comment.builder()
                .content(content.trim())
                .groupNo(parentComment.getGroupNo())
                .groupOrder(groupOrder)
                .depth(parentComment.getDepth() + 1)
                .nickname(nickname)
                .user(user)
                .product(product)
                .build();
    }

    private static void validateContent(final String content) {
        if (Objects.isNull(content) || content.trim().isEmpty()) {
            throw new IllegalArgumentException("댓글 내용은 필수입니다.");
        }
    }

    private static void validateUser(final User user) {
        if (Objects.isNull(user)) {
            throw new IllegalArgumentException("사용자는 필수입니다.");
        }
    }

    private static void validateProduct(final Product product) {
        if (Objects.isNull(product)) {
            throw new IllegalArgumentException("상품은 필수입니다.");
        }
    }

    private static void validateParentComment(final Comment parentComment) {
        if (Objects.isNull(parentComment)) {
            throw new IllegalArgumentException("부모 댓글은 필수입니다.");
        }
    }

    public void setGroupNo(final Integer groupNo) {
        this.groupNo = groupNo;
    }

    public boolean isRootComment() {
        return this.depth == 1;
    }

    public boolean isReplyComment() {
        return this.depth > 1;
    }

    public boolean isOwner(final User user) {
        if (Objects.isNull(this.user) || Objects.isNull(user)) {
            return false;
        }
        return this.user.getId().equals(user.getId());
    }

    public boolean canUserModify(final User user) {
        return isOwner(user);
    }

    public boolean canUserDelete(final User user) {
        return isOwner(user) || product.isOwner(user);
    }

    public void updateContent(final String content) {
        validateContent(content);
        this.content = content.trim();
    }

    public boolean isDepthLimitExceeded() {
        return this.depth >= 20;
    }

    public boolean isGroupOrderLimitExceeded() {
        return this.groupOrder >= 20;
    }
}
