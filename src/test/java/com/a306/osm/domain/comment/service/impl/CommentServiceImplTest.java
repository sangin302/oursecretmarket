package com.a306.osm.domain.comment.service.impl;

import com.a306.osm.domain.comment.dto.request.CommentCreateRequest;
import com.a306.osm.domain.comment.dto.request.CommentListRequest;
import com.a306.osm.domain.comment.dto.request.CommentUpdateRequest;
import com.a306.osm.domain.comment.dto.response.CommentCreateResponse;
import com.a306.osm.domain.comment.dto.response.CommentListResponse;
import com.a306.osm.domain.comment.dto.response.CommentUpdateResponse;
import com.a306.osm.domain.comment.entity.Comment;
import com.a306.osm.domain.comment.mapper.CommentMapper;
import com.a306.osm.domain.comment.repository.CommentRepository;
import com.a306.osm.domain.comment.validator.CommentValidator;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.global.constants.ProductCategory;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommentServiceImplTest {

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private CommentValidator commentValidator;

    @Mock
    private CommentMapper commentMapper;

    @InjectMocks
    private CommentServiceImpl commentService;

    private User testUser;
    private Product testProduct;
    private Comment testComment;
    private CommentListRequest listRequest;

    @BeforeEach
    void setUp() {
        testUser = createTestUser(1, "testuser");
        testProduct = createTestProduct(1, "테스트 상품");
        testComment = createTestComment(1, "테스트 댓글");
        listRequest = new CommentListRequest(0, 10);
    }

    @Test
    void 댓글_목록_조회_성공() {
        // given
        List<Comment> comments = Arrays.asList(testComment);
        long totalCount = 1L;
        CommentListResponse expectedResponse = createCommentListResponse();

        when(commentRepository.findByProductIdWithOffset(1, 0, 10)).thenReturn(comments);
        when(commentRepository.countByProductId(1)).thenReturn(totalCount);
        when(commentMapper.toCommentListResponse(comments, testUser, 0, 10, totalCount))
                .thenReturn(expectedResponse);

        // when
        CommentListResponse response = commentService.getCommentsByProduct(1, listRequest, testUser);

        // then
        assertAll(
                () -> assertThat(response).isEqualTo(expectedResponse),
                () -> verify(commentValidator).validatePaginationParams(0, 10),
                () -> verify(commentValidator).validateProductForComment(1),
                () -> verify(commentRepository).findByProductIdWithOffset(1, 0, 10),
                () -> verify(commentRepository).countByProductId(1)
        );
    }

    @ParameterizedTest
    @MethodSource("댓글_목록_조회_페이지네이션_데이터")
    void 댓글_목록_조회_페이지네이션_테스트(int offset, int limit, int expectedCommentsSize) {
        // given
        List<Comment> comments = Collections.nCopies(expectedCommentsSize, testComment);
        CommentListRequest request = new CommentListRequest(offset, limit);
        CommentListResponse expectedResponse = createCommentListResponse();

        when(commentRepository.findByProductIdWithOffset(1, offset, limit)).thenReturn(comments);
        when(commentRepository.countByProductId(1)).thenReturn(100L);
        when(commentMapper.toCommentListResponse(any(), any(), anyInt(), anyInt(), anyLong()))
                .thenReturn(expectedResponse);

        // when
        CommentListResponse response = commentService.getCommentsByProduct(1, request, testUser);

        // then
        assertAll(
                () -> assertThat(response).isEqualTo(expectedResponse),
                () -> verify(commentRepository).findByProductIdWithOffset(1, offset, limit),
                () -> verify(commentRepository).countByProductId(1)
        );
    }

    static Stream<Arguments> 댓글_목록_조회_페이지네이션_데이터() {
        return Stream.of(
                Arguments.of(0, 10, 10),   // 첫 페이지
                Arguments.of(10, 10, 10),  // 두 번째 페이지
                Arguments.of(90, 10, 10),  // 마지막 페이지
                Arguments.of(0, 5, 5),     // 작은 사이즈
                Arguments.of(0, 50, 50)    // 큰 사이즈
        );
    }

    @Test
    void 원글_댓글_작성_성공() {
        // given
        CommentCreateRequest request = new CommentCreateRequest("새 댓글", null);
        Comment mockSavedComment = mock(Comment.class);
        CommentCreateResponse expectedResponse = new CommentCreateResponse(2, LocalDateTime.now());

        when(commentValidator.validateProductForComment(1)).thenReturn(testProduct);
        when(commentMapper.fromCreateRequest(request, testUser, testProduct)).thenReturn(mockSavedComment);
        when(commentRepository.save(mockSavedComment)).thenReturn(mockSavedComment);
        when(mockSavedComment.getId()).thenReturn(2);
        when(commentMapper.toCommentCreateResponse(mockSavedComment)).thenReturn(expectedResponse);

        // when
        CommentCreateResponse response = commentService.createComment(1, request, testUser);

        // then
        assertAll(
                () -> assertThat(response).isEqualTo(expectedResponse),
                () -> verify(commentValidator).validateProductForComment(1),
                () -> verify(commentValidator).validateCommentCreation(request, testUser, testProduct),
                () -> verify(commentRepository).save(mockSavedComment),
                () -> verify(mockSavedComment).setGroupNo(2)
        );
    }

    @Test
    void 답글_댓글_작성_성공() {
        // given
        CommentCreateRequest request = new CommentCreateRequest("답글 댓글", 1);
        Comment parentComment = createTestComment(1, "부모 댓글");
        Comment savedReplyComment = createTestComment(2, "답글 댓글");
        CommentCreateResponse expectedResponse = new CommentCreateResponse(2, LocalDateTime.now());

        when(commentValidator.validateProductForComment(1)).thenReturn(testProduct);
        when(commentValidator.validateParentComment(1, testProduct)).thenReturn(parentComment);
        when(commentRepository.incrementGroupOrderAfter(anyInt(), anyInt())).thenReturn(1);
        when(commentMapper.fromCreateRequestAsReply(request, testUser, testProduct, parentComment))
                .thenReturn(savedReplyComment);
        when(commentRepository.save(savedReplyComment)).thenReturn(savedReplyComment);
        when(commentMapper.toCommentCreateResponse(savedReplyComment)).thenReturn(expectedResponse);

        // when
        CommentCreateResponse response = commentService.createComment(1, request, testUser);

        // then
        assertAll(
                () -> assertThat(response).isEqualTo(expectedResponse),
                () -> verify(commentValidator).validateParentComment(1, testProduct),
                () -> verify(commentRepository).incrementGroupOrderAfter(anyInt(), anyInt()),
                () -> verify(commentRepository).save(savedReplyComment)
        );
    }

    @Test
    void 댓글_수정_성공() {
        // given
        CommentUpdateRequest request = new CommentUpdateRequest("수정된 댓글");
        CommentUpdateResponse expectedResponse = new CommentUpdateResponse(1, LocalDateTime.now());
        Comment mockComment = mock(Comment.class);

        when(commentValidator.validateCommentExists(1)).thenReturn(mockComment);
        when(commentMapper.toCommentUpdateResponse(mockComment)).thenReturn(expectedResponse);

        // when
        CommentUpdateResponse response = commentService.updateComment(1, request, testUser);

        // then
        assertAll(
                () -> assertThat(response).isEqualTo(expectedResponse),
                () -> verify(commentValidator).validateCommentUpdate(1, request, testUser),
                () -> verify(commentValidator).validateCommentExists(1),
                () -> verify(mockComment).updateContent("수정된 댓글")
        );
    }

    @ParameterizedTest
    @MethodSource("댓글_삭제_시나리오_데이터")
    void 댓글_삭제_시나리오_테스트(boolean hasReplies, String expectedContent, int expectedDeleteCalls) {
        // given
        List<Comment> replies = hasReplies ? Arrays.asList(createTestComment(2, "답글")) : Collections.emptyList();
        Comment mockComment = mock(Comment.class);

        when(commentValidator.validateCommentExists(1)).thenReturn(mockComment);
        when(commentRepository.findRepliesByGroupNoAndParentDepth(anyInt(), anyInt())).thenReturn(replies);

        // when
        commentService.deleteComment(1, testUser);

        // then
        assertAll(
                () -> verify(commentValidator).validateCommentExists(1),
                () -> verify(commentValidator).validateCommentDeletePermission(mockComment, testUser),
                () -> verify(commentRepository).findRepliesByGroupNoAndParentDepth(anyInt(), anyInt()),
                () -> verify(commentRepository, times(expectedDeleteCalls)).delete(mockComment)
        );

        if (hasReplies) {
            verify(mockComment).updateContent("삭제된 댓글입니다.");
        }
    }

    static Stream<Arguments> 댓글_삭제_시나리오_데이터() {
        return Stream.of(
                Arguments.of(true, "삭제된 댓글입니다.", 0),   // 답글이 있는 경우 - 소프트 삭제
                Arguments.of(false, null, 1)                // 답글이 없는 경우 - 물리적 삭제
        );
    }

    @Test
    void 댓글_삭제_답글_없음_물리적_삭제() {
        // given
        Comment mockComment = mock(Comment.class);

        when(commentValidator.validateCommentExists(1)).thenReturn(mockComment);
        when(commentRepository.findRepliesByGroupNoAndParentDepth(anyInt(), anyInt()))
                .thenReturn(Collections.emptyList());

        // when
        commentService.deleteComment(1, testUser);

        // then
        assertAll(
                () -> verify(commentRepository).delete(mockComment),
                () -> verify(mockComment, times(0)).updateContent(any())
        );
    }

    @Test
    void 댓글_삭제_답글_있음_소프트_삭제() {
        // given
        List<Comment> replies = Arrays.asList(createTestComment(2, "답글"));
        Comment mockComment = mock(Comment.class);

        when(commentValidator.validateCommentExists(1)).thenReturn(mockComment);
        when(commentRepository.findRepliesByGroupNoAndParentDepth(anyInt(), anyInt())).thenReturn(replies);

        // when
        commentService.deleteComment(1, testUser);

        // then
        assertAll(
                () -> verify(mockComment).updateContent("삭제된 댓글입니다."),
                () -> verify(commentRepository, times(0)).delete(mockComment)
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

    private Comment createTestComment(int id, String content) {
        Comment comment = Comment.createRootComment(content, testUser.getNickname(), testUser, testProduct);
        setEntityId(comment, id);
        comment.setGroupNo(id);
        return comment;
    }

    private CommentListResponse createCommentListResponse() {
        return new CommentListResponse(
                Collections.emptyList(),
                new CommentListResponse.PaginationInfo(0, 0, 0L, false)
        );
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
}
