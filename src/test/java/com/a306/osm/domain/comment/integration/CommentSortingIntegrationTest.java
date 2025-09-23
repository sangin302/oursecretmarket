package com.a306.osm.domain.comment.integration;

import com.a306.osm.domain.comment.dto.request.CommentCreateRequest;
import com.a306.osm.domain.comment.dto.request.CommentListRequest;
import com.a306.osm.domain.comment.dto.response.CommentCreateResponse;
import com.a306.osm.domain.comment.dto.response.CommentListResponse;
import com.a306.osm.domain.comment.entity.Comment;
import com.a306.osm.domain.comment.repository.CommentRepository;
import com.a306.osm.domain.comment.service.CommentService;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.product.repository.ProductRepository;
import com.a306.osm.domain.school.entity.School;
import com.a306.osm.domain.school.repository.SchoolRepository;
import com.a306.osm.domain.user.entity.Provider;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.domain.user.repository.UserRepository;
import com.a306.osm.global.constants.ProductCategory;
import com.a306.osm.global.constants.TradeType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CommentSortingIntegrationTest {

    @Autowired
    private CommentService commentService;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SchoolRepository schoolRepository;

    private User testUser;
    private Product testProduct;
    private School testSchool;

    @BeforeEach
    void setUp() {
        testSchool = createAndSaveTestSchool();
        testUser = createAndSaveTestUser("testuser");
        testProduct = createAndSaveTestProduct("테스트 상품");
    }

    @Test
    void 댓글_정렬_통합_테스트_기본_시나리오() {
        // given & when - 댓글 생성 시나리오
        CommentCreateResponse root1 = commentService.createComment(
            testProduct.getId(),
            new CommentCreateRequest("첫 번째 원글", null),
            testUser
        );

        CommentCreateResponse root2 = commentService.createComment(
            testProduct.getId(),
            new CommentCreateRequest("두 번째 원글", null),
            testUser
        );

        CommentCreateResponse reply1 = commentService.createComment(
            testProduct.getId(),
            new CommentCreateRequest("첫 번째 원글의 답글", root1.commentId()),
            testUser
        );

        CommentCreateResponse root3 = commentService.createComment(
            testProduct.getId(),
            new CommentCreateRequest("세 번째 원글", null),
            testUser
        );

        // then - 조회 시 올바른 순서 확인
        CommentListResponse response = commentService.getCommentsByProduct(
            testProduct.getId(),
            new CommentListRequest(1, 20), // page=1, size=20
            testUser
        );

        List<com.a306.osm.domain.comment.dto.response.CommentResponse> comments = response.comments();

        assertAll(
            () -> assertThat(comments).hasSize(4),
            () -> assertThat(comments.get(0).content()).isEqualTo("첫 번째 원글"),
            () -> assertThat(comments.get(0).depth()).isEqualTo(1),
            () -> assertThat(comments.get(1).content()).isEqualTo("첫 번째 원글의 답글"),
            () -> assertThat(comments.get(1).depth()).isEqualTo(2),
            () -> assertThat(comments.get(2).content()).isEqualTo("두 번째 원글"),
            () -> assertThat(comments.get(2).depth()).isEqualTo(1),
            () -> assertThat(comments.get(3).content()).isEqualTo("세 번째 원글"),
            () -> assertThat(comments.get(3).depth()).isEqualTo(1)
        );
    }

    @Test
    void 댓글_정렬_통합_테스트_복잡한_계층구조() {
        // given & when - 복잡한 계층 구조 생성
        CommentCreateResponse root = commentService.createComment(
            testProduct.getId(),
            new CommentCreateRequest("원글", null),
            testUser
        );

        CommentCreateResponse reply1 = commentService.createComment(
            testProduct.getId(),
            new CommentCreateRequest("답글1", root.commentId()),
            testUser
        );

        CommentCreateResponse reply2 = commentService.createComment(
            testProduct.getId(),
            new CommentCreateRequest("답글2", root.commentId()),
            testUser
        );

        CommentCreateResponse subReply1 = commentService.createComment(
            testProduct.getId(),
            new CommentCreateRequest("답글1의 답글", reply1.commentId()),
            testUser
        );

        CommentCreateResponse subSubReply = commentService.createComment(
            testProduct.getId(),
            new CommentCreateRequest("답글1의 답글의 답글", subReply1.commentId()),
            testUser
        );

        CommentCreateResponse subReply2 = commentService.createComment(
            testProduct.getId(),
            new CommentCreateRequest("답글2의 답글", reply2.commentId()),
            testUser
        );

        // then - FIFO 방식으로 계층 구조와 시간순 모두 올바른지 확인
        CommentListResponse response = commentService.getCommentsByProduct(
            testProduct.getId(),
            new CommentListRequest(1, 20),
            testUser
        );

        List<com.a306.osm.domain.comment.dto.response.CommentResponse> comments = response.comments();

        assertAll(
            () -> assertThat(comments).hasSize(6),
            () -> assertThat(comments.get(0).content()).isEqualTo("원글"),
            () -> assertThat(comments.get(0).depth()).isEqualTo(1),
            () -> assertThat(comments.get(1).content()).isEqualTo("답글1"),
            () -> assertThat(comments.get(1).depth()).isEqualTo(2),
            () -> assertThat(comments.get(2).content()).isEqualTo("답글2"),
            () -> assertThat(comments.get(2).depth()).isEqualTo(2),
            () -> assertThat(comments.get(3).content()).isEqualTo("답글1의 답글"),
            () -> assertThat(comments.get(3).depth()).isEqualTo(3),
            () -> assertThat(comments.get(4).content()).isEqualTo("답글1의 답글의 답글"),
            () -> assertThat(comments.get(4).depth()).isEqualTo(4),
            () -> assertThat(comments.get(5).content()).isEqualTo("답글2의 답글"),
            () -> assertThat(comments.get(5).depth()).isEqualTo(3)
        );
    }

    @Test
    void 댓글_정렬_통합_테스트_부모관계_무결성() {
        // given & when - 여러 원글과 각각의 답글들
        CommentCreateResponse root1 = commentService.createComment(
            testProduct.getId(),
            new CommentCreateRequest("원글1", null),
            testUser
        );

        CommentCreateResponse root2 = commentService.createComment(
            testProduct.getId(),
            new CommentCreateRequest("원글2", null),
            testUser
        );

        CommentCreateResponse reply1_1 = commentService.createComment(
            testProduct.getId(),
            new CommentCreateRequest("원글1의 답글", root1.commentId()),
            testUser
        );

        CommentCreateResponse reply2_1 = commentService.createComment(
            testProduct.getId(),
            new CommentCreateRequest("원글2의 답글", root2.commentId()),
            testUser
        );

        // then - 부모-자식 관계가 올바르게 유지되는지 확인
        CommentListResponse response = commentService.getCommentsByProduct(
            testProduct.getId(),
            new CommentListRequest(1, 20),
            testUser
        );

        List<com.a306.osm.domain.comment.dto.response.CommentResponse> comments = response.comments();

        assertAll(
            () -> assertThat(comments).hasSize(4),
            // 원글1과 그 답글이 연속으로 배치
            () -> assertThat(comments.get(0).content()).isEqualTo("원글1"),
            () -> assertThat(comments.get(1).content()).isEqualTo("원글1의 답글"),
            () -> assertThat(comments.get(1).depth()).isEqualTo(2),
            // 원글2와 그 답글이 연속으로 배치
            () -> assertThat(comments.get(2).content()).isEqualTo("원글2"),
            () -> assertThat(comments.get(3).content()).isEqualTo("원글2의 답글"),
            () -> assertThat(comments.get(3).depth()).isEqualTo(2)
        );
    }

    @Test
    void 댓글_정렬_Repository_직접_조회_테스트() {
        // given - Repository를 통한 직접 데이터 생성
        Comment root1 = createAndSaveRootComment("첫 번째 그룹");
        Comment root2 = createAndSaveRootComment("두 번째 그룹");
        Comment reply1 = createAndSaveReplyComment("첫 번째 그룹 답글", root1);
        Comment root3 = createAndSaveRootComment("세 번째 그룹");

        // when - Repository 직접 조회
        List<Comment> comments = commentRepository.findByProductIdOrderByGroupStructure(
            testProduct.getId()
        );

        // then - 정렬 순서 확인
        assertAll(
            () -> assertThat(comments).hasSize(4),
            () -> assertThat(comments.get(0).getContent()).isEqualTo("첫 번째 그룹"),
            () -> assertThat(comments.get(0).getGroupNo()).isEqualTo(comments.get(1).getGroupNo()),
            () -> assertThat(comments.get(1).getContent()).isEqualTo("첫 번째 그룹 답글"),
            () -> assertThat(comments.get(2).getContent()).isEqualTo("두 번째 그룹"),
            () -> assertThat(comments.get(3).getContent()).isEqualTo("세 번째 그룹"),
            // 그룹 번호가 시간순으로 증가하는지 확인
            () -> assertThat(comments.get(0).getGroupNo()).isLessThan(comments.get(2).getGroupNo()),
            () -> assertThat(comments.get(2).getGroupNo()).isLessThan(comments.get(3).getGroupNo())
        );
    }

    @Test
    void 댓글_페이지네이션_정렬_일관성_테스트() {
        // given - 많은 댓글 생성
        for (int i = 1; i <= 15; i++) {
            commentService.createComment(
                testProduct.getId(),
                new CommentCreateRequest("원글 " + i, null),
                testUser
            );
        }

        // when - 여러 페이지로 나누어 조회
        CommentListResponse page1 = commentService.getCommentsByProduct(
            testProduct.getId(),
            new CommentListRequest(1, 5),
            testUser
        );

        CommentListResponse page2 = commentService.getCommentsByProduct(
            testProduct.getId(),
            new CommentListRequest(2, 5),
            testUser
        );

        // then - 페이지간 순서 일관성 확인
        List<com.a306.osm.domain.comment.dto.response.CommentResponse> page1Comments = page1.comments();
        List<com.a306.osm.domain.comment.dto.response.CommentResponse> page2Comments = page2.comments();

        assertAll(
            () -> assertThat(page1Comments).hasSize(5),
            () -> assertThat(page2Comments).hasSize(5),
            () -> assertThat(page1Comments.get(0).content()).isEqualTo("원글 1"),
            () -> assertThat(page1Comments.get(4).content()).isEqualTo("원글 5"),
            () -> assertThat(page2Comments.get(0).content()).isEqualTo("원글 6"),
            () -> assertThat(page2Comments.get(4).content()).isEqualTo("원글 10")
        );
    }

    private School createAndSaveTestSchool() {
        School school = School.builder()
            .id(1)
            .name("테스트 학교")
            .city("서울")
            .boolMiddle(false)
            .build();
        return schoolRepository.save(school);
    }

    private User createAndSaveTestUser(String nickname) {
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
            .school(testSchool)
            .build();
        return userRepository.save(user);
    }

    private Product createAndSaveTestProduct(String title) {
        Product product = Product.builder()
            .name(title)
            .text("테스트 상품 설명")
            .imageUrls(Collections.emptyList())
            .type(TradeType.ITEM)
            .category(ProductCategory.BOOKS)
            .price(10000)
            .user(testUser)
            .build();
        return productRepository.save(product);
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
}
