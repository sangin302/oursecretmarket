package com.a306.osm.domain.user.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public record SchoolListResponse(
        
        @Schema(description = "학교 목록")
        List<SchoolResponse> items
) {
}
