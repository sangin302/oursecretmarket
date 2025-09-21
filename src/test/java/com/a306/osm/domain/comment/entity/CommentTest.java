package com.a306.osm.domain.comment.entity;

import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.product.entity.ProductCategory;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.domain.user.entity.Provider;
import com.a306.osm.global.constants.TradeType;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

class CommentTest {

    private static final String TEST_CONTENT = "테스트 댓글 내용";
    private static final String TEST_NICKNAME = "테스트닉네임";
    private static final String UPDATED_CONTENT = "수정된 댓글 내용";

    @Test
    void 원글_댓글_생성_성공() {
        // given
        User user = createTestUser(1, "testuser");
        Product product = createTestProduct(1, "테스트 상품");

        // when
        Comment comment = Comment.createRootComment(TEST_CONTENT, TEST_NICKNAME, user, product);

        // then
        assertAll(
                () -> assertThat(comment.getContent()).isEqualTo(TEST_CONTENT),
                () -> assertThat(comment.getNickname()).isEqualTo(TEST_NICKNAME),
                () -> assertThat(comment.getUser()).isEqualTo(user),
                () -> assertThat(comment.getProduct()).isEqualTo(product),
                () -> assertThat(comment.getDepth()).isEqualTo(1),
                () -> assertThat(comment.getGroupOrder()).isEqualTo(0),
                () -> assertThat(comment.getGroupNo()).isEqualTo(0)
        );
    }

    @ParameterizedTest
    @MethodSource("답글_생성_테스트_데이터")
    void 답글_댓글_생성_성공(int parentDepth, int expectedDepth, int parentGroupOrder, int expectedGroupOrder) {
        // given
        User user = createTestUser(1, "testuser");
        Product product = createTestProduct(1, "테스트 상품");
        Comment parentComment = createTestComment(1, parentDepth, parentGroupOrder, 1);

        // when
        Comment reply = Comment.createReplyComment(TEST_CONTENT, TEST_NICKNAME, user, product, parentComment);

        // then
        assertAll(
                () -> assertThat(reply.getContent()).isEqualTo(TEST_CONTENT),
                () -> assertThat(reply.getNickname()).isEqualTo(TEST_NICKNAME),
                () -> assertThat(reply.getUser()).isEqualTo(user),
                () -> assertThat(reply.getProduct()).isEqualTo(product),
                () -> assertThat(reply.getDepth()).isEqualTo(expectedDepth),
                () -> assertThat(reply.getGroupOrder()).isEqualTo(expectedGroupOrder),
                () -> assertThat(reply.getGroupNo()).isEqualTo(parentComment.getGroupNo())
        );
    }

    static Stream<Arguments> 답글_생성_테스트_데이터() {
        return Stream.of(
                Arguments.of(1, 2, 0, 1), // 원글에 대한 답글
                Arguments.of(2, 3, 5, 6), // 답글에 대한 답글
                Arguments.of(3, 4, 10, 11) // 3단계 답글
        );
    }

    @Test
    void 댓글_내용_수정_성공() {
        // given
        User user = createTestUser(1, "testuser");
        Product product = createTestProduct(1, "테스트 상품");
        Comment comment = Comment.createRootComment(TEST_CONTENT, TEST_NICKNAME, user, product);

        // when
        comment.updateContent(UPDATED_CONTENT);

        // then
        assertThat(comment.getContent()).isEqualTo(UPDATED_CONTENT);
    }

    @ParameterizedTest
    @MethodSource("댓글_수정_권한_테스트_데이터")
    void 댓글_수정_권한_확인(int commentUserId, int requestUserId, boolean expectedResult) {
        // given
        User commentUser = createTestUser(commentUserId, "commentUser");
        User requestUser = createTestUser(requestUserId, "requestUser");
        Product product = createTestProduct(1, "테스트 상품");
        Comment comment = Comment.createRootComment(TEST_CONTENT, "commentUser", commentUser, product);

        // when
        boolean result = comment.canUserModify(requestUser);

        // then
        assertThat(result).isEqualTo(expectedResult);
    }

    static Stream<Arguments> 댓글_수정_권한_테스트_데이터() {
        return Stream.of(
                Arguments.of(1, 1, true),   // 작성자 본인
                Arguments.of(1, 2, false),  // 다른 사용자
                Arguments.of(2, 1, false)   // 다른 사용자
        );
    }

    @ParameterizedTest
    @MethodSource("댓글_삭제_권한_테스트_데이터")
    void 댓글_삭제_권한_확인(int commentUserId, int productUserId, int requestUserId, boolean expectedResult) {
        // given
        User commentUser = createTestUser(commentUserId, "commentUser");
        User productUser = createTestUser(productUserId, "productUser");
        User requestUser = createTestUser(requestUserId, "requestUser");
        Product product = createTestProductWithUser(1, "테스트 상품", productUser);
        Comment comment = Comment.createRootComment(TEST_CONTENT, "commentUser", commentUser, product);

        // when
        boolean result = comment.canUserDelete(requestUser);

        // then
        assertThat(result).isEqualTo(expectedResult);
    }

    static Stream<Arguments> 댓글_삭제_권한_테스트_데이터() {
        return Stream.of(
                Arguments.of(1, 2, 1, true),  // 댓글 작성자
                Arguments.of(1, 2, 2, true),  // 상품 소유자
                Arguments.of(1, 2, 3, false), // 권한 없는 사용자
                Arguments.of(2, 1, 1, true),  // 상품 소유자
                Arguments.of(2, 1, 2, true),  // 댓글 작성자
                Arguments.of(2, 1, 3, false)  // 권한 없는 사용자
        );
    }

    @ParameterizedTest
    @MethodSource("빈_내용_검증_테스트_데이터")
    void 빈_내용으로_댓글_생성_실패(String content) {
        // given
        User user = createTestUser(1, "testuser");
        Product product = createTestProduct(1, "테스트 상품");

        // when & then
        assertThatThrownBy(() -> Comment.createRootComment(content, TEST_NICKNAME, user, product))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("댓글 내용은 필수입니다.");
    }

    static Stream<Arguments> 빈_내용_검증_테스트_데이터() {
        return Stream.of(
                Arguments.of((Object) null),
                Arguments.of(""),
                Arguments.of("   "),
                Arguments.of("\t"),
                Arguments.of("\n")
        );
    }

    @Test
    void null_사용자로_댓글_생성_실패() {
        // given
        Product product = createTestProduct(1, "테스트 상품");

        // when & then
        assertThatThrownBy(() -> Comment.createRootComment(TEST_CONTENT, TEST_NICKNAME, null, product))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("사용자는 필수입니다.");
    }

    @Test
    void null_상품으로_댓글_생성_실패() {
        // given
        User user = createTestUser(1, "testuser");

        // when & then
        assertThatThrownBy(() -> Comment.createRootComment(TEST_CONTENT, TEST_NICKNAME, user, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("상품은 필수입니다.");
    }

    @Test
    void null_부모_댓글로_답글_생성_실패() {
        // given
        User user = createTestUser(1, "testuser");
        Product product = createTestProduct(1, "테스트 상품");

        // when & then
        assertThatThrownBy(() -> Comment.createReplyComment(TEST_CONTENT, TEST_NICKNAME, user, product, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("부모 댓글은 필수입니다.");
    }

    @ParameterizedTest
    @MethodSource("빈_내용으로_수정_테스트_데이터")
    void 빈_내용으로_댓글_수정_실패(String content) {
        // given
        User user = createTestUser(1, "testuser");
        Product product = createTestProduct(1, "테스트 상품");
        Comment comment = Comment.createRootComment(TEST_CONTENT, TEST_NICKNAME, user, product);

        // when & then
        assertThatThrownBy(() -> comment.updateContent(content))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("댓글 내용은 필수입니다.");
    }

    static Stream<Arguments> 빈_내용으로_수정_테스트_데이터() {
        return Stream.of(
                Arguments.of((Object) null),
                Arguments.of(""),
                Arguments.of("   "),
                Arguments.of("\t"),
                Arguments.of("\n")
        );
    }

    private User createTestUser(int id, String nickname) {
        User user = User.builder()
                .uuid(UUID.randomUUID())
                .name(nickname)
                .nickname(nickname)
                .email(nickname + "@test.com")
                .grade(1)
                .className("1반")
                .ssal(1000)
                .accumulatedSsal(1000)
                .provider(Provider.LOCAL)
                .boolBlocked(false)
                .quizStreak(0)
                .boolActive(true)
                .build();
        setEntityId(user, id);
        return user;
    }

    private Product createTestProduct(int id, String title) {
        User seller = createTestUser(99, "seller");
        Product product = Product.builder()
                .name(title)
                .text("테스트 상품 설명")
                .imageUrls(Collections.emptyList())
                .type(TradeType.ITEM)
                .category(ProductCategory.BOOKS)
                .price(10000)
                .user(seller)
                .build();
        setEntityId(product, id);
        return product;
    }

    private Product createTestProductWithUser(int id, String title, User user) {
        Product product = Product.builder()
                .name(title)
                .text("테스트 상품 설명")
                .imageUrls(Collections.emptyList())
                .type(TradeType.ITEM)
                .category(ProductCategory.BOOKS)
                .price(10000)
                .user(user)
                .build();
        setEntityId(product, id);
        return product;
    }

    private Comment createTestComment(int id, int depth, int groupOrder, int groupNo) {
        User user = createTestUser(1, "testuser");
        Product product = createTestProduct(1, "테스트 상품");
        Comment comment = Comment.createRootComment(TEST_CONTENT, TEST_NICKNAME, user, product);
        setEntityId(comment, id);
        setCommentFields(comment, depth, groupOrder, groupNo);
        return comment;
    }

    private void setEntityId(Object entity, int id) {
        try {
            Field idField = entity.getClass().getSuperclass().getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(entity, id);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set entity id", e);
        }
    }

    private void setCommentFields(Comment comment, int depth, int groupOrder, int groupNo) {
        try {
            Field depthField = Comment.class.getDeclaredField("depth");
            depthField.setAccessible(true);
            depthField.set(comment, depth);

            Field groupOrderField = Comment.class.getDeclaredField("groupOrder");
            groupOrderField.setAccessible(true);
            groupOrderField.set(comment, groupOrder);

            Field groupNoField = Comment.class.getDeclaredField("groupNo");
            groupNoField.setAccessible(true);
            groupNoField.set(comment, groupNo);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set comment fields", e);
        }
    }
}