package com.a306.osm.domain.quiz.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record QuizResult(

        @Schema(description = "퀴즈 ID", example = "1")
        @NotNull(message = "VALIDATION_ERROR")
        Integer quizId,

        @Schema(description = "퀴즈의 정답", example = "국내총생산")
        String quizAnswer,

        @Schema(description = "사용자가 제출한 답", example = "국내총생산")
        @NotBlank(message = "USER_INPUT_BLANK")
        @Size(max = 50, message = "USER_INPUT_INVALID_LENGTH")
        String userAnswer,

        @Schema(description = "정답 여부", example = "true")
        boolean boolCorrect,

        @Schema(description = "획득한 쌀", example = "10000")
        int earnedSsal
) {
}
