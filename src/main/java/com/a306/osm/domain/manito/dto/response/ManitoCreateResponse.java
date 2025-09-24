package com.a306.osm.domain.manito.dto.response;

import com.a306.osm.global.annotation.ExcludeFromLogging;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;


public record ManitoCreateResponse(

        @Schema(description = "생성된 마니또 ID", example = "1")
        Integer manitoId,

        @Schema(description = "마니또명", example = "개발 1팀 마니또")
        String name,

        @Schema(description = "마니또 설명", example = "팀워크 증진을 위한 마니또 이벤트")
        String text,

        @ExcludeFromLogging
        @Schema(description = "마니또 이미지 URL 배열", example = "[\"https://cdn.example.com/products/image1.jpg\"]")
        List<String> images,

        @Schema(description = "마니또 타입", example = "MANITO")
        String type,

        @Schema(description = "마니또 카테고리", example = "OTHERS")
        String category,

        @Schema(description = "마니또 가격", example = "10000")
        int price,

        @Schema(description = "마니또 시작일", example = "2025-09-25")
        LocalDate fromDate,

        @Schema(description = "마니또 종료일", example = "2025-10-01")
        LocalDate toDate,

        @Schema(description = "광고 티어 ID", example = "1")
        Integer adTierId,

        @Schema(description = "등록 일시", example = "2025-09-24T10:00:00")
        LocalDateTime createdAt
) {
}
