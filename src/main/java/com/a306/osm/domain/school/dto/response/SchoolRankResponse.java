package com.a306.osm.domain.school.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 학교 순위 조회 응답 DTO
 */
@Schema(description = "학교 순위 목록 응답")
public record SchoolRankResponse(
        @Schema(description = "학교 순위 목록")
        List<SchoolRankItem> items
) {

    @Schema(description = "학교 순위 항목")
    public record SchoolRankItem(
            @Schema(description = "학교 ID", example = "1")
            Integer schoolId,

            @Schema(description = "학교명", example = "가락고등학교")
            String name,

            @Schema(description = "소재 도시", example = "서울특별시")
            String city,

            @Schema(description = "총 세금", example = "67300")
            Integer totalTax
    ) {
    }
}
