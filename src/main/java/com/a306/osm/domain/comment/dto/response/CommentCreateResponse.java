package com.a306.osm.domain.comment.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

public record CommentCreateResponse(

        @Schema(description = "생성된 댓글 ID", example = "1")
        Integer commentId,

        @Schema(description = "생성 일시")
        LocalDateTime createdAt
) {
}
