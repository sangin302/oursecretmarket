package com.a306.osm.domain.comment.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public record CommentListResponse(

        @Schema(description = "댓글 목록")
        List<CommentResponse> comments,

        @Schema(description = "페이지네이션 정보")
        PaginationInfo pagination
) {

    public record PaginationInfo(
            @Schema(description = "현재 오프셋", example = "0")
            int currentOffset,

            @Schema(description = "조회된 댓글 수", example = "20")
            int currentSize,

            @Schema(description = "전체 댓글 수", example = "150")
            long totalElements,

            @Schema(description = "다음 페이지 존재 여부", example = "true")
            boolean hasNext
    ) {
    }
}
