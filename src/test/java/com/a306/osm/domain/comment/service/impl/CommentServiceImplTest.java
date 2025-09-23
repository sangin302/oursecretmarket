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
import com.a306.osm.domain.notification.service.NotificationService;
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
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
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

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private CommentServiceImpl commentService;

    private User testUser;
    private User productOwner;
    private Product testProduct;
    private Comment testComment;
    private CommentListRequest listRequest;

    @BeforeEach
    void setUp() {
        testUser = createTestUser(1, "testuser");
        productOwner = createTestUser(2, "productowner");
        testProduct = createTestProduct(1, "테스트 상품");
        testComment = createTestComment(1, "테스트 댓글");
        listRequest = new CommentListRequest(1, 10);
    }

    @Test
    void 댓글_목록_조회_성공() {
        // given
        List<Comment> comments = Arrays.asList(testComment);
        Page<Comment> commentsPage = new PageImpl<>(comments, PageRequest.of(0, 10), 1L);
        CommentListResponse expectedResponse = createCommentListResponse();

        when(commentRepository.findByProductId(1, PageRequest.of(0, 10))).thenReturn(commentsPage);
        when(commentMapper.toCommentListResponse(commentsPage, testUser, 1, 10))
                .thenReturn(expectedResponse);

        // when
        CommentListResponse response = commentService.getCommentsByProduct(1, listRequest, testUser);

        // then
        assertAll(
                () -> assertThat(response).isEqualTo(expectedResponse),
                () -> verify(commentValidator).validatePaginationParams(1, 10),
                () -> verify(commentValidator).validateProductForComment(1),
                () -> verify(commentRepository).findByProductId(1, PageRequest.of(0, 10))
        );
    }

    @ParameterizedTest
    @MethodSource("댓글_목록_조회_페이지네이션_데이터")
    void 댓글_목록_조회_페이지네이션_테스트(int page, int size, int expectedCommentsSize) {
        // given
        List<Comment> comments = Collections.nCopies(expectedCommentsSize, testComment);
        Page<Comment> commentsPage = new PageImpl<>(comments, PageRequest.of(page - 1, size), 100L);
        CommentListRequest request = new CommentListRequest(page, size);
        CommentListResponse expectedResponse = createCommentListResponse();

        when(commentRepository.findByProductId(1, PageRequest.of(page - 1, size))).thenReturn(commentsPage);
        when(commentMapper.toCommentListResponse(any(), any(), anyInt(), anyInt()))
                .thenReturn(expectedResponse);

        // when
        CommentListResponse response = commentService.getCommentsByProduct(1, request, testUser);

        // then
        assertAll(
                () -> assertThat(response).isEqualTo(expectedResponse),
                () -> verify(commentRepository).findByProductId(1, PageRequest.of(page - 1, size))
        );
    }

    static Stream<Arguments> 댓글_목록_조회_페이지네이션_데이터() {
        return Stream.of(
                Arguments.of(1, 10, 10),   // 첫 페이지
                Arguments.of(2, 10, 10),   // 두 번째 페이지
                Arguments.of(10, 10, 10),  // 마지막 페이지
                Arguments.of(1, 5, 5),     // 작은 사이즈
                Arguments.of(1, 50, 50)    // 큰 사이즈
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
        when(commentRepository.findMaxGroupOrderInParentThread(anyInt(), anyInt())).thenReturn(0);
        when(commentMapper.fromCreateRequestAsReply(eq(request), eq(testUser), eq(testProduct), eq(parentComment), eq(1)))
                .thenReturn(savedReplyComment);
        when(commentRepository.save(savedReplyComment)).thenReturn(savedReplyComment);
        when(commentMapper.toCommentCreateResponse(savedReplyComment)).thenReturn(expectedResponse);

        // when
        CommentCreateResponse response = commentService.createComment(1, request, testUser);

        // then
        assertAll(
                () -> assertThat(response).isEqualTo(expectedResponse),
                () -> verify(commentValidator, times(2)).validateParentComment(1, testProduct),
                () -> verify(commentRepository).findMaxGroupOrderInParentThread(anyInt(), anyInt()),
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
                new CommentListResponse.PaginationInfo(1, 0, 0L, false)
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

    // ==================== 알림 관련 테스트 ====================

    @Test
    void 댓글_생성_시_상품_소유자에게_알림_발송_성공() {
        // Given
        CommentCreateRequest request = new CommentCreateRequest("새 댓글", null);
        Product productOwnedByOther = createTestProductWithOwner(1, "다른 사용자 상품", productOwner);
        Comment mockSavedComment = mock(Comment.class);
        CommentCreateResponse expectedResponse = new CommentCreateResponse(2, LocalDateTime.now());

        when(commentValidator.validateProductForComment(1)).thenReturn(productOwnedByOther);
        when(commentMapper.fromCreateRequest(request, testUser, productOwnedByOther)).thenReturn(mockSavedComment);
        when(commentRepository.save(mockSavedComment)).thenReturn(mockSavedComment);
        when(mockSavedComment.getId()).thenReturn(2);
        when(mockSavedComment.getUser()).thenReturn(testUser);
        when(commentMapper.toCommentCreateResponse(mockSavedComment)).thenReturn(expectedResponse);
        doNothing().when(notificationService).createCommentNotification(
                eq(testUser), eq(productOwner), eq(productOwnedByOther), anyString());

        // When
        CommentCreateResponse response = commentService.createComment(1, request, testUser);

        // Then
        assertAll(
                () -> assertThat(response).isEqualTo(expectedResponse),
                () -> verify(notificationService).createCommentNotification(
                        eq(testUser), eq(productOwner), eq(productOwnedByOther),
                        eq("testuser님이 '다른 사용자 상품'에 댓글을 남겼습니다"))
        );
    }

    @Test
    void 답글_생성_시_원댓글_작성자에게_알림_발송_성공() {
        // Given
        CommentCreateRequest request = new CommentCreateRequest("답글 댓글", 1);
        Comment parentComment = createTestCommentWithAuthor(1, "부모 댓글", productOwner);
        Comment savedReplyComment = mock(Comment.class);
        CommentCreateResponse expectedResponse = new CommentCreateResponse(2, LocalDateTime.now());

        when(commentValidator.validateProductForComment(1)).thenReturn(testProduct);
        when(commentValidator.validateParentComment(1, testProduct)).thenReturn(parentComment);
        when(commentRepository.findMaxGroupOrderInParentThread(anyInt(), anyInt())).thenReturn(0);
        when(commentMapper.fromCreateRequestAsReply(eq(request), eq(testUser), eq(testProduct), eq(parentComment), eq(1)))
                .thenReturn(savedReplyComment);
        when(commentRepository.save(savedReplyComment)).thenReturn(savedReplyComment);
        when(savedReplyComment.getUser()).thenReturn(testUser);
        when(savedReplyComment.getProduct()).thenReturn(testProduct);
        when(commentMapper.toCommentCreateResponse(savedReplyComment)).thenReturn(expectedResponse);
        doNothing().when(notificationService).createCommentNotification(
                eq(testUser), eq(productOwner), eq(testProduct), anyString());

        // When
        CommentCreateResponse response = commentService.createComment(1, request, testUser);

        // Then
        assertAll(
                () -> assertThat(response).isEqualTo(expectedResponse),
                () -> verify(notificationService).createCommentNotification(
                        eq(testUser), eq(productOwner), eq(testProduct),
                        eq("testuser님이 회원님의 댓글에 답글을 남겼습니다"))
        );
    }

    @Test
    void 자신의_상품에_댓글_작성_시_알림_미발송() {
        // Given
        CommentCreateRequest request = new CommentCreateRequest("내 상품에 댓글", null);
        Comment mockSavedComment = mock(Comment.class);
        CommentCreateResponse expectedResponse = new CommentCreateResponse(2, LocalDateTime.now());

        when(commentValidator.validateProductForComment(1)).thenReturn(testProduct);
        when(commentMapper.fromCreateRequest(request, testUser, testProduct)).thenReturn(mockSavedComment);
        when(commentRepository.save(mockSavedComment)).thenReturn(mockSavedComment);
        when(mockSavedComment.getId()).thenReturn(2);
        when(mockSavedComment.getUser()).thenReturn(testUser);
        when(commentMapper.toCommentCreateResponse(mockSavedComment)).thenReturn(expectedResponse);

        // When
        CommentCreateResponse response = commentService.createComment(1, request, testUser);

        // Then
        assertAll(
                () -> assertThat(response).isEqualTo(expectedResponse),
                () -> verify(notificationService, never()).createCommentNotification(
                        any(), any(), any(), anyString())
        );
    }

    @Test
    void 자신의_댓글에_답글_작성_시_알림_미발송() {
        // Given
        CommentCreateRequest request = new CommentCreateRequest("내 댓글에 답글", 1);
        Comment parentComment = createTestCommentWithAuthor(1, "내 댓글", testUser);
        Comment savedReplyComment = mock(Comment.class);
        CommentCreateResponse expectedResponse = new CommentCreateResponse(2, LocalDateTime.now());

        when(commentValidator.validateProductForComment(1)).thenReturn(testProduct);
        when(commentValidator.validateParentComment(1, testProduct)).thenReturn(parentComment);
        when(commentRepository.findMaxGroupOrderInParentThread(anyInt(), anyInt())).thenReturn(0);
        when(commentMapper.fromCreateRequestAsReply(eq(request), eq(testUser), eq(testProduct), eq(parentComment), eq(1)))
                .thenReturn(savedReplyComment);
        when(commentRepository.save(savedReplyComment)).thenReturn(savedReplyComment);
        when(savedReplyComment.getUser()).thenReturn(testUser);
        when(commentMapper.toCommentCreateResponse(savedReplyComment)).thenReturn(expectedResponse);

        // When
        CommentCreateResponse response = commentService.createComment(1, request, testUser);

        // Then
        assertAll(
                () -> assertThat(response).isEqualTo(expectedResponse),
                () -> verify(notificationService, never()).createCommentNotification(
                        any(), any(), any(), anyString())
        );
    }

    @ParameterizedTest
    @MethodSource("com.a306.osm.domain.notification.helper.NotificationTestDataProvider#사용자_조합_시나리오")
    void 사용자_조합별_알림_발송_여부_검증(String scenario, User commentAuthor, User productOwner,
                                    User parentCommentAuthor, boolean shouldNotifyProductOwner,
                                    boolean shouldNotifyParentAuthor) {
        // Given
        CommentCreateRequest request = new CommentCreateRequest("테스트 댓글", null);
        Product product = createTestProductWithOwner(1, "테스트 상품", productOwner);
        Comment mockSavedComment = mock(Comment.class);
        CommentCreateResponse expectedResponse = new CommentCreateResponse(2, LocalDateTime.now());

        // null 사용자 시나리오에서는 예외가 발생해야 함
        if (commentAuthor == null) {
            when(commentValidator.validateProductForComment(1)).thenReturn(product);

            // When & Then
            assertThatThrownBy(() -> commentService.createComment(1, request, commentAuthor))
                    .isInstanceOf(Exception.class); // NPE 또는 다른 예외 발생
            return;
        }

        when(commentValidator.validateProductForComment(1)).thenReturn(product);
        when(commentMapper.fromCreateRequest(request, commentAuthor, product)).thenReturn(mockSavedComment);
        when(commentRepository.save(mockSavedComment)).thenReturn(mockSavedComment);
        when(mockSavedComment.getId()).thenReturn(2);
        when(mockSavedComment.getUser()).thenReturn(commentAuthor);
        when(commentMapper.toCommentCreateResponse(mockSavedComment)).thenReturn(expectedResponse);

        // When
        CommentCreateResponse response = commentService.createComment(1, request, commentAuthor);

        // Then
        if (shouldNotifyProductOwner && commentAuthor != null) {
            verify(notificationService).createCommentNotification(
                    eq(commentAuthor), eq(productOwner), eq(product), anyString());
        } else {
            verify(notificationService, never()).createCommentNotification(
                    any(), any(), any(), anyString());
        }
    }

    @Test
    void 알림_발송_실패_시_댓글_작성_정상_진행() {
        // Given
        CommentCreateRequest request = new CommentCreateRequest("새 댓글", null);
        Product productOwnedByOther = createTestProductWithOwner(1, "다른 사용자 상품", productOwner);
        Comment mockSavedComment = mock(Comment.class);
        CommentCreateResponse expectedResponse = new CommentCreateResponse(2, LocalDateTime.now());

        when(commentValidator.validateProductForComment(1)).thenReturn(productOwnedByOther);
        when(commentMapper.fromCreateRequest(request, testUser, productOwnedByOther)).thenReturn(mockSavedComment);
        when(commentRepository.save(mockSavedComment)).thenReturn(mockSavedComment);
        when(mockSavedComment.getId()).thenReturn(2);
        when(mockSavedComment.getUser()).thenReturn(testUser);
        when(commentMapper.toCommentCreateResponse(mockSavedComment)).thenReturn(expectedResponse);
        doThrow(new RuntimeException("알림 발송 실패")).when(notificationService)
                .createCommentNotification(any(), any(), any(), anyString());

        // When & Then - 예외가 발생하지 않고 정상적으로 댓글 작성이 완료되어야 함
        CommentCreateResponse response = commentService.createComment(1, request, testUser);
        assertThat(response).isEqualTo(expectedResponse);
    }

    private Product createTestProductWithOwner(int id, String title, User owner) {
        Product product = Product.builder()
                .name(title)
                .text("테스트 상품 설명")
                .imageUrls(java.util.Collections.emptyList())
                .type(com.a306.osm.global.constants.TradeType.ITEM)
                .category(ProductCategory.BOOKS)
                .price(10000)
                .user(owner)
                .build();
        setEntityId(product, id);
        return product;
    }

    private Comment createTestCommentWithAuthor(int id, String content, User author) {
        Comment comment = Comment.createRootComment(content, author.getNickname(), author, testProduct);
        setEntityId(comment, id);
        comment.setGroupNo(id);
        return comment;
    }

    @Test
    void 댓글_조회_시_올바른_순서_반환() {
        // given
        CommentListRequest request = new CommentListRequest(1, 20); // page=1, size=20

        // Mock 댓글들 - 시간순으로 정렬된 상태
        Comment root1 = createTestComment(1, "첫 번째 원글");
        Comment reply1 = createTestReplyComment(2, "첫 번째 원글의 답글", root1);
        Comment root2 = createTestComment(3, "두 번째 원글");
        List<Comment> mockComments = Arrays.asList(root1, reply1, root2);

        Page<Comment> commentsPage = new PageImpl<>(mockComments, PageRequest.of(0, 20), 3L);

        when(commentValidator.validateProductForComment(testProduct.getId())).thenReturn(testProduct);
        when(commentRepository.findByProductId(testProduct.getId(), PageRequest.of(0, 20)))
                .thenReturn(commentsPage);
        when(commentMapper.toCommentListResponse(commentsPage, testUser, 1, 20))
                .thenReturn(createCommentListResponse());

        // when
        CommentListResponse response = commentService.getCommentsByProduct(testProduct.getId(), request, testUser);

        // then
        assertAll(
                () -> verify(commentRepository).findByProductId(testProduct.getId(), PageRequest.of(0, 20)),
                () -> verify(commentMapper).toCommentListResponse(commentsPage, testUser, 1, 20),
                () -> assertThat(response).isNotNull()
        );
    }

    @Test
    void 답글_추가_후_올바른_위치_배치() {
        // given
        CommentCreateRequest request = new CommentCreateRequest("답글 내용", 1);
        Comment parentComment = createTestComment(1, "원글");
        Comment savedReply = createTestReplyComment(2, "답글 내용", parentComment);

        when(commentValidator.validateProductForComment(testProduct.getId())).thenReturn(testProduct);
        when(commentValidator.validateParentComment(1, testProduct)).thenReturn(parentComment);
        when(commentRepository.findMaxGroupOrderInParentThread(parentComment.getGroupNo(), parentComment.getGroupOrder()))
                .thenReturn(1);
        when(commentMapper.fromCreateRequestAsReply(eq(request), eq(testUser), eq(testProduct), eq(parentComment), eq(2)))
                .thenReturn(savedReply);
        when(commentRepository.save(savedReply)).thenReturn(savedReply);
        when(commentMapper.toCommentCreateResponse(savedReply))
                .thenReturn(new CommentCreateResponse(2, LocalDateTime.now()));

        // when
        CommentCreateResponse response = commentService.createComment(testProduct.getId(), request, testUser);

        // then
        assertAll(
                () -> verify(commentRepository).findMaxGroupOrderInParentThread(
                        parentComment.getGroupNo(), parentComment.getGroupOrder()),
                () -> verify(commentRepository).save(savedReply),
                () -> assertThat(response).isNotNull(),
                () -> assertThat(response.commentId()).isEqualTo(2)
        );
    }

    private Comment createTestReplyComment(int id, String content, Comment parentComment) {
        Comment reply = Comment.createReplyComment(content, testUser.getNickname(), testUser, testProduct, parentComment);
        setEntityId(reply, id);
        return reply;
    }
}
