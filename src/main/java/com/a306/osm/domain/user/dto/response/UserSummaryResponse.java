package com.a306.osm.domain.user.dto.response;

import com.a306.osm.global.annotation.ExcludeFromLogging;
import io.swagger.v3.oas.annotations.media.Schema;

public record UserSummaryResponse(

        @Schema(description = "사용자 ID", example = "1")
        Integer userId,

        @Schema(description = "실명", example = "김싸피")
        String name,

        @Schema(description = "이메일", example = "ssafy@ssafy.com")
        String email,

        @Schema(description = "닉네임", example = "우갸갹")
        String nickname,

        @Schema(description = "학년", example = "3")
        int grade,

        @Schema(description = "반", example = "1반")
        String className,

        @ExcludeFromLogging
        @Schema(description = "프로필 이미지 URL", example = "https://.../image.jpg")
        String imageUrl,

        @Schema(description = "현재 보유 쌀", example = "5000")
        int ssal,

        @Schema(description = "누적 쌀", example = "10000")
        int accumulatedSsal,

        @Schema(description = "누적 세금", example = "1000")
        int accumulatedTax,

        @Schema(description = "퀴즈 연속 정답일", example = "5")
        int quizStreak,

        @Schema(description = "세금 등급", example = "소득세구간1")
        String taxBracketName,

        @Schema(description = "학교 이름", example = "싸피중학교")
        String schoolName,

        @Schema(description = "학교 소속 도시", example = "서울")
        String schoolCity,

        @Schema(description = "학교 총 학생 수", example = "300")
        int schoolStudentsNum,

        @Schema(description = "학교 총 세금", example = "1000000")
        long schoolTotalTax
) {
}
