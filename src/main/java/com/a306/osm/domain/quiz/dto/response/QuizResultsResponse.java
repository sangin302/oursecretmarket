package com.a306.osm.domain.quiz.dto.response;

import com.a306.osm.domain.tax.entity.TaxBracket;
import io.swagger.v3.oas.annotations.media.Schema;

public record QuizResultsResponse(

    @Schema(description = "오늘 퀴즈에서 총 획득한 쌀 (세전)", example = "80000")
    int totalEarnedSsal,

    @Schema(description = "부과된 세금", example = "8000")
    int taxAmount,

    @Schema(description = "적용된 소득세 구간")
    TaxBracket taxBracket,

    @Schema(description = "오늘 맞힌 퀴즈 수", example = "10")
    int correctCount,

    @Schema(description = "오늘 풀이한 전체 퀴즈 수", example = "10")
    int totalCount
) {
}
