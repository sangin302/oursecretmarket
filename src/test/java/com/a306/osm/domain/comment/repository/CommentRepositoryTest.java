package com.a306.osm.domain.comment.repository;

import com.a306.osm.domain.comment.entity.Comment;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.product.repository.ProductRepository;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.domain.user.repository.UserRepository;
import com.a306.osm.global.constants.ProductCategory;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

@DataJpaTest
@EnableJpaAuditing
@ActiveProfiles("test")
class CommentRepositoryTest {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    private User testUser;
    private Product testProduct;

    @BeforeEach
    void setUp() {
        testUser = createAndSaveTestUser("testuser");
        testProduct = createAndSaveTestProduct("테스트 상품");
    }

    @Test
    void 상품별_댓글_개수_조회_성공() {
        // given
        createAndSaveComments(5);

        // when
        long count = commentRepository.countByProductId(testProduct.getId());

        // then
        assertThat(count).isEqualTo(5);
    }

    @Test
    void 상품별_댓글_개수_조회_댓글_없음() {
        // when
        long count = commentRepository.countByProductId(testProduct.getId());

        // then
        assertThat(count).isEqualTo(0);
    }

    @ParameterizedTest
    @MethodSource("오프셋_페이지네이션_테스트_데이터")
    void 상품별_댓글_오프셋_페이지네이션_조회(int totalComments, int offset, int limit, int expectedSize) {
        // given
        createAndSaveComments(totalComments);

        // when
        List<Comment> comments = commentRepository.findByProductIdWithOffset(testProduct.getId(), offset, limit);

        // then
        assertThat(comments).hasSize(expectedSize);
    }

    static Stream<Arguments> 오프셋_페이지네이션_테스트_데이터() {
        return Stream.of(
                Arguments.of(10, 0, 5, 5),    // 첫 페이지
                Arguments.of(10, 5, 5, 5),    // 두 번째 페이지
                Arguments.of(10, 8, 5, 2),    // 마지막 페이지 (일부)
                Arguments.of(10, 10, 5, 0),   // 범위 초과
                Arguments.of(3, 0, 10, 3),    // limit이 전체보다 큰 경우
                Arguments.of(0, 0, 10, 0)     // 댓글이 없는 경우
        );
    }

    @Test
    void 댓글_계층_구조_정렬_확인() {
        // given
        Comment rootComment = createAndSaveRootComment("원글");
        Comment reply1 = createAndSaveReplyComment("첫 번째 답글", rootComment);
        Comment subReply = createAndSaveSubReply("답글의 답글", reply1);
        Comment reply2 = createAndSaveReplyComment("두 번째 답글", rootComment);

        // when
        List<Comment> comments = commentRepository.findByProductIdWithOffset(testProduct.getId(), 0, 10);

        // then - 참고 사이트 방식: 최신 답글이 같은 레벨에서 앞에 옴
        assertAll(
                () -> assertThat(comments).hasSize(4),
                () -> assertThat(comments.get(0).getContent()).isEqualTo("원글"),
                () -> assertThat(comments.get(1).getContent()).isEqualTo("두 번째 답글"),
                () -> assertThat(comments.get(2).getContent()).isEqualTo("첫 번째 답글"),
                () -> assertThat(comments.get(3).getContent()).isEqualTo("답글의 답글")
        );
    }

    @Test
    void 그룹_순서_증가_업데이트_성공() {
        // given
        Comment rootComment = createAndSaveRootComment("원글");
        Comment reply1 = createAndSaveReplyComment("첫 번째 답글", rootComment);
        Comment reply2 = createAndSaveReplyComment("두 번째 답글", rootComment);

        int groupNo = rootComment.getGroupNo();
        int targetGroupOrder = rootComment.getGroupOrder();

        // when
        int updatedRows = commentRepository.incrementGroupOrderAfter(groupNo, targetGroupOrder);

        // then
        assertThat(updatedRows).isEqualTo(2); // reply1, reply2가 업데이트됨
    }

    @ParameterizedTest
    @MethodSource("그룹_순서_증가_테스트_데이터")
    void 그룹_순서_증가_다양한_시나리오(int totalReplies, int targetGroupOrder, int expectedUpdatedRows) {
        // given
        Comment rootComment = createAndSaveRootComment("원글");

        for (int i = 0; i < totalReplies; i++) {
            createAndSaveReplyComment("답글" + (i + 1), rootComment);
        }

        // when
        int updatedRows = commentRepository.incrementGroupOrderAfter(rootComment.getGroupNo(), targetGroupOrder);

        // then
        assertThat(updatedRows).isEqualTo(expectedUpdatedRows);
    }

    static Stream<Arguments> 그룹_순서_증가_테스트_데이터() {
        return Stream.of(
                Arguments.of(3, 0, 3),  // 모든 답글이 업데이트
                Arguments.of(3, 1, 2),  // 첫 번째 답글 이후만 업데이트
                Arguments.of(3, 2, 1),  // 두 번째 답글 이후만 업데이트
                Arguments.of(3, 3, 0),  // 업데이트할 댓글 없음
                Arguments.of(0, 0, 0)   // 답글이 없는 경우
        );
    }

    @Test
    void 답글_조회_성공() {
        // given
        Comment rootComment = createAndSaveRootComment("원글");
        Comment reply1 = createAndSaveReplyComment("첫 번째 답글", rootComment);
        Comment reply2 = createAndSaveReplyComment("두 번째 답글", rootComment);

        Comment subReply = createAndSaveSubReply("답글의 답글", reply1);

        // when
        List<Comment> replies = commentRepository.findRepliesByGroupNoAndParentDepth(
                rootComment.getGroupNo(), rootComment.getDepth());

        // then
        assertAll(
                () -> assertThat(replies).hasSize(3), // reply1, reply2, subReply
                () -> assertThat(replies).contains(reply1, reply2, subReply),
                () -> assertThat(replies).doesNotContain(rootComment)
        );
    }

    @Test
    void 답글_조회_답글_없음() {
        // given
        Comment rootComment = createAndSaveRootComment("원글");

        // when
        List<Comment> replies = commentRepository.findRepliesByGroupNoAndParentDepth(
                rootComment.getGroupNo(), rootComment.getDepth());

        // then
        assertThat(replies).isEmpty();
    }

    @Test
    void 특정_깊이_답글만_조회() {
        // given
        Comment rootComment = createAndSaveRootComment("원글");
        Comment reply1 = createAndSaveReplyComment("첫 번째 답글", rootComment);
        Comment subReply = createAndSaveSubReply("답글의 답글", reply1);

        // when - depth 2 이상만 조회 (답글의 답글만)
        List<Comment> deepReplies = commentRepository.findRepliesByGroupNoAndParentDepth(
                rootComment.getGroupNo(), reply1.getDepth());

        // then
        assertAll(
                () -> assertThat(deepReplies).hasSize(1),
                () -> assertThat(deepReplies).contains(subReply),
                () -> assertThat(deepReplies).doesNotContain(rootComment, reply1)
        );
    }

    private User createAndSaveTestUser(String nickname) {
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
        return userRepository.save(user);
    }

    private Product createAndSaveTestProduct(String title) {
        Product product = Product.builder()
                .name(title)
                .text("테스트 상품 설명")
                .imageUrls(java.util.Collections.emptyList())
                .type(com.a306.osm.global.constants.TradeType.ITEM)
                .category(ProductCategory.BOOKS)
                .price(10000)
                .user(testUser)
                .build();
        return productRepository.save(product);
    }

    private void createAndSaveComments(int count) {
        for (int i = 0; i < count; i++) {
            createAndSaveRootComment("댓글 " + (i + 1));
        }
    }

    private Comment createAndSaveRootComment(String content) {
        Comment comment = Comment.createRootComment(content, testUser.getNickname(), testUser, testProduct);
        Comment savedComment = commentRepository.saveAndFlush(comment);
        savedComment.setGroupNo(savedComment.getId());
        return commentRepository.save(savedComment);
    }

    private Comment createAndSaveReplyComment(String content, Comment parentComment) {
        // 참고 사이트 방식: 부모 이후의 모든 댓글을 뒤로 밀고 부모 바로 다음에 삽입
        commentRepository.incrementGroupOrderAfter(parentComment.getGroupNo(), parentComment.getGroupOrder());

        Comment reply = Comment.createReplyComment(content, testUser.getNickname(), testUser, testProduct, parentComment);
        return commentRepository.save(reply);
    }

    private Comment createAndSaveSubReply(String content, Comment parentReply) {
        // 참고 사이트 방식: 부모 이후의 모든 댓글을 뒤로 밀고 부모 바로 다음에 삽입
        commentRepository.incrementGroupOrderAfter(parentReply.getGroupNo(), parentReply.getGroupOrder());

        Comment subReply = Comment.createReplyComment(content, testUser.getNickname(), testUser, testProduct, parentReply);
        return commentRepository.save(subReply);
    }
}
