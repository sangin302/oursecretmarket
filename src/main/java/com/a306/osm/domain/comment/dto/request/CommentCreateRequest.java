package com.a306.osm.domain.comment.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CommentCreateRequest(

        @NotBlank(message = "COMMENT_CONTENT_REQUIRED")
        @Size(min = 1, max = 255, message = "COMMENT_CONTENT_INVALID_LENGTH")
        @Schema(description = "댓글 내용", example = "좋은 상품이네요!")
        String content,

        @Schema(description = "부모 댓글 ID (답글인 경우)", example = "1")
        Integer parentId
) {
}