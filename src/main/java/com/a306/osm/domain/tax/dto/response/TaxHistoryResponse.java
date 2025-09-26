package com.a306.osm.domain.tax.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public record TaxHistoryResponse(
        @Schema(description = "세금 납부 내역 목록")
        List<TaxRecordResponse> taxes,

        @Schema(description = "페이지네이션 정보")
        PaginationInfo pagination
) {
    public record PaginationInfo(
            @Schema(description = "현재 페이지 번호", example = "1")
            int currentPage,

            @Schema(description = "현재 페이지의 항목 수", example = "1")
            int currentSize,

            @Schema(description = "전체 항목 수", example = "1")
            long totalElements,

            @Schema(description = "다음 페이지 존재 여부", example = "false")
            boolean hasNext
    ) {
    }
}
