package com.a306.osm.domain.tax.dto.response;

import com.a306.osm.domain.tax.entity.TaxBracket;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

public record TaxRecordResponse(
        @Schema(description = "세금액", example = "4200")
        int amount,

        @Schema(description = "적용된 소득세 구간")
        TaxBracket bracket,

        @Schema(description = "납부 일시", example = "2025-09-26T01:07:25.748749")
        LocalDateTime createdAt
) {
}
