package com.a306.osm.domain.comment.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CommentUpdateRequest(

        @NotBlank(message = "COMMENT_CONTENT_REQUIRED")
        @Size(min = 1, max = 255, message = "COMMENT_CONTENT_INVALID_LENGTH")
        @Schema(description = "수정할 댓글 내용", example = "수정된 댓글입니다")
        String content
) {
}