package com.a306.osm.domain.comment.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record CommentListRequest(

        @Min(value = 0, message = "OFFSET_INVALID")
        @Schema(description = "오프셋", example = "0")
        Integer offset,

        @Min(value = 1, message = "LIMIT_INVALID")
        @Max(value = 100, message = "LIMIT_TOO_LARGE")
        @Schema(description = "조회할 댓글 수", example = "20")
        Integer limit
) {
    public CommentListRequest {
        if (offset == null) {
            offset = 0;
        }
        if (limit == null) {
            limit = 20;
        }
    }
}