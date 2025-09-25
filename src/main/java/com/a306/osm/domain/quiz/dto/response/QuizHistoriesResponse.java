package com.a306.osm.domain.quiz.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.util.List;

public record QuizHistoriesResponse(
        @Schema(description = "조회된 기간 시작일")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
        LocalDate displayFromDate,

        @Schema(description = "조회된 기간 종료일")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
        LocalDate displayToDate,

        @Schema(description = "일별 퀴즈 풀이 요약 목록")
        List<DailyQuizSummary> dailySummaries,

        @Schema(description = "페이지네이션 정보")
        PaginationInfo pagination
) {

    public record DailyQuizSummary(
            @Schema(description = "풀이한 날짜", example = "2024-07-28")
            @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
            LocalDate solvedAt,

            @Schema(description = "그날 획득한 총점 (100점 만점)", example = "80")
            int totalScore

    ) {
    }

    public record PaginationInfo(
            @Schema(description = "현재 페이지", example = "1")
            int currentPage,

            @Schema(description = "페이지당 항목 수", example = "10")
            int pageSize,

            @Schema(description = "전체 항목 수 (날짜 기준)", example = "50")
            long totalElements,

            @Schema(description = "전체 페이지 수", example = "5")
            int totalPages,

            @Schema(description = "다음 페이지 존재 여부", example = "true")
            boolean hasNext,

            @Schema(description = "이전 페이지 존재 여부", example = "false")
            boolean hasPrevious
    ) {
    }
}
