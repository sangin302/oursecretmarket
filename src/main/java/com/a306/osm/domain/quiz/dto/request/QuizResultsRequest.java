package com.a306.osm.domain.quiz.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record QuizResultsRequest(

        @Schema(description = "퀴즈 제출 결과 목록")
        @NotNull(message = "VALIDATION_ERROR")
        @Size(min = 10, max = 10, message = "QUIZ_RESULTS_SIZE_INVALID")
        @Valid
        List<QuizResult> results
) {
}
