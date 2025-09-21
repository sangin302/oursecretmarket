package com.a306.osm.domain.comment.service;

import com.a306.osm.domain.comment.dto.request.CommentCreateRequest;
import com.a306.osm.domain.comment.dto.request.CommentListRequest;
import com.a306.osm.domain.comment.dto.request.CommentUpdateRequest;
import com.a306.osm.domain.comment.dto.response.CommentCreateResponse;
import com.a306.osm.domain.comment.dto.response.CommentListResponse;
import com.a306.osm.domain.comment.dto.response.CommentUpdateResponse;
import com.a306.osm.domain.user.entity.User;

public interface CommentService {

    /**
     * 상품의 댓글 목록을 조회합니다.
     *
     * @param productId 상품 ID
     * @param request   페이지네이션 요청 정보
     * @param user      현재 사용자
     * @return 댓글 목록 응답 DTO
     */
    CommentListResponse getCommentsByProduct(Integer productId, CommentListRequest request, User user);

    /**
     * 댓글을 작성합니다 (원글/답글 통합).
     *
     * @param productId 상품 ID
     * @param request   댓글 작성 요청 DTO
     * @param user      댓글 작성자
     * @return 댓글 작성 응답 DTO
     */
    CommentCreateResponse createComment(Integer productId, CommentCreateRequest request, User user);

    /**
     * 댓글을 수정합니다.
     *
     * @param commentId 댓글 ID
     * @param request   댓글 수정 요청 DTO
     * @param user      수정 요청자
     * @return 댓글 수정 응답 DTO
     */
    CommentUpdateResponse updateComment(Integer commentId, CommentUpdateRequest request, User user);

    /**
     * 댓글을 삭제합니다.
     *
     * @param commentId 댓글 ID
     * @param user      삭제 요청자
     */
    void deleteComment(Integer commentId, User user);
}
