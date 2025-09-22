package com.a306.osm.domain.news.mapper;

import com.a306.osm.domain.news.dto.response.NewsListResponse;
import com.a306.osm.domain.news.dto.response.NewsListResponse.NewsItem;
import com.a306.osm.domain.news.entity.News;
import com.a306.osm.domain.news.entity.NewsCategory;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("NewsMapper 통합 테스트")
class NewsMapperTest {

    private NewsMapper newsMapper;

    private News testNews1;
    private News testNews2;
    private LocalDateTime testDateTime;

    @BeforeEach
    void setUp() {
        newsMapper = Mappers.getMapper(NewsMapper.class);
        testDateTime = LocalDateTime.of(2024, 9, 21, 15, 30, 45);
        
        testNews1 = News.builder()
                .newsUrl("https://example.com/news/1")
                .title("테스트 뉴스 제목 1")
                .body("테스트 뉴스 본문 1")
                .summary("테스트 뉴스 요약 1")
                .imageUrl("https://example.com/image/1.jpg")
                .newsDate(testDateTime)
                .category(NewsCategory.ECONOMIES)
                .build();

        testNews2 = News.builder()
                .newsUrl("https://example.com/news/2")
                .title("테스트 뉴스 제목 2")
                .body("테스트 뉴스 본문 2")
                .summary("테스트 뉴스 요약 2")
                .imageUrl("https://example.com/image/2.jpg")
                .newsDate(testDateTime.minusHours(2))
                .category(NewsCategory.SECURITIES)
                .build();

        // ID 설정 (실제 환경에서는 JPA가 자동 설정)
        setNewsId(testNews1, 1);
        setNewsId(testNews2, 2);
    }

    @Test
    @DisplayName("Page<News>를 NewsListResponse로 변환 - 개별 NewsItem 확인")
    void toNewsListResponse_개별_NewsItem_확인() {
        // given
        List<News> newsList = List.of(testNews1);
        Pageable pageable = PageRequest.of(0, 1);
        Page<News> newsPage = new PageImpl<>(newsList, pageable, 1);

        // when
        NewsListResponse response = newsMapper.toNewsListResponse(newsPage);

        // then
        assertThat(response).isNotNull();
        assertThat(response.content()).hasSize(1);
        
        NewsItem newsItem = response.content().get(0);
        assertThat(newsItem.id()).isEqualTo(1);
        assertThat(newsItem.title()).isEqualTo("테스트 뉴스 제목 1");
        assertThat(newsItem.summary()).isEqualTo("테스트 뉴스 요약 1");
        assertThat(newsItem.category()).isEqualTo("ECONOMIES");
        assertThat(newsItem.newsDate()).isEqualTo(testDateTime);
        assertThat(newsItem.newsUrl()).isEqualTo("https://example.com/news/1");
        assertThat(newsItem.imageUrl()).isEqualTo("https://example.com/image/1.jpg");
        // createdAt은 JPA Auditing에 의해 설정되므로 테스트에서는 null
        assertThat(newsItem.createdAt()).isNull();
    }

    @Test
    @DisplayName("Page<News>를 NewsListResponse로 변환")
    void toNewsListResponse_변환_성공() {
        // given
        List<News> newsList = List.of(testNews1, testNews2);
        Pageable pageable = PageRequest.of(0, 2);
        Page<News> newsPage = new PageImpl<>(newsList, pageable, 10); // totalElements = 10

        // when
        NewsListResponse response = newsMapper.toNewsListResponse(newsPage);

        // then
        assertThat(response).isNotNull();
        
        // content 검증
        assertThat(response.content()).hasSize(2);
        assertThat(response.content().get(0).id()).isEqualTo(1);
        assertThat(response.content().get(1).id()).isEqualTo(2);
        
        // pageable 정보 검증
        assertThat(response.pageable()).isNotNull();
        assertThat(response.pageable().pageNumber()).isEqualTo(0);
        assertThat(response.pageable().pageSize()).isEqualTo(2);
        assertThat(response.pageable().offset()).isEqualTo(0);
        assertThat(response.pageable().paged()).isTrue();
        assertThat(response.pageable().unpaged()).isFalse();
        
        // 페이지 메타데이터 검증
        assertThat(response.first()).isTrue();
        assertThat(response.last()).isFalse(); // 10개 중 2개만 조회했으므로
        assertThat(response.totalPages()).isEqualTo(5); // 10/2 = 5
        assertThat(response.totalElements()).isEqualTo(10);
        assertThat(response.size()).isEqualTo(2);
        assertThat(response.number()).isEqualTo(0);
        assertThat(response.numberOfElements()).isEqualTo(2);
        assertThat(response.empty()).isFalse();
    }

    @Test
    @DisplayName("빈 Page를 NewsListResponse로 변환")
    void toNewsListResponse_빈_페이지_변환() {
        // given
        Pageable pageable = PageRequest.of(0, 5);
        Page<News> emptyPage = new PageImpl<>(List.of(), pageable, 0);

        // when
        NewsListResponse response = newsMapper.toNewsListResponse(emptyPage);

        // then
        assertThat(response).isNotNull();
        assertThat(response.content()).isEmpty();
        assertThat(response.totalElements()).isZero();
        assertThat(response.totalPages()).isZero();
        assertThat(response.numberOfElements()).isZero();
        assertThat(response.empty()).isTrue();
        assertThat(response.first()).isTrue();
        assertThat(response.last()).isTrue();
    }

    @Test
    @DisplayName("마지막 페이지 NewsListResponse 변환")
    void toNewsListResponse_마지막_페이지() {
        // given
        List<News> newsList = List.of(testNews1); // 1개만
        Pageable pageable = PageRequest.of(2, 2); // 3번째 페이지, 크기 2
        Page<News> lastPage = new PageImpl<>(newsList, pageable, 5); // 전체 5개

        // when
        NewsListResponse response = newsMapper.toNewsListResponse(lastPage);

        // then
        assertThat(response.first()).isFalse();
        assertThat(response.last()).isTrue();
        assertThat(response.totalPages()).isEqualTo(3); // 5/2 = 2.5 -> 3
        assertThat(response.number()).isEqualTo(2);
        assertThat(response.numberOfElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("다양한 뉴스 카테고리 매핑")
    void toNewsListResponse_다양한_카테고리_매핑() {
        // given
        News securitiesNews = createNewsWithCategory(NewsCategory.SECURITIES);
        News realEstatesNews = createNewsWithCategory(NewsCategory.REAL_ESTATES);
        News economiesNews = createNewsWithCategory(NewsCategory.ECONOMIES);
        
        List<News> newsList = List.of(securitiesNews, realEstatesNews, economiesNews);
        Pageable pageable = PageRequest.of(0, 3);
        Page<News> newsPage = new PageImpl<>(newsList, pageable, 3);

        // when
        NewsListResponse response = newsMapper.toNewsListResponse(newsPage);

        // then
        assertThat(response.content()).hasSize(3);
        assertThat(response.content().get(0).category()).isEqualTo("SECURITIES");
        assertThat(response.content().get(1).category()).isEqualTo("REAL_ESTATES");
        assertThat(response.content().get(2).category()).isEqualTo("ECONOMIES");
    }

    @Test
    @DisplayName("null 이미지 URL 처리")
    void toNewsListResponse_null_이미지_URL() {
        // given
        News newsWithoutImage = News.builder()
                .newsUrl("https://example.com/news/3")
                .title("이미지 없는 뉴스")
                .body("본문")
                .summary("요약")
                .imageUrl(null) // null 이미지 URL
                .newsDate(testDateTime)
                .category(NewsCategory.ECONOMIES)
                .build();
        setNewsId(newsWithoutImage, 3);
        
        List<News> newsList = List.of(newsWithoutImage);
        Pageable pageable = PageRequest.of(0, 1);
        Page<News> newsPage = new PageImpl<>(newsList, pageable, 1);

        // when
        NewsListResponse response = newsMapper.toNewsListResponse(newsPage);

        // then
        assertThat(response.content().get(0).imageUrl()).isNull();
    }

    @Test
    @DisplayName("페이지네이션 정보 상세 검증")
    void toNewsListResponse_페이지네이션_상세_검증() {
        // given
        List<News> newsList = List.of(testNews1, testNews2);
        Pageable pageable = PageRequest.of(1, 2); // 2번째 페이지
        Page<News> newsPage = new PageImpl<>(newsList, pageable, 7); // 전체 7개

        // when
        NewsListResponse response = newsMapper.toNewsListResponse(newsPage);

        // then
        // pageable 상세 정보
        NewsListResponse.PageInfo pageableInfo = response.pageable();
        assertThat(pageableInfo.pageNumber()).isEqualTo(1);
        assertThat(pageableInfo.pageSize()).isEqualTo(2);
        assertThat(pageableInfo.offset()).isEqualTo(2); // 1 * 2 = 2
        assertThat(pageableInfo.paged()).isTrue();
        assertThat(pageableInfo.unpaged()).isFalse();

        // sort 정보
        NewsListResponse.SortInfo sortInfo = pageableInfo.sort();
        assertThat(sortInfo).isNotNull();
        assertThat(sortInfo.empty()).isTrue();
        assertThat(sortInfo.sorted()).isFalse();
        assertThat(sortInfo.unsorted()).isTrue();

        // 메인 페이지 정보
        assertThat(response.first()).isFalse();
        assertThat(response.last()).isFalse(); // 7개 중 3-4번째이므로 마지막이 아님
        assertThat(response.totalPages()).isEqualTo(4); // 7/2 = 3.5 -> 4
        assertThat(response.number()).isEqualTo(1);
    }

    @Test
    @DisplayName("날짜 형식 변환 검증")
    void toNewsListResponse_날짜_형식_검증() {
        // given
        LocalDateTime specificDateTime = LocalDateTime.of(2024, 12, 31, 23, 59, 59);
        News news = News.builder()
                .newsUrl("https://example.com/news/date")
                .title("날짜 테스트 뉴스")
                .body("본문")
                .summary("요약")
                .imageUrl("https://example.com/image.jpg")
                .newsDate(specificDateTime)
                .category(NewsCategory.ECONOMIES)
                .build();
        setNewsId(news, 100);
        
        List<News> newsList = List.of(news);
        Pageable pageable = PageRequest.of(0, 1);
        Page<News> newsPage = new PageImpl<>(newsList, pageable, 1);

        // when
        NewsListResponse response = newsMapper.toNewsListResponse(newsPage);

        // then
        NewsItem newsItem = response.content().get(0);
        assertThat(newsItem.newsDate()).isEqualTo(specificDateTime);
        // createdAt은 JPA Auditing에 의해 설정되므로 테스트에서는 null
        assertThat(newsItem.createdAt()).isNull();
    }

    // 헬퍼 메서드들
    private News createNewsWithCategory(NewsCategory category) {
        News news = News.builder()
                .newsUrl("https://example.com/news/" + category.name().toLowerCase())
                .title("테스트 뉴스 - " + category.name())
                .body("본문")
                .summary("요약")
                .imageUrl("https://example.com/image.jpg")
                .newsDate(testDateTime)
                .category(category)
                .build();
        setNewsId(news, category.ordinal() + 10);
        return news;
    }

    private void setNewsId(News news, Integer id) {
        // 리플렉션을 사용하여 ID 설정 (테스트 목적)
        try {
            java.lang.reflect.Field idField = news.getClass().getSuperclass().getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(news, id);
        } catch (Exception e) {
            throw new RuntimeException("ID 설정 실패", e);
        }
    }
}
