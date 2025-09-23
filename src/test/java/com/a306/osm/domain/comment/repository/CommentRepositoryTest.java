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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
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
    @MethodSource("페이지네이션_테스트_데이터")
    void 상품별_댓글_페이지네이션_조회(int totalComments, int page, int size, int expectedSize) {
        // given
        createAndSaveComments(totalComments);

        // when
        Page<Comment> commentsPage = commentRepository.findByProductId(testProduct.getId(), PageRequest.of(page - 1, size));

        // then
        assertThat(commentsPage.getContent()).hasSize(expectedSize);
    }

    static Stream<Arguments> 페이지네이션_테스트_데이터() {
        return Stream.of(
                Arguments.of(10, 1, 5, 5),    // 첫 페이지
                Arguments.of(10, 2, 5, 5),    // 두 번째 페이지
                Arguments.of(10, 2, 5, 5),    // 마지막 페이지 (일부)
                Arguments.of(10, 3, 5, 0),    // 범위 초과
                Arguments.of(3, 1, 10, 3),    // size가 전체보다 큰 경우
                Arguments.of(0, 1, 10, 0)     // 댓글이 없는 경우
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
        Page<Comment> commentsPage = commentRepository.findByProductId(testProduct.getId(), PageRequest.of(0, 10));
        List<Comment> comments = commentsPage.getContent();

        // then - 올바른 정렬: 시간순으로 계층 구조 유지
        assertAll(
                () -> assertThat(comments).hasSize(4),
                () -> assertThat(comments.getFirst().getContent()).isEqualTo("원글"),
                () -> assertThat(comments.get(1).getContent()).isEqualTo("첫 번째 답글"),
                () -> assertThat(comments.get(2).getContent()).isEqualTo("답글의 답글"),
                () -> assertThat(comments.get(3).getContent()).isEqualTo("두 번째 답글")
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

    @Test
    void 댓글_그룹_시간순_정렬_검증() {
        // given - 여러 그룹 생성
        Comment group1Root = createAndSaveRootComment("첫 번째 그룹");
        Comment group2Root = createAndSaveRootComment("두 번째 그룹");
        Comment group1Reply = createAndSaveReplyComment("첫 번째 그룹 답글", group1Root);
        Comment group3Root = createAndSaveRootComment("세 번째 그룹");

        // when
        Page<Comment> commentsPage = commentRepository.findByProductId(testProduct.getId(), PageRequest.of(0, 10));
        List<Comment> comments = commentsPage.getContent();

        // then - 그룹별 시간순 정렬 확인
        assertAll(
                () -> assertThat(comments).hasSize(4),
                () -> assertThat(comments.getFirst().getContent()).isEqualTo("첫 번째 그룹"),
                () -> assertThat(comments.getFirst().getDepth()).isEqualTo(1),
                () -> assertThat(comments.get(1).getContent()).isEqualTo("첫 번째 그룹 답글"),
                () -> assertThat(comments.get(1).getDepth()).isEqualTo(2),
                () -> assertThat(comments.get(2).getContent()).isEqualTo("두 번째 그룹"),
                () -> assertThat(comments.get(2).getDepth()).isEqualTo(1),
                () -> assertThat(comments.get(3).getContent()).isEqualTo("세 번째 그룹"),
                () -> assertThat(comments.get(3).getDepth()).isEqualTo(1)
        );
    }

    @Test
    void 복잡한_계층구조_정렬_검증() {
        // given - 3단계 깊이의 복잡한 구조
        Comment rootComment = createAndSaveRootComment("원글");
        Comment reply1 = createAndSaveReplyComment("답글1", rootComment);
        Comment reply2 = createAndSaveReplyComment("답글2", rootComment);
        Comment subReply1 = createAndSaveSubReply("답글1의 답글", reply1);
        Comment subSubReply = createAndSaveSubReply("답글1의 답글의 답글", subReply1);
        Comment subReply2 = createAndSaveSubReply("답글2의 답글", reply2);

        // when
        Page<Comment> commentsPage = commentRepository.findByProductId(testProduct.getId(), PageRequest.of(0, 10));
        List<Comment> comments = commentsPage.getContent();

        // then - 올바른 정렬: FIFO 방식으로 시간순 계층 구조 유지
        assertAll(
                () -> assertThat(comments).hasSize(6),
                () -> assertThat(comments.getFirst().getContent()).isEqualTo("원글"),
                () -> assertThat(comments.getFirst().getDepth()).isEqualTo(1),
                () -> assertThat(comments.get(1).getContent()).isEqualTo("답글1"),
                () -> assertThat(comments.get(1).getDepth()).isEqualTo(2),
                () -> assertThat(comments.get(2).getContent()).isEqualTo("답글2"),
                () -> assertThat(comments.get(2).getDepth()).isEqualTo(2),
                () -> assertThat(comments.get(3).getContent()).isEqualTo("답글1의 답글"),
                () -> assertThat(comments.get(3).getDepth()).isEqualTo(3),
                () -> assertThat(comments.get(4).getContent()).isEqualTo("답글1의 답글의 답글"),
                () -> assertThat(comments.get(4).getDepth()).isEqualTo(4),
                () -> assertThat(comments.get(5).getContent()).isEqualTo("답글2의 답글"),
                () -> assertThat(comments.get(5).getDepth()).isEqualTo(3)
        );
    }

    @Test
    void 답글_부모관계_정확성_검증() {
        // given
        Comment root1 = createAndSaveRootComment("원글1");
        Comment root2 = createAndSaveRootComment("원글2");
        Comment reply1_1 = createAndSaveReplyComment("원글1의 답글", root1);
        Comment reply2_1 = createAndSaveReplyComment("원글2의 답글", root2);

        // when
        Page<Comment> commentsPage = commentRepository.findByProductId(testProduct.getId(), PageRequest.of(0, 10));
        List<Comment> comments = commentsPage.getContent();

        // then - 각 답글이 올바른 그룹에 속하는지 확인
        assertAll(
                () -> assertThat(comments).hasSize(4),
                // 원글1과 그 답글은 같은 그룹
                () -> assertThat(comments.getFirst().getGroupNo()).isEqualTo(comments.get(1).getGroupNo()),
                () -> assertThat(comments.getFirst().getContent()).isEqualTo("원글1"),
                () -> assertThat(comments.get(1).getContent()).isEqualTo("원글1의 답글"),
                // 원글2와 그 답글은 같은 그룹
                () -> assertThat(comments.get(2).getGroupNo()).isEqualTo(comments.get(3).getGroupNo()),
                () -> assertThat(comments.get(2).getContent()).isEqualTo("원글2"),
                () -> assertThat(comments.get(3).getContent()).isEqualTo("원글2의 답글"),
                // 서로 다른 그룹
                () -> assertThat(comments.getFirst().getGroupNo()).isNotEqualTo(comments.get(2).getGroupNo())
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
        // FIFO 방식: 부모 스레드의 맨 끝에 답글 추가
        Integer maxGroupOrder = commentRepository.findMaxGroupOrderInParentThread(
                parentComment.getGroupNo(), parentComment.getGroupOrder());
        Integer nextGroupOrder = maxGroupOrder + 1;

        Comment reply = Comment.createReplyCommentWithGroupOrder(content, testUser.getNickname(), testUser, testProduct, parentComment, nextGroupOrder);
        return commentRepository.save(reply);
    }

    private Comment createAndSaveSubReply(String content, Comment parentReply) {
        // FIFO 방식: 부모 스레드의 맨 끝에 답글 추가
        Integer maxGroupOrder = commentRepository.findMaxGroupOrderInParentThread(
                parentReply.getGroupNo(), parentReply.getGroupOrder());
        Integer nextGroupOrder = maxGroupOrder + 1;

        Comment subReply = Comment.createReplyCommentWithGroupOrder(content, testUser.getNickname(), testUser, testProduct, parentReply, nextGroupOrder);
        return commentRepository.save(subReply);
    }
}
