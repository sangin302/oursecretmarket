package com.a306.osm.domain.quiz.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public record DailyQuizResponse(

        @Schema(description = "퀴즈 목록")
        List<QuizWithNews> quizzes,

        @Schema(description = "제공되는 총 퀴즈 갯수")
        int totalQuizzes
) {}
