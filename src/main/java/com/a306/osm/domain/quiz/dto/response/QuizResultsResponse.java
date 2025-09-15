package com.a306.osm.domain.quiz.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record QuizResultsResponse(

        @Schema(description = "오늘 퀴즈에서 총 획득한 쌀", example = "80000")
        int totalEarnedSsal,

        @Schema(description = "오늘 맞힌 퀴즈 수", example = "10")
        int correctCount,

        @Schema(description = "오늘 풀이한 전체 퀴즈 수", example = "10")
        int totalCount
) {
}
