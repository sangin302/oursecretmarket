package com.a306.osm.domain.quiz.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public record QuizResultsRequest(
    
    @Schema(description = "퀴즈 제출 결과 목록")
    List<QuizResult> results
) {}
