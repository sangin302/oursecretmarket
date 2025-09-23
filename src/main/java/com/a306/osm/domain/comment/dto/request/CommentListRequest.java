package com.a306.osm.domain.comment.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record CommentListRequest(

    @Min(value = 1, message = "PAGE_INVALID")
    @Schema(description = "페이지 번호", example = "1")
    Integer page,

    @Min(value = 1, message = "SIZE_INVALID")
    @Max(value = 100, message = "SIZE_TOO_LARGE")
    @Schema(description = "페이지당 댓글 수", example = "20")
    Integer size
) {
    public CommentListRequest {
        if (page == null) {
            page = 1;
        }
        if (size == null) {
            size = 20;
        }
    }
}
