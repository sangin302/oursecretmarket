package com.a306.osm.domain.quiz.entity;

import com.a306.osm.global.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "quiz_answers")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class QuizAnswer extends BaseEntity {

    @Column(name = "bool_correct", nullable = false)
    private boolean boolCorrect;

    @Column(name = "quiz_answer", length = 50, nullable = false)
    private String quizAnswer;

    @Column(name = "user_answer", length = 50, nullable = false)
    private String userAnswer;

    @Column(name = "earn_ssal", columnDefinition = "SMALLINT", nullable = false)
    private int earnSsal;

    @Column(name = "solved_at", nullable = false)
    private LocalDate solvedAt;

    @Column(name = "user_id", columnDefinition = "MEDIUMINT", nullable = false)
    private Integer userId;

    @Column(name = "quiz_id", columnDefinition = "MEDIUMINT", nullable = false)
    private Integer quizId;

    @Builder
    public QuizAnswer(final boolean boolCorrect, final String quizAnswer, final String userAnswer,
                      final int earnSsal, final LocalDate solvedAt, final Integer userId, final Integer quizId) {
        this.boolCorrect = boolCorrect;
        this.quizAnswer = quizAnswer;
        this.userAnswer = userAnswer;
        this.earnSsal = earnSsal;
        this.solvedAt = solvedAt;
        this.userId = userId;
        this.quizId = quizId;
    }
}
