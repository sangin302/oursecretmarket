package com.a306.osm.domain.comment.mapper;

import com.a306.osm.domain.comment.dto.request.CommentCreateRequest;
import com.a306.osm.domain.comment.dto.response.CommentCreateResponse;
import com.a306.osm.domain.comment.dto.response.CommentListResponse;
import com.a306.osm.domain.comment.dto.response.CommentResponse;
import com.a306.osm.domain.comment.dto.response.CommentUpdateResponse;
import com.a306.osm.domain.comment.entity.Comment;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.global.constants.ProductCategory;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mapstruct.factory.Mappers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

class CommentMapperTest {

    private CommentMapper commentMapper;
    private User testUser;
    private Product testProduct;
    private Comment testComment;

    @BeforeEach
    void setUp() {
        commentMapper = Mappers.getMapper(CommentMapper.class);
        testUser = createTestUser(1, "testuser");
        testProduct = createTestProduct(1, "테스트 상품");
        testComment = createTestComment(1, "테스트 댓글", testUser, testProduct);
    }

    @Test
    void 댓글_생성_요청을_엔티티로_변환_성공() {
        // given
        CommentCreateRequest request = new CommentCreateRequest("새 댓글 내용", null);

        // when
        Comment comment = commentMapper.fromCreateRequest(request, testUser, testProduct);

        // then
        assertAll(
                () -> assertThat(comment.getContent()).isEqualTo("새 댓글 내용"),
                () -> assertThat(comment.getUser()).isEqualTo(testUser),
                () -> assertThat(comment.getProduct()).isEqualTo(testProduct),
                () -> assertThat(comment.getDepth()).isEqualTo(1),
                () -> assertThat(comment.getGroupOrder()).isEqualTo(0)
        );
    }

    @Test
    void 답글_생성_요청을_엔티티로_변환_성공() {
        // given
        CommentCreateRequest request = new CommentCreateRequest("답글 내용", 1);
        Comment parentComment = createTestComment(1, "부모 댓글", testUser, testProduct);
        setCommentFields(parentComment, 1, 0, 1);

        // when
        Comment reply = commentMapper.fromCreateRequestAsReply(request, testUser, testProduct, parentComment);

        // then
        assertAll(
                () -> assertThat(reply.getContent()).isEqualTo("답글 내용"),
                () -> assertThat(reply.getUser()).isEqualTo(testUser),
                () -> assertThat(reply.getProduct()).isEqualTo(testProduct),
                () -> assertThat(reply.getDepth()).isEqualTo(2),
                () -> assertThat(reply.getGroupOrder()).isEqualTo(1),
                () -> assertThat(reply.getGroupNo()).isEqualTo(1)
        );
    }

    @ParameterizedTest
    @MethodSource("답글_깊이_계산_테스트_데이터")
    void 답글_깊이_계산_테스트(int parentDepth, int expectedDepth) {
        // given
        CommentCreateRequest request = new CommentCreateRequest("답글 내용", 1);
        Comment parentComment = createTestComment(1, "부모 댓글", testUser, testProduct);
        setCommentFields(parentComment, parentDepth, 0, 1);

        // when
        Comment reply = commentMapper.fromCreateRequestAsReply(request, testUser, testProduct, parentComment);

        // then
        assertThat(reply.getDepth()).isEqualTo(expectedDepth);
    }

    static Stream<Arguments> 답글_깊이_계산_테스트_데이터() {
        return Stream.of(
                Arguments.of(1, 2),  // 원글 -> 답글
                Arguments.of(2, 3),  // 답글 -> 답글의 답글
                Arguments.of(3, 4),  // 3단계 답글
                Arguments.of(4, 5)   // 4단계 답글
        );
    }

    @Test
    void 댓글_생성_응답_변환_성공() {
        // given
        setEntityId(testComment, 1);
        LocalDateTime now = LocalDateTime.now();
        setEntityTimestamp(testComment, "createdAt", now);

        // when
        CommentCreateResponse response = commentMapper.toCommentCreateResponse(testComment);

        // then
        assertAll(
                () -> assertThat(response.commentId()).isEqualTo(1),
                () -> assertThat(response.createdAt()).isEqualTo(now)
        );
    }

    @Test
    void 댓글_수정_응답_변환_성공() {
        // given
        setEntityId(testComment, 1);
        LocalDateTime now = LocalDateTime.now();
        setEntityTimestamp(testComment, "updatedAt", now);

        // when
        CommentUpdateResponse response = commentMapper.toCommentUpdateResponse(testComment);

        // then
        assertAll(
                () -> assertThat(response.commentId()).isEqualTo(1),
                () -> assertThat(response.updatedAt()).isEqualTo(now)
        );
    }

    @ParameterizedTest
    @MethodSource("댓글_목록_응답_변환_테스트_데이터")
    void 댓글_목록_응답_변환_테스트(int commentsCount, int page, int size, long totalElements, boolean expectedHasNext) {
        // given
        List<Comment> comments = createTestComments(commentsCount);
        Page<Comment> commentsPage = new PageImpl<>(comments, PageRequest.of(page - 1, size), totalElements);

        // when
        CommentListResponse response = commentMapper.toCommentListResponse(
                commentsPage, testUser, page, size);

        // then
        assertAll(
                () -> assertThat(response.comments()).hasSize(commentsCount),
                () -> assertThat(response.pagination().currentPage()).isEqualTo(page),
                () -> assertThat(response.pagination().currentSize()).isEqualTo(commentsCount),
                () -> assertThat(response.pagination().totalElements()).isEqualTo(totalElements),
                () -> assertThat(response.pagination().hasNext()).isEqualTo(expectedHasNext)
        );
    }

    static Stream<Arguments> 댓글_목록_응답_변환_테스트_데이터() {
        return Stream.of(
                Arguments.of(10, 1, 10, 20L, true),   // 다음 페이지 있음
                Arguments.of(10, 2, 10, 20L, false),  // 마지막 페이지
                Arguments.of(5, 1, 10, 5L, false),    // 전체가 한 페이지
                Arguments.of(0, 1, 10, 0L, false),    // 댓글 없음
                Arguments.of(10, 1, 10, 100L, true)   // 많은 댓글
        );
    }

    @Test
    void 빈_댓글_목록_응답_변환_성공() {
        // given
        List<Comment> emptyComments = Collections.emptyList();
        Page<Comment> emptyPage = new PageImpl<>(emptyComments, PageRequest.of(0, 10), 0L);

        // when
        CommentListResponse response = commentMapper.toCommentListResponse(
                emptyPage, testUser, 1, 10);

        // then
        assertAll(
                () -> assertThat(response.comments()).isEmpty(),
                () -> assertThat(response.pagination().currentPage()).isEqualTo(1),
                () -> assertThat(response.pagination().currentSize()).isEqualTo(0),
                () -> assertThat(response.pagination().totalElements()).isEqualTo(0L),
                () -> assertThat(response.pagination().hasNext()).isFalse()
        );
    }

    @ParameterizedTest
    @MethodSource("댓글_권한_확인_테스트_데이터")
    void 댓글_권한_확인_테스트(int commentUserId, int productUserId, int currentUserId, boolean expectedCanEdit, boolean expectedCanDelete) {
        // given
        User commentUser = createTestUser(commentUserId, "commentUser");
        User productUser = createTestUser(productUserId, "productUser");
        User currentUser = createTestUser(currentUserId, "currentUser");

        Product product = createTestProductWithUser(1, "테스트 상품", productUser);
        Comment comment = createTestComment(1, "댓글 내용", commentUser, product);

        List<Comment> comments = Arrays.asList(comment);
        Page<Comment> commentsPage = new PageImpl<>(comments, PageRequest.of(0, 10), 1L);

        // when
        CommentListResponse response = commentMapper.toCommentListResponse(
                commentsPage, currentUser, 1, 10);

        // then
        CommentResponse commentInfo = response.comments().get(0);
        assertAll(
                () -> assertThat(commentInfo.canEdit()).isEqualTo(expectedCanEdit),
                () -> assertThat(commentInfo.canDelete()).isEqualTo(expectedCanDelete)
        );
    }

    static Stream<Arguments> 댓글_권한_확인_테스트_데이터() {
        return Stream.of(
                Arguments.of(1, 2, 1, true, true),   // 댓글 작성자
                Arguments.of(1, 2, 2, false, true),  // 상품 소유자
                Arguments.of(1, 2, 3, false, false), // 권한 없는 사용자
                Arguments.of(2, 1, 1, false, true),  // 상품 소유자
                Arguments.of(2, 1, 2, true, true),   // 댓글 작성자
                Arguments.of(2, 1, 3, false, false)  // 권한 없는 사용자
        );
    }

    @Test
    void 댓글_세부_정보_매핑_확인() {
        // given
        setEntityId(testComment, 1);
        setCommentFields(testComment, 2, 5, 1);
        LocalDateTime now = LocalDateTime.now();
        setEntityTimestamp(testComment, "createdAt", now);
        setEntityTimestamp(testComment, "updatedAt", now);

        List<Comment> comments = Arrays.asList(testComment);
        Page<Comment> commentsPage = new PageImpl<>(comments, PageRequest.of(0, 10), 1L);

        // when
        CommentListResponse response = commentMapper.toCommentListResponse(
                commentsPage, testUser, 1, 10);

        // then
        CommentResponse commentInfo = response.comments().get(0);
        assertAll(
                () -> assertThat(commentInfo.commentId()).isEqualTo(1),
                () -> assertThat(commentInfo.content()).isEqualTo("테스트 댓글"),
                () -> assertThat(commentInfo.depth()).isEqualTo(2),
                () -> assertThat(commentInfo.groupOrder()).isEqualTo(5),
                () -> assertThat(commentInfo.author().userId()).isEqualTo(testUser.getId()),
                () -> assertThat(commentInfo.author().nickname()).isEqualTo(testUser.getNickname()),
                () -> assertThat(commentInfo.createdAt()).isEqualTo(now),
                () -> assertThat(commentInfo.updatedAt()).isEqualTo(now)
        );
    }

    private User createTestUser(int id, String nickname) {
        User user = User.builder()
                .uuid(java.util.UUID.randomUUID())
                .name(nickname)
                .nickname(nickname)
                .email(nickname + "@test.com")
                .grade(1)
                .className("1반")
                .ssal(1000)
                .accumulatedSsal(1000)
                .provider(com.a306.osm.domain.user.entity.Provider.LOCAL)
                .boolBlocked(false)
                .quizStreak(0)
                .boolActive(true)
                .build();
        setEntityId(user, id);
        return user;
    }

    private Product createTestProduct(int id, String title) {
        Product product = Product.builder()
                .name(title)
                .text("테스트 상품 설명")
                .imageUrls(java.util.Collections.emptyList())
                .type(com.a306.osm.global.constants.TradeType.ITEM)
                .category(ProductCategory.BOOKS)
                .price(10000)
                .user(testUser)
                .build();
        setEntityId(product, id);
        return product;
    }

    private Product createTestProductWithUser(int id, String title, User user) {
        Product product = Product.builder()
                .name(title)
                .text("테스트 상품 설명")
                .imageUrls(java.util.Collections.emptyList())
                .type(com.a306.osm.global.constants.TradeType.ITEM)
                .category(ProductCategory.BOOKS)
                .price(10000)
                .user(user)
                .build();
        setEntityId(product, id);
        return product;
    }

    private Comment createTestComment(int id, String content, User user, Product product) {
        Comment comment = Comment.createRootComment(content, user.getNickname(), user, product);
        setEntityId(comment, id);
        comment.setGroupNo(id);
        LocalDateTime now = LocalDateTime.now();
        setEntityTimestamp(comment, "createdAt", now);
        setEntityTimestamp(comment, "updatedAt", now);
        return comment;
    }

    private List<Comment> createTestComments(int count) {
        return Arrays.asList(new Comment[count]).stream()
                .map(c -> createTestComment(1, "테스트 댓글", testUser, testProduct))
                .toList();
    }

    private void setEntityId(Object entity, int id) {
        try {
            java.lang.reflect.Field idField = entity.getClass().getSuperclass().getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(entity, id);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set entity id", e);
        }
    }

    private void setCommentFields(Comment comment, int depth, int groupOrder, int groupNo) {
        try {
            java.lang.reflect.Field depthField = Comment.class.getDeclaredField("depth");
            depthField.setAccessible(true);
            depthField.set(comment, depth);

            java.lang.reflect.Field groupOrderField = Comment.class.getDeclaredField("groupOrder");
            groupOrderField.setAccessible(true);
            groupOrderField.set(comment, groupOrder);

            java.lang.reflect.Field groupNoField = Comment.class.getDeclaredField("groupNo");
            groupNoField.setAccessible(true);
            groupNoField.set(comment, groupNo);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set comment fields", e);
        }
    }

    private void setEntityTimestamp(Object entity, String fieldName, LocalDateTime timestamp) {
        try {
            java.lang.reflect.Field field = entity.getClass().getSuperclass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(entity, timestamp);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set entity timestamp", e);
        }
    }
}
