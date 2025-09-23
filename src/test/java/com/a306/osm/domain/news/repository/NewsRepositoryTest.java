package com.a306.osm.domain.news.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.a306.osm.domain.news.entity.News;
import com.a306.osm.domain.news.entity.NewsCategory;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@EnableJpaAuditing
@ActiveProfiles("test")
@DisplayName("NewsRepository 통합 테스트")
class NewsRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private NewsRepository newsRepository;

    @BeforeEach
    void setUp() {
        createAndSaveNews("오늘 뉴스", LocalDateTime.now(), NewsCategory.ECONOMIES);
        createAndSaveNews("어제 뉴스 1", LocalDateTime.now().minusDays(1), NewsCategory.ECONOMIES);
        createAndSaveNews("어제 뉴스 2", LocalDateTime.now().minusDays(1), NewsCategory.SECURITIES);
        createAndSaveNews("이틀 전 뉴스", LocalDateTime.now().minusDays(2), NewsCategory.REAL_ESTATES);
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    @DisplayName("뉴스 조회 - 카테고리 null 시 어제 이전 뉴스만 ID 내림차순으로 조회")
    void findNewsByCriteria_withNullCategory_shouldReturnAllPastNews() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<News> result = newsRepository.findNewsByCriteria(null, pageable);

        assertThat(result.getContent()).hasSize(3);
        assertThat(result.getTotalElements()).isEqualTo(3);
        assertThat(result.getContent()).extracting(News::getTitle).doesNotContain("오늘 뉴스");
        assertThat(result.getContent()).extracting(News::getTitle).containsExactly("이틀 전 뉴스", "어제 뉴스 2", "어제 뉴스 1");
    }

    @Test
    @DisplayName("뉴스 조회 - ID 내림차순 정렬 확인")
    void findNewsByCriteria_shouldSortByIdDesc() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<News> result = newsRepository.findNewsByCriteria(null, pageable);
        List<Integer> ids = result.getContent().stream().map(News::getId).toList();
        assertThat(ids).isSortedAccordingTo((a, b) -> b.compareTo(a));
    }

    @Test
    @DisplayName("뉴스 조회 - ECONOMIES 카테고리")
    void findNewsByCriteria_withEconomiesCategory() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<News> result = newsRepository.findNewsByCriteria(NewsCategory.ECONOMIES, pageable);
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getTitle()).isEqualTo("어제 뉴스 1");
        assertThat(result.getContent().get(0).getCategory()).isEqualTo(NewsCategory.ECONOMIES);
    }

    @Test
    @DisplayName("뉴스 조회 - SECURITIES 카테고리")
    void findNewsByCriteria_withSecuritiesCategory() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<News> result = newsRepository.findNewsByCriteria(NewsCategory.SECURITIES, pageable);
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getTitle()).isEqualTo("어제 뉴스 2");
        assertThat(result.getContent().get(0).getCategory()).isEqualTo(NewsCategory.SECURITIES);
    }

    @Test
    @DisplayName("뉴스 조회 - REAL_ESTATES 카테고리")
    void findNewsByCriteria_withRealEstatesCategory() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<News> result = newsRepository.findNewsByCriteria(NewsCategory.REAL_ESTATES, pageable);
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getTitle()).isEqualTo("이틀 전 뉴스");
        assertThat(result.getContent().get(0).getCategory()).isEqualTo(NewsCategory.REAL_ESTATES);
    }

    @Test
    @DisplayName("페이지네이션 테스트 - 첫 번째 페이지")
    void findNewsByCriteria_withPagination_firstPage() {
        Pageable pageable = PageRequest.of(0, 2);
        Page<News> result = newsRepository.findNewsByCriteria(null, pageable);
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(3);
        assertThat(result.getTotalPages()).isEqualTo(2);
        assertThat(result.isFirst()).isTrue();
        assertThat(result.isLast()).isFalse();
    }

    @Test
    @DisplayName("페이지네이션 테스트 - 두 번째 페이지")
    void findNewsByCriteria_withPagination_secondPage() {
        Pageable pageable = PageRequest.of(1, 2);
        Page<News> result = newsRepository.findNewsByCriteria(null, pageable);
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(3);
        assertThat(result.getTotalPages()).isEqualTo(2);
        assertThat(result.isFirst()).isFalse();
        assertThat(result.isLast()).isTrue();
    }

    @Test
    @DisplayName("카테고리별 조회 페이지네이션")
    void findNewsByCriteria_withCategoryAndPagination() {
        createAndSaveNews("추가 경제 뉴스 1", LocalDateTime.now().minusDays(1), NewsCategory.ECONOMIES);
        createAndSaveNews("추가 경제 뉴스 2", LocalDateTime.now().minusDays(1), NewsCategory.ECONOMIES);
        entityManager.flush();
        Pageable pageable = PageRequest.of(0, 2);
        Page<News> result = newsRepository.findNewsByCriteria(NewsCategory.ECONOMIES, pageable);
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(3);
        assertThat(result.getTotalPages()).isEqualTo(2);
    }

    @Test
    @DisplayName("빈 결과 테스트")
    void findNewsByCriteria_withNoResults() {
        newsRepository.deleteAll();
        entityManager.flush();
        entityManager.clear();
        Pageable pageable = PageRequest.of(0, 10);
        Page<News> result = newsRepository.findNewsByCriteria(null, pageable);
        assertThat(result.getContent()).isEmpty();
        assertThat(result.getTotalElements()).isZero();
        assertThat(result.isEmpty()).isTrue();
    }

    @Test
    @DisplayName("날짜 경계값 테스트 - 자정 직전과 직후")
    void findNewsByCriteria_withDateBoundary() {
        LocalDateTime todayMidnight = LocalDateTime.now().toLocalDate().atStartOfDay();
        createAndSaveNews("어제 마지막 초", todayMidnight.minusSeconds(1), NewsCategory.ECONOMIES);
        createAndSaveNews("오늘 첫 초", todayMidnight.plusSeconds(1), NewsCategory.ECONOMIES);
        entityManager.flush();
        entityManager.clear();
        Pageable pageable = PageRequest.of(0, 10);
        Page<News> result = newsRepository.findNewsByCriteria(null, pageable);
        List<String> titles = result.getContent().stream().map(News::getTitle).toList();
        assertThat(titles).contains("어제 마지막 초");
        assertThat(titles).doesNotContain("오늘 첫 초");
    }

    private void createAndSaveNews(String title, LocalDateTime newsDate, NewsCategory category) {
        News news = News.builder()
                .newsUrl("https://test.com/news/" + Math.abs(title.hashCode()))
                .title(title)
                .body("뉴스 본문: " + title)
                .summary("뉴스 요약: " + title)
                .imageUrl("https://test.com/image/" + Math.abs(title.hashCode()) + ".jpg")
                .newsDate(newsDate)
                .category(category)
                .build();
        entityManager.persistAndFlush(news);
    }
}
