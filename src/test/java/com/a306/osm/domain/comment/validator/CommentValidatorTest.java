package com.a306.osm.domain.comment.validator;

import com.a306.osm.domain.comment.dto.request.CommentCreateRequest;
import com.a306.osm.domain.comment.dto.request.CommentUpdateRequest;
import com.a306.osm.domain.comment.entity.Comment;
import com.a306.osm.domain.comment.repository.CommentRepository;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.product.repository.ProductRepository;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.global.constants.ProductCategory;
import com.a306.osm.global.exception.BusinessException;
import java.util.Optional;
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
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CommentValidatorTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CommentRepository commentRepository;

    @InjectMocks
    private CommentValidator commentValidator;

    private User testUser;
    private Product testProduct;
    private Comment testComment;

    @BeforeEach
    void setUp() {
        testUser = createTestUser(1, "testuser", 1);
        testProduct = createTestProduct(1, "테스트 상품", testUser);
        testComment = createTestComment(1, "테스트 댓글", testUser, testProduct);
    }

    @ParameterizedTest
    @MethodSource("페이지네이션_유효성_검증_데이터")
    void 페이지네이션_파라미터_유효성_검증(int page, int size, boolean shouldThrow, String expectedMessage) {
        if (shouldThrow) {
            assertThatThrownBy(() -> commentValidator.validatePaginationParams(page, size))
                    .isInstanceOf(BusinessException.class);
        } else {
            commentValidator.validatePaginationParams(page, size);
        }
    }

    static Stream<Arguments> 페이지네이션_유효성_검증_데이터() {
        return Stream.of(
                Arguments.of(1, 10, false, null),
                Arguments.of(10, 20, false, null),
                Arguments.of(0, 10, true, "page는 1 이상이어야 합니다."),
                Arguments.of(1, 0, true, "size는 1 이상이어야 합니다."),
                Arguments.of(1, -1, true, "size는 1 이상이어야 합니다."),
                Arguments.of(1, 101, true, "size는 100 이하여야 합니다.")
        );
    }

    @Test
    void 상품_존재_검증_성공() {
        // given
        when(productRepository.findById(1)).thenReturn(Optional.of(testProduct));

        // when
        Product result = commentValidator.validateProductForComment(1);

        // then
        assertThat(result).isEqualTo(testProduct);
    }

    @Test
    void 상품_존재_검증_실패() {
        // when & then
        assertThatThrownBy(() -> commentValidator.validateProductForComment(1))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void 댓글_존재_검증_성공() {
        // given
        when(commentRepository.findById(1)).thenReturn(Optional.of(testComment));

        // when
        Comment result = commentValidator.validateCommentExists(1);

        // then
        assertThat(result).isEqualTo(testComment);
    }

    @Test
    void 댓글_존재_검증_실패() {
        // when & then
        assertThatThrownBy(() -> commentValidator.validateCommentExists(1))
                .isInstanceOf(BusinessException.class);
    }

//    @ParameterizedTest
//    @MethodSource("댓글_작성_권한_검증_데이터")
//    void 댓글_작성_권한_검증(int userSchoolId, int productSchoolId, boolean shouldThrow) {
//        // given
//        User user = createTestUser(1, "testuser", userSchoolId);
//        User productOwner = createTestUser(2, "productOwner", productSchoolId);
//        Product product = createTestProduct(1, "테스트 상품", productOwner);
//        CommentCreateRequest request = new CommentCreateRequest("테스트 댓글", null);
//
//        // when & then
//        if (shouldThrow) {
//            assertThatThrownBy(() -> commentValidator.validateCommentCreation(request, user, product))
//                    .isInstanceOf(BusinessException.class);
//        } else {
//            commentValidator.validateCommentCreation(request, user, product);
//        }
//    }

    static Stream<Arguments> 댓글_작성_권한_검증_데이터() {
        return Stream.of(
                Arguments.of(1, 1, false), // 같은 학교
                Arguments.of(1, 2, true),  // 다른 학교
                Arguments.of(2, 1, true)   // 다른 학교
        );
    }

    @Test
    void 부모_댓글_검증_성공() {
        // given
        when(commentRepository.findById(1)).thenReturn(Optional.of(testComment));

        // when
        Comment result = commentValidator.validateParentComment(1, testProduct);

        // then
        assertThat(result).isEqualTo(testComment);
    }

    @Test
    void 부모_댓글_다른_상품_검증_실패() {
        // given
        Product otherProduct = createTestProduct(2, "다른 상품", testUser);
        Comment commentOfOtherProduct = createTestComment(1, "다른 상품 댓글", testUser, otherProduct);
        when(commentRepository.findById(1)).thenReturn(Optional.of(commentOfOtherProduct));

        // when & then
        assertThatThrownBy(() -> commentValidator.validateParentComment(1, testProduct))
                .isInstanceOf(BusinessException.class);
    }

//    @Test
//    void 댓글_수정_권한_검증_성공() {
//        // given
//        CommentUpdateRequest request = new CommentUpdateRequest("수정된 댓글");
//        when(commentRepository.findById(1)).thenReturn(Optional.of(testComment));
//
//        // when & then
//        commentValidator.validateCommentUpdate(1, request, testUser);
//    }

    @Test
    void 댓글_수정_권한_검증_실패() {
        // given
        User otherUser = createTestUser(2, "otheruser", 1);
        CommentUpdateRequest request = new CommentUpdateRequest("수정된 댓글");
        when(commentRepository.findById(1)).thenReturn(Optional.of(testComment));

        // when & then
        assertThatThrownBy(() -> commentValidator.validateCommentUpdate(1, request, otherUser))
                .isInstanceOf(BusinessException.class);
    }

    @ParameterizedTest
    @MethodSource("댓글_삭제_권한_검증_데이터")
    void 댓글_삭제_권한_검증(int commentUserId, int productUserId, int requestUserId, boolean shouldThrow) {
        // given
        User commentUser = createTestUser(commentUserId, "commentUser", 1);
        User productUser = createTestUser(productUserId, "productUser", 1);
        User requestUser = createTestUser(requestUserId, "requestUser", 1);

        Product product = createTestProduct(1, "테스트 상품", productUser);
        Comment comment = createTestComment(1, "테스트 댓글", commentUser, product);

        // when & then
        if (shouldThrow) {
            assertThatThrownBy(() -> commentValidator.validateCommentDeletePermission(comment, requestUser))
                    .isInstanceOf(BusinessException.class);
        } else {
            commentValidator.validateCommentDeletePermission(comment, requestUser);
        }
    }

    static Stream<Arguments> 댓글_삭제_권한_검증_데이터() {
        return Stream.of(
                Arguments.of(1, 2, 1, false), // 댓글 작성자
                Arguments.of(1, 2, 2, false), // 상품 소유자
                Arguments.of(1, 2, 3, true),  // 권한 없는 사용자
                Arguments.of(2, 1, 1, false), // 상품 소유자
                Arguments.of(2, 1, 2, false), // 댓글 작성자
                Arguments.of(2, 1, 3, true)   // 권한 없는 사용자
        );
    }

    private User createTestUser(int id, String nickname, int schoolId) {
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
                .school(createTestSchool(schoolId))
                .build();
        setEntityId(user, id);
        return user;
    }

    private Product createTestProduct(int id, String title, User user) {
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
        return comment;
    }

    private com.a306.osm.domain.school.entity.School createTestSchool(int schoolId) {
        com.a306.osm.domain.school.entity.School school = com.a306.osm.domain.school.entity.School.builder()
                .name("테스트학교")
                .city("테스트시")
                .boolMiddle(false)
                .build();
        setEntityId(school, schoolId);
        return school;
    }

    private void setEntityId(Object entity, int id) {
        try {
            java.lang.reflect.Field idField;
            if (entity instanceof com.a306.osm.domain.school.entity.School) {
                idField = entity.getClass().getDeclaredField("id");
            } else {
                idField = entity.getClass().getSuperclass().getDeclaredField("id");
            }
            idField.setAccessible(true);
            idField.set(entity, id);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set entity id", e);
        }
    }
}
