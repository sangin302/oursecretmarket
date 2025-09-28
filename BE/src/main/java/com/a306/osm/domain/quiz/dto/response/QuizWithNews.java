package com.a306.osm.domain.quiz.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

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

        @Schema(description = "뉴스 정보")
        RelatedNews news
) {

    public record RelatedNews(
            @Schema(description = "뉴스 ID", example = "1")
            Integer newsId,

            @Schema(description = "뉴스 제목", example = "경제 성장률 발표")
            String title,

            @Schema(description = "뉴스 본문", example = "올해 경제 성장률이 발표되었습니다. 어쩌구 저쩌구 ...")
            String body,

            @Schema(description = "뉴스 요약", example = "올해 경제 성장률이 발표되었습니다.")
            String summary,

            @Schema(description = "뉴스 URL", example = "https://news.example.com/article/1")
            String newsUrl,

            @Schema(description = "이미지 URL", example = "https://news.image.com/as12V5Fza")
            String imageURL,

            @Schema(description = "뉴스 날짜", example = "2025-01-01")
            LocalDateTime newsDate
    ) {}
}
