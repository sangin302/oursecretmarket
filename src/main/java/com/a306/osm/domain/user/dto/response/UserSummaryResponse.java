package com.a306.osm.domain.user.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

public record UserSummaryResponse(

    @Schema(description = "실명", example = "김싸피")
    String name,

    @Schema(description = "이메일", example = "ssafy@ssafy.com")
    String email,

    @Schema(description = "닉네임", example = "우갸갹")
    String nickname,

    @Schema(description = "학년", example = "3")
    int grade,

    @Schema(description = "반", example = "1반")
    @JsonProperty("class_name")
    String className,

    @Schema(description = "프로필 이미지 URL", example = "https://.../image.jpg")
    @JsonProperty("image_url")
    String imageUrl,

    @Schema(description = "현재 보유 쌀", example = "5000")
    int ssal,

    @Schema(description = "누적 쌀", example = "10000")
    @JsonProperty("accumulated_ssal")
    int accumulatedSsal,

    @Schema(description = "퀴즈 연속 정답일", example = "5")
    @JsonProperty("quiz_streak")
    int quizStreak,

    @Schema(description = "학교 이름", example = "싸피중학교")
    @JsonProperty("school_name")
    String schoolName,

    @Schema(description = "학교 소속 도시", example = "서울")
    @JsonProperty("school_city")
    String schoolCity,

    @Schema(description = "학교 총 학생 수", example = "300")
    @JsonProperty("school_students_num")
    int schoolStudentsNum,

    @Schema(description = "학교 총 세금", example = "1000000")
    @JsonProperty("school_total_tax")
    int schoolTotalTax
) {
}
