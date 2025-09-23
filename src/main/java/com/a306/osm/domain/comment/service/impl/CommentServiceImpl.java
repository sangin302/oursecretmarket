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
import com.a306.osm.domain.comment.service.CommentService;
import com.a306.osm.domain.comment.validator.CommentValidator;
import com.a306.osm.domain.notification.service.NotificationService;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.user.entity.User;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class CommentServiceImpl implements CommentService {

    private static final String LOG_PREFIX = "[CommentService] ";
    private static final String COMMENT_NOTIFICATION_TEMPLATE = "%s님이 '%s'에 댓글을 남겼습니다";
    private static final String REPLY_NOTIFICATION_TEMPLATE = "%s님이 회원님의 댓글에 답글을 남겼습니다";

    private final CommentRepository commentRepository;
    private final CommentValidator commentValidator;
    private final CommentMapper commentMapper;
    private final NotificationService notificationService;

    @Override
    public CommentListResponse getCommentsByProduct(final Integer productId, final CommentListRequest request,
                                                    final User user) {
        log.info("{} 댓글 목록 조회 시작: productId={}, page={}, size={}",
                LOG_PREFIX, productId, request.page(), request.size());

        commentValidator.validatePaginationParams(request.page(), request.size());
        commentValidator.validateProductForComment(productId);

        PageRequest pageRequest = PageRequest.of(request.page() - 1, request.size());
        Page<Comment> commentsPage = commentRepository.findByProductId(productId, pageRequest);

        log.debug("{} 댓글 목록 조회 완료: productId={}, commentCount={}, totalElements={}, totalPages={}",
                LOG_PREFIX, productId, commentsPage.getContent().size(),
                commentsPage.getTotalElements(), commentsPage.getTotalPages());

        return commentMapper.toCommentListResponse(commentsPage, user, request.page(), request.size());
    }

    @Override
    @Transactional
    public CommentCreateResponse createComment(final Integer productId, final CommentCreateRequest request,
                                               final User user) {
        log.info("{} 댓글 작성 시작: productId={}, userId={}, parentId={}",
                LOG_PREFIX, productId, !Objects.isNull(user) ? user.getId() : null, request.parentId());

        Product product = commentValidator.validateProductForComment(productId);
        commentValidator.validateCommentCreation(request, user, product);

        Comment newComment;

        if (Objects.isNull(request.parentId())) {
            newComment = createRootComment(request, user, product);
        } else {
            newComment = createReplyComment(request, user, product);
        }

        log.info("{} 댓글 작성 완료: commentId={}", LOG_PREFIX, newComment.getId());

        // 알림 발송
        if (Objects.isNull(request.parentId())) {
            댓글_알림_발송(newComment, product);
        } else {
            Comment parentComment = commentValidator.validateParentComment(request.parentId(), product);
            답글_알림_발송(newComment, parentComment);
        }

        return commentMapper.toCommentCreateResponse(newComment);
    }

    @Override
    @Transactional
    public CommentUpdateResponse updateComment(final Integer commentId, final CommentUpdateRequest request,
                                               final User user) {
        log.info("{} 댓글 수정 시작: commentId={}, userId={}", LOG_PREFIX, commentId, user.getId());

        commentValidator.validateCommentUpdate(commentId, request, user);

        Comment comment = commentValidator.validateCommentExists(commentId);
        comment.updateContent(request.content());

        log.info("{} 댓글 수정 완료: commentId={}", LOG_PREFIX, commentId);
        return commentMapper.toCommentUpdateResponse(comment);
    }

    @Override
    @Transactional
    public void deleteComment(final Integer commentId, final User user) {
        log.info("{} 댓글 삭제 시작: commentId={}, userId={}", LOG_PREFIX, commentId, user.getId());

        Comment comment = commentValidator.validateCommentExists(commentId);
        commentValidator.validateCommentDeletePermission(comment, user);

        List<Comment> replies = commentRepository.findRepliesByGroupNoAndParentDepth(
                comment.getGroupNo(), comment.getDepth());

        if (!replies.isEmpty()) {
            comment.updateContent("삭제된 댓글입니다.");
            log.info("{} 답글이 있어 소프트 삭제 처리: commentId={}", LOG_PREFIX, commentId);
        } else {
            commentRepository.delete(comment);
            log.info("{} 물리적 삭제 완료: commentId={}", LOG_PREFIX, commentId);
        }
    }

    private Comment createRootComment(final CommentCreateRequest request, final User user, final Product product) {
        log.debug("{} 원글 생성: userId={}, productId={}", LOG_PREFIX, user.getId(), product.getId());

        Comment newComment = commentMapper.fromCreateRequest(request, user, product);
        Comment savedComment = commentRepository.save(newComment);

        savedComment.setGroupNo(savedComment.getId());

        log.debug("{} 원글 생성 완료: commentId={}, groupNo={}",
                LOG_PREFIX, savedComment.getId(), savedComment.getGroupNo());

        return savedComment;
    }

    private Comment createReplyComment(final CommentCreateRequest request, final User user, final Product product) {
        log.debug("{} 답글 생성: userId={}, productId={}, parentId={}",
                LOG_PREFIX, user.getId(), product.getId(), request.parentId());

        Comment parentComment = commentValidator.validateParentComment(request.parentId(), product);

        // FIFO 방식: 부모 스레드의 맨 끝에 답글 추가
        Integer maxGroupOrder = commentRepository.findMaxGroupOrderInParentThread(
                parentComment.getGroupNo(), parentComment.getGroupOrder());
        Integer nextGroupOrder = maxGroupOrder + 1;

        log.debug("{} 다음 group_order 계산 완료: maxGroupOrder={}, nextGroupOrder={}",
                LOG_PREFIX, maxGroupOrder, nextGroupOrder);

        Comment newComment = commentMapper.fromCreateRequestAsReply(request, user, product, parentComment, nextGroupOrder);
        Comment savedComment = commentRepository.save(newComment);

        log.debug("{} 답글 생성 완료: commentId={}, groupNo={}, groupOrder={}, depth={}",
                LOG_PREFIX, savedComment.getId(), savedComment.getGroupNo(),
                savedComment.getGroupOrder(), savedComment.getDepth());

        return savedComment;
    }

    private void 댓글_알림_발송(final Comment savedComment, final Product product) {
        User commentAuthor = savedComment.getUser();
        User productOwner = product.getUser();

        // commentAuthor가 null이거나 자신에게는 알림 발송하지 않음
        if (commentAuthor != null && !Objects.equals(commentAuthor.getId(), productOwner.getId())) {
            String title = String.format(COMMENT_NOTIFICATION_TEMPLATE,
                    commentAuthor.getNickname(), product.getName());

            try {
                notificationService.createCommentNotification(commentAuthor, productOwner, product, title);
                log.debug("{} 댓글 알림 발송 완료: commentId={}, productOwner={}",
                        LOG_PREFIX, savedComment.getId(), productOwner.getId());
            } catch (Exception e) {
                log.error("{} 댓글 알림 발송 실패: commentId={}, error={}",
                        LOG_PREFIX, savedComment.getId(), e.getMessage());
            }
        } else {
            if (commentAuthor == null) {
                log.debug("{} 댓글 작성자가 null이므로 알림 미발송: commentId={}",
                        LOG_PREFIX, savedComment.getId());
            } else {
                log.debug("{} 자신의 상품에 댓글 작성으로 알림 미발송: commentId={}",
                        LOG_PREFIX, savedComment.getId());
            }
        }
    }

    private void 답글_알림_발송(final Comment savedComment, final Comment parentComment) {
        User replyAuthor = savedComment.getUser();
        User originalAuthor = parentComment.getUser();

        // replyAuthor가 null이거나 자신에게는 알림 발송하지 않음
        if (replyAuthor != null && originalAuthor != null && !Objects.equals(replyAuthor.getId(), originalAuthor.getId())) {
            String title = String.format(REPLY_NOTIFICATION_TEMPLATE, replyAuthor.getNickname());

            try {
                notificationService.createCommentNotification(replyAuthor, originalAuthor,
                        savedComment.getProduct(), title);
                log.debug("{} 답글 알림 발송 완료: commentId={}, originalAuthor={}",
                        LOG_PREFIX, savedComment.getId(), originalAuthor.getId());
            } catch (Exception e) {
                log.error("{} 답글 알림 발송 실패: commentId={}, error={}",
                        LOG_PREFIX, savedComment.getId(), e.getMessage());
            }
        } else {
            if (replyAuthor == null) {
                log.debug("{} 답글 작성자가 null이므로 알림 미발송: commentId={}",
                        LOG_PREFIX, savedComment.getId());
            } else if (originalAuthor == null) {
                log.debug("{} 원댓글 작성자가 null이므로 알림 미발송: commentId={}",
                        LOG_PREFIX, savedComment.getId());
            } else {
                log.debug("{} 자신의 댓글에 답글 작성으로 알림 미발송: commentId={}",
                        LOG_PREFIX, savedComment.getId());
            }
        }
    }
}
