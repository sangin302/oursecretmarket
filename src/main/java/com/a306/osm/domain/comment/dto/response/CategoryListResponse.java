package com.a306.osm.domain.comment.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public record CategoryListResponse(

        @Schema(description = "카테고리 목록")
        List<CategoryInfo> categories
) {

    public record CategoryInfo(
            @Schema(description = "카테고리 코드", example = "STATIONERY")
            String code,

            @Schema(description = "카테고리명", example = "STATIONERY")
            String name
    ) {
    }
}
