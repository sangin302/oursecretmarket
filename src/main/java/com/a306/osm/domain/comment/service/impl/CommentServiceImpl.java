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
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.user.entity.User;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class CommentServiceImpl implements CommentService {

    private static final String LOG_PREFIX = "[CommentService] ";

    private final CommentRepository commentRepository;
    private final CommentValidator commentValidator;
    private final CommentMapper commentMapper;

    @Override
    public CommentListResponse getCommentsByProduct(final Integer productId, final CommentListRequest request,
                                                    final User user) {
        log.info("{} 댓글 목록 조회 시작: productId={}, offset={}, limit={}",
                LOG_PREFIX, productId, request.offset(), request.limit());

        commentValidator.validatePaginationParams(request.offset(), request.limit());
        commentValidator.validateProductForComment(productId);

        List<Comment> comments = commentRepository.findByProductIdWithOffset(
                productId, request.offset(), request.limit());

        long totalCount = commentRepository.countByProductId(productId);

        log.debug("{} 댓글 목록 조회 완료: productId={}, commentCount={}, totalCount={}",
                LOG_PREFIX, productId, comments.size(), totalCount);

        return commentMapper.toCommentListResponse(comments, user, request.offset(), request.limit(), totalCount);
    }

    @Override
    @Transactional
    public CommentCreateResponse createComment(final Integer productId, final CommentCreateRequest request,
                                               final User user) {
        log.info("{} 댓글 작성 시작: productId={}, userId={}, parentId={}",
                LOG_PREFIX, productId, user.getId(), request.parentId());

        Product product = commentValidator.validateProductForComment(productId);
        commentValidator.validateCommentCreation(request, user, product);

        Comment newComment;

        if (Objects.isNull(request.parentId())) {
            newComment = createRootComment(request, user, product);
        } else {
            newComment = createReplyComment(request, user, product);
        }

        log.info("{} 댓글 작성 완료: commentId={}", LOG_PREFIX, newComment.getId());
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

        int updatedRows = commentRepository.incrementGroupOrderAfter(
                parentComment.getGroupNo(), parentComment.getGroupOrder());

        log.debug("{} group_order 업데이트 완료: updatedRows={}", LOG_PREFIX, updatedRows);

        Comment newComment = commentMapper.fromCreateRequestAsReply(request, user, product, parentComment);
        Comment savedComment = commentRepository.save(newComment);

        log.debug("{} 답글 생성 완료: commentId={}, groupNo={}, groupOrder={}, depth={}",
                LOG_PREFIX, savedComment.getId(), savedComment.getGroupNo(),
                savedComment.getGroupOrder(), savedComment.getDepth());

        return savedComment;
    }
}
