package com.a306.osm.domain.user.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record SchoolResponse(

        @Schema(description = "학교 ID", example = "201")
        Integer schoolId,

        @Schema(description = "학교명", example = "영일고등학교")
        String name,

        @Schema(description = "소재 도시", example = "포항시")
        String city,

        @Schema(description = "학교급", example = "HIGH")
        String level
) {
}
