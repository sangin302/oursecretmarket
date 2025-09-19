package com.a306.osm.domain.quiz.entity;

import com.a306.osm.domain.news.entity.News;
import com.a306.osm.global.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "quizzes")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Quiz extends BaseEntity {

    @Column(name = "question", nullable = false, length = 100)
    private String question;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private QuizType type;

    @Column(name = "ssal", nullable = false, columnDefinition = "SMALLINT")
    private int ssal;

    @Column(name = "answer", nullable = false, length = 50)
    private String answer;

    @Column(name = "choice_list", nullable = true, length = 150)
    private String choiceList;

    @Column(name = "explanation", nullable = false, columnDefinition = "TEXT")
    private String explanation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "news_id")
    private News news;

    @Builder
    public Quiz(final String question, final QuizType type, final int ssal, final String answer,
                final String choiceList, final String explanation, final News news) {
        this.question = question;
        this.type = type;
        this.ssal = ssal;
        this.answer = answer;
        this.choiceList = choiceList;
        this.explanation = explanation;
        this.news = news;
    }
}
