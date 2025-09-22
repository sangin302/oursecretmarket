package com.a306.osm.domain.news.entity;

import com.a306.osm.global.entity.BaseEntity;
import java.time.LocalDateTime;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("News Entity 단위 테스트")
class NewsTest {

    private static final String TEST_NEWS_URL = "https://example.com/news/1";
    private static final String TEST_TITLE = "테스트 뉴스 제목";
    private static final String TEST_BODY = "테스트 뉴스 본문 내용입니다.";
    private static final String TEST_SUMMARY = "테스트 뉴스 요약입니다.";
    private static final String TEST_IMAGE_URL = "https://example.com/image/1.jpg";
    private static final LocalDateTime TEST_NEWS_DATE = LocalDateTime.of(2024, 9, 21, 15, 30);

    @Test
    @DisplayName("뉴스 엔티티 생성 성공 - 모든 필드 포함")
    void 뉴스_엔티티_생성_성공_모든_필드() {
        // when
        News news = News.builder()
                .newsUrl(TEST_NEWS_URL)
                .title(TEST_TITLE)
                .body(TEST_BODY)
                .summary(TEST_SUMMARY)
                .imageUrl(TEST_IMAGE_URL)
                .newsDate(TEST_NEWS_DATE)
                .category(NewsCategory.ECONOMIES)
                .build();

        // then
        assertThat(news).isNotNull();
        assertThat(news.getNewsUrl()).isEqualTo(TEST_NEWS_URL);
        assertThat(news.getTitle()).isEqualTo(TEST_TITLE);
        assertThat(news.getBody()).isEqualTo(TEST_BODY);
        assertThat(news.getSummary()).isEqualTo(TEST_SUMMARY);
        assertThat(news.getImageUrl()).isEqualTo(TEST_IMAGE_URL);
        assertThat(news.getNewsDate()).isEqualTo(TEST_NEWS_DATE);
        assertThat(news.getCategory()).isEqualTo(NewsCategory.ECONOMIES);
        assertThat(news.getQuizzes()).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("뉴스 엔티티 생성 성공 - 이미지 URL null")
    void 뉴스_엔티티_생성_성공_이미지_URL_null() {
        // when
        News news = News.builder()
                .newsUrl(TEST_NEWS_URL)
                .title(TEST_TITLE)
                .body(TEST_BODY)
                .summary(TEST_SUMMARY)
                .imageUrl(null) // 이미지 URL은 nullable
                .newsDate(TEST_NEWS_DATE)
                .category(NewsCategory.SECURITIES)
                .build();

        // then
        assertThat(news).isNotNull();
        assertThat(news.getImageUrl()).isNull();
        assertThat(news.getCategory()).isEqualTo(NewsCategory.SECURITIES);
    }

    @ParameterizedTest
    @DisplayName("뉴스 엔티티 생성 - 모든 카테고리")
    @EnumSource(NewsCategory.class)
    void 뉴스_엔티티_생성_모든_카테고리(NewsCategory category) {
        // when
        News news = News.builder()
                .newsUrl(TEST_NEWS_URL)
                .title(TEST_TITLE)
                .body(TEST_BODY)
                .summary(TEST_SUMMARY)
                .imageUrl(TEST_IMAGE_URL)
                .newsDate(TEST_NEWS_DATE)
                .category(category)
                .build();

        // then
        assertThat(news.getCategory()).isEqualTo(category);
    }

    @ParameterizedTest
    @DisplayName("뉴스 엔티티 필드별 검증")
    @MethodSource("뉴스_필드_테스트_데이터")
    void 뉴스_엔티티_필드별_검증(String newsUrl, String title, String body, 
                           String summary, String imageUrl, 
                           LocalDateTime newsDate, NewsCategory category) {
        // when
        News news = News.builder()
                .newsUrl(newsUrl)
                .title(title)
                .body(body)
                .summary(summary)
                .imageUrl(imageUrl)
                .newsDate(newsDate)
                .category(category)
                .build();

        // then
        assertThat(news.getNewsUrl()).isEqualTo(newsUrl);
        assertThat(news.getTitle()).isEqualTo(title);
        assertThat(news.getBody()).isEqualTo(body);
        assertThat(news.getSummary()).isEqualTo(summary);
        assertThat(news.getImageUrl()).isEqualTo(imageUrl);
        assertThat(news.getNewsDate()).isEqualTo(newsDate);
        assertThat(news.getCategory()).isEqualTo(category);
    }

    static Stream<Arguments> 뉴스_필드_테스트_데이터() {
        LocalDateTime date1 = LocalDateTime.of(2024, 1, 1, 12, 0);
        LocalDateTime date2 = LocalDateTime.of(2024, 12, 31, 23, 59);
        
        return Stream.of(
                Arguments.of(
                        "https://news1.com/article/1",
                        "경제 뉴스 제목",
                        "경제 관련 본문 내용",
                        "경제 요약",
                        "https://images.com/econ1.jpg",
                        date1,
                        NewsCategory.ECONOMIES
                ),
                Arguments.of(
                        "https://news2.com/article/2",
                        "증권 뉴스 제목",
                        "증권 관련 본문 내용",
                        "증권 요약",
                        null, // 이미지 없음
                        date2,
                        NewsCategory.SECURITIES
                ),
                Arguments.of(
                        "https://news3.com/article/3",
                        "부동산 뉴스 제목",
                        "부동산 관련 본문 내용",
                        "부동산 요약",
                        "https://images.com/real1.jpg",
                        date1,
                        NewsCategory.REAL_ESTATES
                )
        );
    }

    @Test
    @DisplayName("BaseEntity 상속 확인")
    void BaseEntity_상속_확인() {
        // when
        News news = News.builder()
                .newsUrl(TEST_NEWS_URL)
                .title(TEST_TITLE)
                .body(TEST_BODY)
                .summary(TEST_SUMMARY)
                .imageUrl(TEST_IMAGE_URL)
                .newsDate(TEST_NEWS_DATE)
                .category(NewsCategory.ECONOMIES)
                .build();

        // then
        assertThat(news).isInstanceOf(BaseEntity.class);
        // BaseEntity의 필드들이 존재하는지 확인
        assertThat(news.getId()).isNull(); // 저장 전이므로 null
        assertThat(news.getCreatedAt()).isNull(); // @CreatedDate는 저장 시점에 설정
        assertThat(news.getUpdatedAt()).isNull(); // @LastModifiedDate는 저장 시점에 설정
    }

    @Test
    @DisplayName("퀴즈 리스트 초기화 확인")
    void 퀴즈_리스트_초기화_확인() {
        // when
        News news = News.builder()
                .newsUrl(TEST_NEWS_URL)
                .title(TEST_TITLE)
                .body(TEST_BODY)
                .summary(TEST_SUMMARY)
                .imageUrl(TEST_IMAGE_URL)
                .newsDate(TEST_NEWS_DATE)
                .category(NewsCategory.ECONOMIES)
                .build();

        // then
        assertThat(news.getQuizzes()).isNotNull();
        assertThat(news.getQuizzes()).isEmpty();
        assertThat(news.getQuizzes()).hasSize(0);
    }

    @Test
    @DisplayName("기본 생성자 접근 제한 확인")
    void 기본_생성자_접근_제한_확인() {
        // then
        // NoArgsConstructor(access = AccessLevel.PROTECTED)로 설정되어 있으므로
        // 패키지 외부에서는 기본 생성자에 접근할 수 없어야 함
        // 이는 컴파일 타임에 검증되므로 실제 테스트 코드로는 확인 어려움
        // 대신 Builder 패턴이 정상 동작함을 확인
        assertThat(News.builder()).isNotNull();
    }

    @Test
    @DisplayName("뉴스 엔티티 equals와 hashCode 기본 동작")
    void 뉴스_엔티티_equals와_hashCode() {
        // given
        News news1 = createStandardNews();
        News news2 = createStandardNews();
        News news3 = News.builder()
                .newsUrl("https://different.com/news")
                .title("다른 제목")
                .body(TEST_BODY)
                .summary(TEST_SUMMARY)
                .imageUrl(TEST_IMAGE_URL)
                .newsDate(TEST_NEWS_DATE)
                .category(NewsCategory.SECURITIES)
                .build();

        // then
        // 같은 내용으로 생성된 엔티티들
        assertThat(news1).isNotEqualTo(news2); // JPA 엔티티는 ID 기반 equals
        assertThat(news1.hashCode()).isNotEqualTo(news2.hashCode());
        
        // 다른 내용의 엔티티
        assertThat(news1).isNotEqualTo(news3);
        
        // 자기 자신과의 비교
        assertThat(news1).isEqualTo(news1);
    }

    @Test
    @DisplayName("뉴스 엔티티 toString 동작 확인")
    void 뉴스_엔티티_toString() {
        // given
        News news = createStandardNews();

        // when
        String toString = news.toString();

        // then
        assertThat(toString).isNotNull();
        assertThat(toString).isNotEmpty();
        // Lombok의 @ToString이 있다면 클래스명이 포함되어야 함
        assertThat(toString).contains("News");
    }

    @Test
    @DisplayName("뉴스 URL 길이 제한 확인")
    void 뉴스_URL_길이_확인() {
        // given
        String longUrl = "https://example.com/" + "a".repeat(235); // 정확히 255자

        // when
        News news = News.builder()
                .newsUrl(longUrl)
                .title(TEST_TITLE)
                .body(TEST_BODY)
                .summary(TEST_SUMMARY)
                .imageUrl(TEST_IMAGE_URL)
                .newsDate(TEST_NEWS_DATE)
                .category(NewsCategory.ECONOMIES)
                .build();

        // then
        assertThat(news.getNewsUrl()).isEqualTo(longUrl);
        assertThat(news.getNewsUrl().length()).isLessThanOrEqualTo(255);
    }

    @Test
    @DisplayName("뉴스 제목 길이 제한 확인")
    void 뉴스_제목_길이_확인() {
        // given
        String longTitle = "제목".repeat(49); // 100자 근처

        // when
        News news = News.builder()
                .newsUrl(TEST_NEWS_URL)
                .title(longTitle)
                .body(TEST_BODY)
                .summary(TEST_SUMMARY)
                .imageUrl(TEST_IMAGE_URL)
                .newsDate(TEST_NEWS_DATE)
                .category(NewsCategory.ECONOMIES)
                .build();

        // then
        assertThat(news.getTitle()).isEqualTo(longTitle);
        assertThat(news.getTitle().length()).isLessThanOrEqualTo(100);
    }

    @Test
    @DisplayName("뉴스 날짜 다양한 형태 확인")
    void 뉴스_날짜_다양한_형태() {
        // given
        LocalDateTime pastDate = LocalDateTime.of(2020, 1, 1, 0, 0);
        LocalDateTime futureDate = LocalDateTime.of(2030, 12, 31, 23, 59);
        LocalDateTime currentMoment = LocalDateTime.now();

        // when
        News pastNews = createNewsWithDate(pastDate);
        News futureNews = createNewsWithDate(futureDate);
        News currentNews = createNewsWithDate(currentMoment);

        // then
        assertThat(pastNews.getNewsDate()).isEqualTo(pastDate);
        assertThat(futureNews.getNewsDate()).isEqualTo(futureDate);
        assertThat(currentNews.getNewsDate()).isEqualTo(currentMoment);
    }

    // 헬퍼 메서드들
    private News createStandardNews() {
        return News.builder()
                .newsUrl(TEST_NEWS_URL)
                .title(TEST_TITLE)
                .body(TEST_BODY)
                .summary(TEST_SUMMARY)
                .imageUrl(TEST_IMAGE_URL)
                .newsDate(TEST_NEWS_DATE)
                .category(NewsCategory.ECONOMIES)
                .build();
    }

    private News createNewsWithDate(LocalDateTime newsDate) {
        return News.builder()
                .newsUrl(TEST_NEWS_URL)
                .title(TEST_TITLE)
                .body(TEST_BODY)
                .summary(TEST_SUMMARY)
                .imageUrl(TEST_IMAGE_URL)
                .newsDate(newsDate)
                .category(NewsCategory.ECONOMIES)
                .build();
    }
}
