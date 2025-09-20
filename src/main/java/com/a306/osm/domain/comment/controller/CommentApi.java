package com.a306.osm.domain.comment.controller;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.comment.dto.request.CommentCreateRequest;
import com.a306.osm.domain.comment.dto.request.CommentListRequest;
import com.a306.osm.domain.comment.dto.request.CommentUpdateRequest;
import com.a306.osm.domain.comment.dto.response.CommentCreateResponse;
import com.a306.osm.domain.comment.dto.response.CommentListResponse;
import com.a306.osm.domain.comment.dto.response.CommentUpdateResponse;
import com.a306.osm.global.config.swagger.annotation.ApiInternalServerError;
import com.a306.osm.global.config.swagger.annotation.ApiUnauthorizedError;
import com.a306.osm.global.dto.response.BaseResponse;
import com.a306.osm.global.dto.response.ErrorResponse;
import com.a306.osm.global.dto.response.SuccessResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

@ApiUnauthorizedError
@ApiInternalServerError
@Tag(name = "Comment API", description = "댓글 관련 API")
public interface CommentApi {

    @Operation(
            summary = "댓글 목록 조회",
            description = "상품의 댓글 목록을 계단형 구조로 조회합니다.",
            security = @SecurityRequirement(name = "BearerAuthentication"),
            responses = {
                    @ApiResponse(responseCode = "200", description = "댓글 목록 조회 성공",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = CommentListResponse.class),
                                    examples = @ExampleObject(name = "CommentListSuccess",
                                            summary = "댓글 목록 조회 성공 예시", value = """
                                            {
                                              "code": "COMMENT_LIST_SUCCESS",
                                              "message": "댓글 목록을 성공적으로 조회했습니다.",
                                              "status": 200,
                                              "data": {
                                                "comments": [
                                                  {
                                                    "commentId": 1,
                                                    "content": "좋은 상품이네요!",
                                                    "nickname": "사용자123",
                                                    "depth": 1,
                                                    "groupOrder": 0,
                                                    "author": {
                                                      "userId": 101,
                                                      "nickname": "사용자123",
                                                      "profileImage": "https://cdn.example.com/profile1.jpg"
                                                    },
                                                    "createdAt": "2025-01-01T10:00:00Z",
                                                    "updatedAt": "2025-01-01T10:00:00Z",
                                                    "canEdit": true,
                                                    "canDelete": true
                                                  },
                                                  {
                                                    "commentId": 2,
                                                    "content": "감사합니다!",
                                                    "nickname": "판매자456",
                                                    "depth": 2,
                                                    "groupOrder": 1,
                                                    "author": {
                                                      "userId": 102,
                                                      "nickname": "판매자456",
                                                      "profileImage": "https://cdn.example.com/profile2.jpg"
                                                    },
                                                    "createdAt": "2025-01-01T10:30:00Z",
                                                    "updatedAt": "2025-01-01T10:30:00Z",
                                                    "canEdit": false,
                                                    "canDelete": true
                                                  }
                                                ],
                                                "pagination": {
                                                  "currentOffset": 0,
                                                  "currentSize": 2,
                                                  "totalElements": 25,
                                                  "hasNext": true
                                                }
                                              },
                                              "timestamp": "2025-01-01T15:00:00Z"
                                            }
                                            """))),
                    @ApiResponse(responseCode = "404", description = "상품을 찾을 수 없음",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = ErrorResponse.class),
                                    examples = @ExampleObject(name = "ProductNotFound",
                                            summary = "상품을 찾을 수 없음 예시", value = """
                                            {
                                              "code": "VALIDATION_ERROR",
                                              "message": "입력값이 유효하지 않습니다.",
                                              "status": 400,
                                              "timestamp": "2025-01-01T00:00:00Z"
                                            }
                                            """)))
            }
    )
    ResponseEntity<? extends BaseResponse> getComments(
            @Parameter(description = "상품 ID", example = "1")
            @PathVariable Integer productId,
            @Parameter(description = "페이지네이션 요청 정보")
            @Valid CommentListRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    );

    @Operation(
            summary = "댓글 작성",
            description = "상품에 댓글을 작성합니다. parentId가 있으면 답글, 없으면 원글로 작성됩니다.",
            security = @SecurityRequirement(name = "BearerAuthentication"),
            responses = {
                    @ApiResponse(responseCode = "201", description = "댓글 작성 성공",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = CommentCreateResponse.class),
                                    examples = @ExampleObject(name = "CommentCreateSuccess",
                                            summary = "댓글 작성 성공 예시", value = """
                                            {
                                              "code": "COMMENT_CREATE_SUCCESS",
                                              "message": "댓글이 성공적으로 작성되었습니다.",
                                              "status": 201,
                                              "data": {
                                                "commentId": 15,
                                                "createdAt": "2025-01-01T15:30:00Z"
                                              },
                                              "timestamp": "2025-01-01T15:30:00Z"
                                            }
                                            """))),
                    @ApiResponse(responseCode = "400", description = "입력값 유효성 검증 실패",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = ErrorResponse.class),
                                    examples = @ExampleObject(name = "CommentCreateValidationFail",
                                            summary = "댓글 작성 유효성 검증 실패 예시", value = """
                                            {
                                              "code": "VALIDATION_FAILED",
                                              "message": "입력값이 유효하지 않습니다.",
                                              "status": 400,
                                              "timestamp": "2025-01-01T00:00:00Z",
                                              "data": {
                                                "path": "/api/products/1/comments",
                                                "errors": [
                                                  {
                                                    "field": "content",
                                                    "code": "COMMENT_CONTENT_REQUIRED",
                                                    "reason": "댓글 내용은 필수입니다.",
                                                    "rejectedValue": ""
                                                  }
                                                ]
                                              }
                                            }
                                            """))),
                    @ApiResponse(responseCode = "403", description = "권한 없음 (다른 학교 상품)",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = ErrorResponse.class),
                                    examples = @ExampleObject(name = "CommentCreateAccessDenied",
                                            summary = "댓글 작성 권한 없음 예시", value = """
                                            {
                                              "code": "FORBIDDEN",
                                              "message": "접근 권한이 없습니다.",
                                              "status": 403,
                                              "timestamp": "2025-01-01T00:00:00Z"
                                            }
                                            """)))
            }
    )
    ResponseEntity<? extends BaseResponse> createComment(
            @Parameter(description = "상품 ID", example = "1")
            @PathVariable Integer productId,
            @Valid @RequestBody CommentCreateRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    );

    @Operation(
            summary = "댓글 수정",
            description = "작성한 댓글의 내용을 수정합니다.",
            security = @SecurityRequirement(name = "BearerAuthentication"),
            responses = {
                    @ApiResponse(responseCode = "200", description = "댓글 수정 성공",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = CommentUpdateResponse.class),
                                    examples = @ExampleObject(name = "CommentUpdateSuccess",
                                            summary = "댓글 수정 성공 예시", value = """
                                            {
                                              "code": "COMMENT_UPDATE_SUCCESS",
                                              "message": "댓글이 성공적으로 수정되었습니다.",
                                              "status": 200,
                                              "data": {
                                                "commentId": 15,
                                                "updatedAt": "2025-01-01T16:00:00Z"
                                              },
                                              "timestamp": "2025-01-01T16:00:00Z"
                                            }
                                            """))),
                    @ApiResponse(responseCode = "403", description = "권한 없음 (작성자가 아님)",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = ErrorResponse.class),
                                    examples = @ExampleObject(name = "CommentUpdateAccessDenied",
                                            summary = "댓글 수정 권한 없음 예시", value = """
                                            {
                                              "code": "FORBIDDEN",
                                              "message": "접근 권한이 없습니다.",
                                              "status": 403,
                                              "timestamp": "2025-01-01T00:00:00Z"
                                            }
                                            """))),
                    @ApiResponse(responseCode = "404", description = "댓글을 찾을 수 없음",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = ErrorResponse.class),
                                    examples = @ExampleObject(name = "CommentNotFound",
                                            summary = "댓글을 찾을 수 없음 예시", value = """
                                            {
                                              "code": "VALIDATION_ERROR",
                                              "message": "입력값이 유효하지 않습니다.",
                                              "status": 400,
                                              "timestamp": "2025-01-01T00:00:00Z"
                                            }
                                            """)))
            }
    )
    ResponseEntity<? extends BaseResponse> updateComment(
            @Parameter(description = "댓글 ID", example = "15")
            @PathVariable Integer commentId,
            @Valid @RequestBody CommentUpdateRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    );

    @Operation(
            summary = "댓글 삭제",
            description = "댓글을 삭제합니다. 답글이 있는 경우 소프트 삭제, 없는 경우 완전 삭제됩니다.",
            security = @SecurityRequirement(name = "BearerAuthentication"),
            responses = {
                    @ApiResponse(responseCode = "200", description = "댓글 삭제 성공",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = SuccessResponse.class),
                                    examples = @ExampleObject(name = "CommentDeleteSuccess",
                                            summary = "댓글 삭제 성공 예시", value = """
                                            {
                                              "code": "COMMENT_DELETE_SUCCESS",
                                              "message": "댓글이 성공적으로 삭제되었습니다.",
                                              "status": 200,
                                              "timestamp": "2025-01-01T16:30:00Z"
                                            }
                                            """))),
                    @ApiResponse(responseCode = "403", description = "권한 없음 (작성자/상품 소유자가 아님)",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = ErrorResponse.class),
                                    examples = @ExampleObject(name = "CommentDeleteAccessDenied",
                                            summary = "댓글 삭제 권한 없음 예시", value = """
                                            {
                                              "code": "FORBIDDEN",
                                              "message": "접근 권한이 없습니다.",
                                              "status": 403,
                                              "timestamp": "2025-01-01T00:00:00Z"
                                            }
                                            """))),
                    @ApiResponse(responseCode = "404", description = "댓글을 찾을 수 없음",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = ErrorResponse.class),
                                    examples = @ExampleObject(name = "CommentNotFound",
                                            summary = "댓글을 찾을 수 없음 예시", value = """
                                            {
                                              "code": "VALIDATION_ERROR",
                                              "message": "입력값이 유효하지 않습니다.",
                                              "status": 400,
                                              "timestamp": "2025-01-01T00:00:00Z"
                                            }
                                            """)))
            }
    )
    ResponseEntity<? extends BaseResponse> deleteComment(
            @Parameter(description = "댓글 ID", example = "15")
            @PathVariable Integer commentId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    );
}