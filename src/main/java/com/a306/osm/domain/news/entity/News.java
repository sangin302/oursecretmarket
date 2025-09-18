package com.a306.osm.domain.news.entity;

import com.a306.osm.domain.quiz.entity.Quiz;
import com.a306.osm.global.entity.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "news")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class News extends BaseEntity {

    @Column(name = "news_url", length = 255, nullable = false)
    private String newsUrl;

    @Column(name = "title", length = 100, nullable = false)
    private String title;

    @Column(name = "body", columnDefinition = "TEXT", nullable = false)
    private String body;

    @Column(name = "summary", columnDefinition = "TEXT", nullable = false)
    private String summary;

    @Column(name = "image_url", length = 255)
    private String imageUrl;

    @Column(name = "news_date", nullable = false)
    private LocalDateTime newsDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private NewsCategory category;

    @OneToMany(mappedBy = "news", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Quiz> quizzes = new ArrayList<>();

    @Builder
    public News(final String newsUrl, final String title, final String body, final String summary,
                final String imageUrl, final LocalDateTime newsDate, final NewsCategory category) {
        this.newsUrl = newsUrl;
        this.title = title;
        this.body = body;
        this.summary = summary;
        this.imageUrl = imageUrl;
        this.newsDate = newsDate;
        this.category = category;
    }
}