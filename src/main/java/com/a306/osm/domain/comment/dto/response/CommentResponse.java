package com.a306.osm.domain.comment.dto.response;

import com.a306.osm.global.annotation.ExcludeFromLogging;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

public record CommentResponse(

        @Schema(description = "댓글 ID", example = "1")
        Integer commentId,

        @Schema(description = "댓글 내용", example = "좋은 상품이네요!")
        String content,

        @Schema(description = "작성자 닉네임", example = "사용자123")
        String nickname,

        @Schema(description = "깊이", example = "1")
        Integer depth,

        @Schema(description = "그룹 순서", example = "0")
        Integer groupOrder,

        @Schema(description = "작성자 정보")
        AuthorInfo author,

        @Schema(description = "작성 일시")
        LocalDateTime createdAt,

        @Schema(description = "수정 일시")
        LocalDateTime updatedAt,

        @Schema(description = "수정 가능 여부", example = "true")
        boolean canEdit,

        @Schema(description = "삭제 가능 여부", example = "true")
        boolean canDelete
) {

    public record AuthorInfo(
            @Schema(description = "작성자 ID", example = "1")
            Integer userId,

            @Schema(description = "작성자 닉네임", example = "사용자123")
            String nickname,

            @ExcludeFromLogging
            @Schema(description = "프로필 이미지", example = "https://cdn.example.com/profiles/profile1.jpg")
            String profileImage
    ) {
    }
}
