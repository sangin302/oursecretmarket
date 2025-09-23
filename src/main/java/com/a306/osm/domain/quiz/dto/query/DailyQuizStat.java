package com.a306.osm.domain.quiz.dto.query;

import java.time.LocalDate;

public record DailyQuizStat(

        LocalDate solvedAt,
        Long correctCount
) {
}
