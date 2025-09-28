package com.a306.osm.domain.comment.validator;

import com.a306.osm.domain.comment.dto.request.CommentCreateRequest;
import com.a306.osm.domain.comment.dto.request.CommentUpdateRequest;
import com.a306.osm.domain.comment.entity.Comment;
import com.a306.osm.domain.comment.repository.CommentRepository;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.product.repository.ProductRepository;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.global.client.profanity.dto.ContentFilterResponse;
import com.a306.osm.global.client.profanity.service.ProfanityDetectionService;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class CommentValidator {

    private static final String LOG_PREFIX = "[CommentValidator] ";
    private static final String PROFANITY_PATTERN = ".*[욕설|금칙어].*";
    private static final int MAX_DEPTH = 20;
    private static final int MAX_GROUP_ORDER = 20;
    private static final int MAX_CONSECUTIVE_COMMENTS = 30;
    private static final int SPAM_CHECK_MINUTES = 1;

    private final CommentRepository commentRepository;
    private final ProductRepository productRepository;
    private final ProfanityDetectionService profanityDetectionService;

    public void validateCommentContent(final String content) {
        log.debug("{} 댓글 내용 검증 시작: content length={}", LOG_PREFIX,
            content != null ? content.length() : 0);

        if (!StringUtils.hasText(content)) {
            log.warn("{} 댓글 내용이 비어있음", LOG_PREFIX);
            throw new BusinessException(ErrorCode.COMMENT_CONTENT_REQUIRED);
        }

        // Todo: 필터링 구현중
//        ContentFilterResponse result = profanityDetectionService.detectProfanity("", content);
//
//        if (result.isProfane()) {
//            log.warn("{} 댓글에 욕설/금칙어 감지됨: reason={}, category={}", LOG_PREFIX,
//                    result.profaneReason(), result.profaneCategory());
//            throw new BusinessException(ErrorCode.COMMENT_PROFANITY_DETECTED);
//        }

        if (containsHtmlTags(content)) {
            log.warn("{} 댓글에 HTML 태그 포함됨", LOG_PREFIX);
            throw new BusinessException(ErrorCode.COMMENT_HTML_TAGS_DETECTED);
        }

        log.debug("{} 댓글 내용 검증 완료", LOG_PREFIX);
    }

    public void validateCommentLength(final String content) {
        if (content.trim().length() > 255) {
            log.warn("{} 댓글 내용이 너무 김: length={}", LOG_PREFIX, content.length());
            throw new BusinessException(ErrorCode.COMMENT_CONTENT_TOO_LONG);
        }
        if (content.trim().length() < 1) {
            log.warn("{} 댓글 내용이 너무 짧음", LOG_PREFIX);
            throw new BusinessException(ErrorCode.COMMENT_CONTENT_TOO_SHORT);
        }
    }

    public Comment validateCommentExists(final Integer commentId) {
        log.debug("{} 댓글 존재 확인: commentId={}", LOG_PREFIX, commentId);
        return commentRepository.findById(commentId)
            .orElseThrow(() -> {
                log.warn("{} 댓글을 찾을 수 없음: commentId={}", LOG_PREFIX, commentId);
                return new BusinessException(ErrorCode.COMMENT_NOT_FOUND);
            });
    }

    public void validateCommentEditPermission(final Comment comment, final User currentUser) {
        log.debug("{} 댓글 수정 권한 검증: commentId={}, userId={}",
            LOG_PREFIX, comment.getId(), currentUser.getId());

        if (!comment.canUserModify(currentUser)) {
            log.warn("{} 댓글 수정 권한 없음: commentId={}, userId={}",
                LOG_PREFIX, comment.getId(), currentUser.getId());
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        log.debug("{} 댓글 수정 권한 검증 완료", LOG_PREFIX);
    }

    public void validateCommentDeletePermission(final Comment comment, final User currentUser) {
        log.debug("{} 댓글 삭제 권한 검증: commentId={}, userId={}",
            LOG_PREFIX, comment.getId(), currentUser.getId());

        if (!comment.canUserDelete(currentUser)) {
            log.warn("{} 댓글 삭제 권한 없음: commentId={}, userId={}",
                LOG_PREFIX, comment.getId(), currentUser.getId());
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        log.debug("{} 댓글 삭제 권한 검증 완료", LOG_PREFIX);
    }

    public Product validateProductForComment(final Integer productId) {
        log.debug("{} 상품 댓글 작성 가능 여부 확인: productId={}", LOG_PREFIX, productId);

        Product product = productRepository.findById(productId)
            .orElseThrow(() -> {
                log.warn("{} 상품을 찾을 수 없음: productId={}", LOG_PREFIX, productId);
                return new BusinessException(ErrorCode.PRODUCT_NOT_FOUND_FOR_COMMENT);
            });

        if (!product.canBeModified()) {
            log.warn("{} 댓글 작성 불가능한 상품: productId={}", LOG_PREFIX, productId);
            throw new BusinessException(ErrorCode.COMMENT_NOT_MODIFIABLE);
        }

        log.debug("{} 상품 댓글 작성 가능 검증 완료", LOG_PREFIX);
        return product;
    }

    public void validateProductSchool(final Product product, final User user) {
        log.debug("{} 상품 학교 검증: productId={}, userId={}",
            LOG_PREFIX, product.getId(), user.getId());

        if (!product.getUser().getSchool().getId().equals(user.getSchool().getId())) {
            log.warn("{} 다른 학교 상품에 댓글 작성 시도: productSchoolId={}, userSchoolId={}",
                LOG_PREFIX, product.getUser().getSchool().getId(), user.getSchool().getId());
            throw new BusinessException(ErrorCode.COMMENT_SCHOOL_MISMATCH);
        }
        log.debug("{} 상품 학교 검증 완료", LOG_PREFIX);
    }

    public Comment validateParentComment(final Integer parentId, final Product product) {
        log.debug("{} 부모 댓글 검증: parentId={}, productId={}",
            LOG_PREFIX, parentId, product.getId());

        Comment parentComment = validateCommentExists(parentId);

        if (!parentComment.getProduct().getId().equals(product.getId())) {
            log.warn("{} 부모 댓글이 다른 상품에 속함: parentCommentProductId={}, targetProductId={}",
                LOG_PREFIX, parentComment.getProduct().getId(), product.getId());
            throw new BusinessException(ErrorCode.COMMENT_PRODUCT_MISMATCH);
        }

        log.debug("{} 부모 댓글 검증 완료", LOG_PREFIX);
        return parentComment;
    }

    public void validateReplyDepthLimit(final Comment parentComment) {
        log.debug("{} 답글 깊이 제한 검증: parentDepth={}", LOG_PREFIX, parentComment.getDepth());

        if (parentComment.getDepth() >= MAX_DEPTH) {
            log.warn("{} 답글 깊이 한계 도달: currentDepth={}", LOG_PREFIX, parentComment.getDepth());
            throw new BusinessException(ErrorCode.COMMENT_DEPTH_LIMIT_EXCEEDED);
        }
        log.debug("{} 답글 깊이 제한 검증 완료", LOG_PREFIX);
    }

    public void validateGroupOrderLimit(final Integer groupNo) {
        log.debug("{} 그룹 순서 제한 검증: groupNo={}", LOG_PREFIX, groupNo);

        long count = commentRepository.countByGroupNo(groupNo);
        if (count >= MAX_GROUP_ORDER) {
            log.warn("{} 그룹 순서 한계 도달: groupNo={}", LOG_PREFIX, groupNo);
            throw new BusinessException(ErrorCode.COMMENT_GROUP_ORDER_LIMIT_EXCEEDED);
        }
        log.debug("{} 그룹 순서 제한 검증 완료", LOG_PREFIX);
    }

    public void validatePaginationParams(final Integer page, final Integer size) {
        log.debug("{} 페이지네이션 파라미터 검증: page={}, size={}", LOG_PREFIX, page, size);

        if (page < 1) {
            log.warn("{} 잘못된 페이지 값: page={}", LOG_PREFIX, page);
            throw new BusinessException(ErrorCode.INVALID_PAGE);
        }

        if (size <= 0) {
            log.warn("{} 잘못된 크기 값: size={}", LOG_PREFIX, size);
            throw new BusinessException(ErrorCode.INVALID_SIZE_MIN);
        }

        if (size > 100) {
            log.warn("{} 잘못된 크기 값: size={}", LOG_PREFIX, size);
            throw new BusinessException(ErrorCode.INVALID_SIZE_MAX);
        }
        log.debug("{} 페이지네이션 파라미터 검증 완료", LOG_PREFIX);
    }

    public void validateSpamPattern(final String content, final User user) {
        log.debug("{} 스팸 댓글 패턴 검증: userId={}", LOG_PREFIX, user.getId());

        LocalDateTime recentTime = LocalDateTime.now().minusMinutes(SPAM_CHECK_MINUTES);
        long recentCommentCount = commentRepository.countByUserAndCreatedAtAfter(user, recentTime);

        if (recentCommentCount >= MAX_CONSECUTIVE_COMMENTS) {
            log.warn("{} 연속 댓글 작성 제한 초과: userId={}, recentCount={}",
                LOG_PREFIX, user.getId(), recentCommentCount);
            throw new BusinessException(ErrorCode.COMMENT_SPAM_DETECTED);
        }
        log.debug("{} 스팸 댓글 패턴 검증 완료", LOG_PREFIX);
    }

    public void validateCommentCreation(final CommentCreateRequest request, final User user, final Product product) {
        log.debug("{} 댓글 생성 종합 검증 시작", LOG_PREFIX);

        validateCommentContent(request.content());
        validateCommentLength(request.content());
        validateProductSchool(product, user);

        if (request.parentId() != null) {
            Comment parentComment = validateParentComment(request.parentId(), product);
            validateReplyDepthLimit(parentComment);
            validateGroupOrderLimit(parentComment.getGroupNo());
        }

        validateSpamPattern(request.content(), user);

        log.debug("{} 댓글 생성 종합 검증 완료", LOG_PREFIX);
    }

    public void validateCommentUpdate(final Integer commentId, final CommentUpdateRequest request, final User user) {
        log.debug("{} 댓글 수정 종합 검증 시작", LOG_PREFIX);

        Comment comment = validateCommentExists(commentId);
        validateCommentEditPermission(comment, user);
        validateCommentContent(request.content());
        validateCommentLength(request.content());

        log.debug("{} 댓글 수정 종합 검증 완료", LOG_PREFIX);
    }

    private boolean containsHtmlTags(final String content) {
        return content.matches(".*<[^>]+>.*");
    }
}
