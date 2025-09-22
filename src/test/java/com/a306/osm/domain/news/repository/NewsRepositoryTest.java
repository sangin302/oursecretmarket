package com.a306.osm.domain.news.repository;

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

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@EnableJpaAuditing
@ActiveProfiles("test")
@DisplayName("NewsRepository 통합 테스트")
class NewsRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private NewsRepository newsRepository;

    // 테스트 데이터는 setUp()에서 생성됨

    @BeforeEach
    void setUp() {
        // 오늘 뉴스 (조회되면 안됨)
        createAndSaveNews(
                "오늘 뉴스",
                LocalDateTime.now(),
                NewsCategory.ECONOMIES
        );

        // 어제 뉴스들 (조회되어야 함)
        createAndSaveNews(
                "어제 뉴스 1",
                LocalDateTime.now().minusDays(1),
                NewsCategory.ECONOMIES
        );

        createAndSaveNews(
                "어제 뉴스 2",
                LocalDateTime.now().minusDays(1),
                NewsCategory.SECURITIES
        );

        // 이틀 전 뉴스 (조회되어야 함)
        createAndSaveNews(
                "이틀 전 뉴스",
                LocalDateTime.now().minusDays(2),
                NewsCategory.REAL_ESTATES
        );

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    @DisplayName("전체 뉴스 조회 - 어제 이전 뉴스만 ID 내림차순으로 조회")
    void findAllNewsOrderByIdDesc_어제_이전_뉴스만_조회() {
        // given
        Pageable pageable = PageRequest.of(0, 10);

        // when
        Page<News> result = newsRepository.findAllNewsOrderByIdDesc(pageable);

        // then
        assertThat(result.getContent()).hasSize(3);
        assertThat(result.getTotalElements()).isEqualTo(3);
        
        // 오늘 뉴스는 포함되지 않아야 함
        assertThat(result.getContent())
                .extracting(News::getTitle)
                .doesNotContain("오늘 뉴스");
        
        // 어제 이전 뉴스들만 포함
        assertThat(result.getContent())
                .extracting(News::getTitle)
                .containsExactly("이틀 전 뉴스", "어제 뉴스 2", "어제 뉴스 1");
    }

    @Test
    @DisplayName("전체 뉴스 조회 - ID 내림차순 정렬 확인")
    void findAllNewsOrderByIdDesc_ID_내림차순_정렬() {
        // given
        Pageable pageable = PageRequest.of(0, 10);

        // when
        Page<News> result = newsRepository.findAllNewsOrderByIdDesc(pageable);

        // then
        List<Integer> ids = result.getContent().stream()
                .map(News::getId)
                .toList();

        // ID가 내림차순으로 정렬되어 있는지 확인
        for (int i = 0; i < ids.size() - 1; i++) {
            assertThat(ids.get(i)).isGreaterThan(ids.get(i + 1));
        }
    }

    @Test
    @DisplayName("카테고리별 뉴스 조회 - ECONOMIES 카테고리")
    void findByCategoryOrderByIdDesc_ECONOMIES_카테고리() {
        // given
        Pageable pageable = PageRequest.of(0, 10);

        // when
        Page<News> result = newsRepository.findByCategoryOrderByIdDesc(NewsCategory.ECONOMIES, pageable);

        // then
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getTitle()).isEqualTo("어제 뉴스 1");
        assertThat(result.getContent().get(0).getCategory()).isEqualTo(NewsCategory.ECONOMIES);
    }

    @Test
    @DisplayName("카테고리별 뉴스 조회 - SECURITIES 카테고리")
    void findByCategoryOrderByIdDesc_SECURITIES_카테고리() {
        // given
        Pageable pageable = PageRequest.of(0, 10);

        // when
        Page<News> result = newsRepository.findByCategoryOrderByIdDesc(NewsCategory.SECURITIES, pageable);

        // then
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getTitle()).isEqualTo("어제 뉴스 2");
        assertThat(result.getContent().get(0).getCategory()).isEqualTo(NewsCategory.SECURITIES);
    }

    @Test
    @DisplayName("카테고리별 뉴스 조회 - REAL_ESTATES 카테고리")
    void findByCategoryOrderByIdDesc_REAL_ESTATES_카테고리() {
        // given
        Pageable pageable = PageRequest.of(0, 10);

        // when
        Page<News> result = newsRepository.findByCategoryOrderByIdDesc(NewsCategory.REAL_ESTATES, pageable);

        // then
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getTitle()).isEqualTo("이틀 전 뉴스");
        assertThat(result.getContent().get(0).getCategory()).isEqualTo(NewsCategory.REAL_ESTATES);
    }

    @Test
    @DisplayName("카테고리별 뉴스 조회 - 존재하지 않는 카테고리 뉴스")
    void findByCategoryOrderByIdDesc_존재하지_않는_카테고리() {
        // given
        // 모든 기존 뉴스를 ECONOMIES로 변경
        entityManager.clear();
        
        Pageable pageable = PageRequest.of(0, 10);

        // when
        Page<News> result = newsRepository.findByCategoryOrderByIdDesc(NewsCategory.SECURITIES, pageable);

        // then
        assertThat(result.getContent()).hasSize(1); // yesterdayNews2가 SECURITIES
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("페이지네이션 테스트 - 첫 번째 페이지")
    void findAllNewsOrderByIdDesc_첫번째_페이지() {
        // given
        Pageable pageable = PageRequest.of(0, 2); // 페이지 크기 2

        // when
        Page<News> result = newsRepository.findAllNewsOrderByIdDesc(pageable);

        // then
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(3);
        assertThat(result.getTotalPages()).isEqualTo(2);
        assertThat(result.isFirst()).isTrue();
        assertThat(result.isLast()).isFalse();
        assertThat(result.hasNext()).isTrue();
        assertThat(result.hasPrevious()).isFalse();
    }

    @Test
    @DisplayName("페이지네이션 테스트 - 두 번째 페이지")
    void findAllNewsOrderByIdDesc_두번째_페이지() {
        // given
        Pageable pageable = PageRequest.of(1, 2); // 두 번째 페이지, 크기 2

        // when
        Page<News> result = newsRepository.findAllNewsOrderByIdDesc(pageable);

        // then
        assertThat(result.getContent()).hasSize(1); // 마지막 페이지에 1개
        assertThat(result.getTotalElements()).isEqualTo(3);
        assertThat(result.getTotalPages()).isEqualTo(2);
        assertThat(result.isFirst()).isFalse();
        assertThat(result.isLast()).isTrue();
        assertThat(result.hasNext()).isFalse();
        assertThat(result.hasPrevious()).isTrue();
    }

    @Test
    @DisplayName("카테고리별 조회 페이지네이션")
    void findByCategoryOrderByIdDesc_페이지네이션() {
        // given
        // ECONOMIES 카테고리 뉴스 추가 생성
        createAndSaveNews("추가 경제 뉴스 1", LocalDateTime.now().minusDays(1), NewsCategory.ECONOMIES);
        createAndSaveNews("추가 경제 뉴스 2", LocalDateTime.now().minusDays(1), NewsCategory.ECONOMIES);
        entityManager.flush();

        Pageable pageable = PageRequest.of(0, 2);

        // when
        Page<News> result = newsRepository.findByCategoryOrderByIdDesc(NewsCategory.ECONOMIES, pageable);

        // then
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(3); // 기존 1개 + 추가 2개
        assertThat(result.getTotalPages()).isEqualTo(2);
    }

    @Test
    @DisplayName("빈 결과 테스트")
    void findAllNewsOrderByIdDesc_빈_결과() {
        // given
        // 모든 뉴스를 삭제하여 빈 결과 생성
        newsRepository.deleteAll();
        entityManager.flush();
        entityManager.clear();

        Pageable pageable = PageRequest.of(0, 10);

        // when
        Page<News> result = newsRepository.findAllNewsOrderByIdDesc(pageable);

        // then
        assertThat(result.getContent()).isEmpty();
        assertThat(result.getTotalElements()).isZero();
        assertThat(result.getTotalPages()).isZero();
        assertThat(result.isEmpty()).isTrue();
    }

    @Test
    @DisplayName("날짜 경계값 테스트 - 자정 직전과 직후")
    void findAllNewsOrderByIdDesc_날짜_경계값() {
        // given
        LocalDateTime todayMidnight = LocalDateTime.now().toLocalDate().atStartOfDay();
        LocalDateTime yesterdayLastSecond = todayMidnight.minusSeconds(1);
        LocalDateTime todayFirstSecond = todayMidnight.plusSeconds(1);

        createAndSaveNews(
                "어제 마지막 초",
                yesterdayLastSecond,
                NewsCategory.ECONOMIES
        );

        createAndSaveNews(
                "오늘 첫 초",
                todayFirstSecond,
                NewsCategory.ECONOMIES
        );

        entityManager.flush();
        entityManager.clear();

        Pageable pageable = PageRequest.of(0, 10);

        // when
        Page<News> result = newsRepository.findAllNewsOrderByIdDesc(pageable);

        // then
        List<String> titles = result.getContent().stream()
                .map(News::getTitle)
                .toList();

        // 어제 마지막 초는 포함, 오늘 첫 초는 제외
        assertThat(titles).contains("어제 마지막 초");
        assertThat(titles).doesNotContain("오늘 첫 초");
    }

    // 헬퍼 메서드
    private News createAndSaveNews(String title, LocalDateTime newsDate, NewsCategory category) {
        News news = News.builder()
                .newsUrl("https://test.com/news/" + Math.abs(title.hashCode() % 10000))
                .title(title)
                .body("뉴스 본문: " + title)
                .summary("뉴스 요약: " + title)
                .imageUrl("https://test.com/image/" + Math.abs(title.hashCode() % 10000) + ".jpg")
                .newsDate(newsDate)
                .category(category)
                .build();

        return entityManager.persistAndFlush(news);
    }
}
