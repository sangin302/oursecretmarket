package com.a306.osm.domain.comment.controller.impl;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.comment.controller.CommentApi;
import com.a306.osm.domain.comment.dto.request.CommentCreateRequest;
import com.a306.osm.domain.comment.dto.request.CommentListRequest;
import com.a306.osm.domain.comment.dto.request.CommentUpdateRequest;
import com.a306.osm.domain.comment.dto.response.CommentCreateResponse;
import com.a306.osm.domain.comment.dto.response.CommentListResponse;
import com.a306.osm.domain.comment.dto.response.CommentUpdateResponse;
import com.a306.osm.domain.comment.service.CommentService;
import com.a306.osm.global.constants.SuccessCode;
import com.a306.osm.global.dto.response.ApiResponseFactory;
import com.a306.osm.global.dto.response.BaseResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CommentController implements CommentApi {

    private final CommentService commentService;

    @Override
    @GetMapping("/comments/{productId}")
    public ResponseEntity<? extends BaseResponse> getComments(
            @PathVariable final Integer productId,
            @Valid final CommentListRequest request,
            @AuthenticationPrincipal final CustomUserDetails userDetails) {

        final CommentListResponse response = commentService.getCommentsByProduct(
                productId, request, userDetails.getUser());

        return ApiResponseFactory.success(SuccessCode.COMMENT_LIST_SUCCESS, response);
    }

    @Override
    @PostMapping("/products/{productId}/comments")
    public ResponseEntity<? extends BaseResponse> createComment(
            @PathVariable final Integer productId,
            @Valid @RequestBody final CommentCreateRequest request,
            @AuthenticationPrincipal final CustomUserDetails userDetails) {

        final CommentCreateResponse response = commentService.createComment(
                productId, request, userDetails.getUser());

        return ApiResponseFactory.success(SuccessCode.COMMENT_CREATE_SUCCESS, response);
    }

    @Override
    @PutMapping("/comments/{commentId}")
    public ResponseEntity<? extends BaseResponse> updateComment(
            @PathVariable final Integer commentId,
            @Valid @RequestBody final CommentUpdateRequest request,
            @AuthenticationPrincipal final CustomUserDetails userDetails) {

        final CommentUpdateResponse response = commentService.updateComment(
                commentId, request, userDetails.getUser());

        return ApiResponseFactory.success(SuccessCode.COMMENT_UPDATE_SUCCESS, response);
    }

    @Override
    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<? extends BaseResponse> deleteComment(
            @PathVariable final Integer commentId,
            @AuthenticationPrincipal final CustomUserDetails userDetails) {

        commentService.deleteComment(commentId, userDetails.getUser());

        return ApiResponseFactory.success(SuccessCode.COMMENT_DELETE_SUCCESS);
    }
}