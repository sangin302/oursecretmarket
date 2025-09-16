package com.a306.osm.domain.quiz.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record QuizWithNews(

        @Schema(description = "퀴즈 ID", example = "17")
        Integer quizId,

        @Schema(description = "퀴즈 질문", example = "GDP는 OOOOO의 영어 약자이다.")
        String question,

        @Schema(description = "퀴즈 유형", example = "SUBJECTIVE")
        String type,

        @Schema(description = "퀴즈 문제별 획득 가능한 쌀", example = "10000")
        int ssal,

        @Schema(description = "퀴즈 정답", example = "국내총생산")
        String answer,

        @Schema(description = "객관식 보기 선택지", example = "국내총생산,국민총생산,경제성장률")
        String choiceList,

        @Schema(description = "해설", example = "GDP는 국내총생산의 영어 약지입니다.")
        String explanation,

        @Schema(description = "뉴스 ID", example = "1")
        int newsId
) {}
