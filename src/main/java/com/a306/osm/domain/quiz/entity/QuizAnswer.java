package com.a306.osm.domain.quiz.entity;

import com.a306.osm.domain.user.entity.User;
import com.a306.osm.global.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_id", nullable = false)
    private Quiz quiz;

    @Builder
    public QuizAnswer(final boolean boolCorrect, final String quizAnswer, final String userAnswer,
                      final int earnSsal, final LocalDate solvedAt, final User user, final Quiz quiz) {
        this.boolCorrect = boolCorrect;
        this.quizAnswer = quizAnswer;
        this.userAnswer = userAnswer;
        this.earnSsal = earnSsal;
        this.solvedAt = solvedAt;
        this.user = user;
        this.quiz = quiz;
    }
}
