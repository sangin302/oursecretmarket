package com.a306.osm.domain.quiz.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public record DailyQuizResponse(
    
    @Schema(description = "퀴즈 목록")
    List<QuizWithNewsResponse> quizzes,
    
    @Schema(description = "제공되는 총 퀴즈 갯수")
    int totalQuizzes
) {
    
    public record QuizWithNewsResponse(

        @Schema(description = "퀴즈 ID", example = "17")
        Long quizId,

        @Schema(description = "퀴즈 질문", example = "")
        String question,

        @Schema(description = "퀴즈 유형", example = "SUBJECTIVE")
        String type,

        @Schema(description = "퀴즈 문제별 획득 가능한 쌀", example = "10000")
        int ssal,

        @Schema(description = "퀴즈 정답", example = "")
        String answer,

        @Schema(description = "", example = "")
        String choiceList,

        @Schema(description = "", example = "")
        String explanation,

        @Schema(description = "", example = "")
        int newsId
    ) {}
}
