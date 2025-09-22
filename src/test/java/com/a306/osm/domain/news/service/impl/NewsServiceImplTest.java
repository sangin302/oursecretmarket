package com.a306.osm.domain.news.service.impl;

import com.a306.osm.domain.news.dto.request.NewsListRequest;
import com.a306.osm.domain.news.dto.response.NewsListResponse;
import com.a306.osm.domain.news.dto.response.NewsListResponse.NewsItem;
import com.a306.osm.domain.news.entity.News;
import com.a306.osm.domain.news.entity.NewsCategory;
import com.a306.osm.domain.news.mapper.NewsMapper;
import com.a306.osm.domain.news.repository.NewsRepository;
import com.a306.osm.domain.news.validator.NewsValidator;
import com.a306.osm.domain.user.entity.Provider;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.domain.school.entity.School;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("NewsServiceImpl 단위 테스트")
class NewsServiceImplTest {

    @InjectMocks
    private NewsServiceImpl newsService;

    @Mock
    private NewsRepository newsRepository;

    @Mock
    private NewsValidator newsValidator;

    @Mock
    private NewsMapper newsMapper;

    private User testUser;
    private News testNews1;
    private News testNews2;
    private NewsListResponse expectedResponse;

    @BeforeEach
    void setUp() {
        testUser = createTestUser();
        testNews1 = createTestNews(1, "테스트 뉴스 1", NewsCategory.ECONOMIES);
        testNews2 = createTestNews(2, "테스트 뉴스 2", NewsCategory.SECURITIES);
        
        // 예상 응답 데이터 설정
        List<NewsItem> newsItems = List.of(
                createTestNewsItem(1, "테스트 뉴스 1"),
                createTestNewsItem(2, "테스트 뉴스 2")
        );
        expectedResponse = createTestNewsListResponse(newsItems, 2, 1, 6);
    }

    @Test
    @DisplayName("뉴스 목록 조회 성공 - 카테고리 지정")
    void getNewsList_성공_카테고리_지정() {
        // given
        NewsListRequest request = new NewsListRequest("ECONOMIES", 1, 6);
        Page<News> newsPage = new PageImpl<>(List.of(testNews1), PageRequest.of(0, 6), 1);
        
        given(newsRepository.findByCategoryOrderByIdDesc(eq(NewsCategory.ECONOMIES), any(Pageable.class)))
                .willReturn(newsPage);
        given(newsMapper.toNewsListResponse(newsPage)).willReturn(expectedResponse);

        // when
        NewsListResponse response = newsService.getNewsList(request, testUser);

        // then
        assertThat(response).isEqualTo(expectedResponse);
        
        // 메서드 호출 검증
        verify(newsValidator, times(1)).validateNewsListRequest(request);
        verify(newsRepository, times(1)).findByCategoryOrderByIdDesc(eq(NewsCategory.ECONOMIES), any(Pageable.class));
        verify(newsRepository, times(0)).findAllNewsOrderByIdDesc(any(Pageable.class));
        verify(newsMapper, times(1)).toNewsListResponse(newsPage);
    }

    @Test
    @DisplayName("뉴스 목록 조회 성공 - 카테고리 미지정 (전체 조회)")
    void getNewsList_성공_카테고리_미지정() {
        // given
        NewsListRequest request = new NewsListRequest(null, 1, 6);
        Page<News> newsPage = new PageImpl<>(List.of(testNews1, testNews2), PageRequest.of(0, 6), 2);
        
        given(newsRepository.findAllNewsOrderByIdDesc(any(Pageable.class))).willReturn(newsPage);
        given(newsMapper.toNewsListResponse(newsPage)).willReturn(expectedResponse);

        // when
        NewsListResponse response = newsService.getNewsList(request, testUser);

        // then
        assertThat(response).isEqualTo(expectedResponse);
        
        // 메서드 호출 검증
        verify(newsValidator, times(1)).validateNewsListRequest(request);
        verify(newsRepository, times(1)).findAllNewsOrderByIdDesc(any(Pageable.class));
        verify(newsRepository, times(0)).findByCategoryOrderByIdDesc(any(NewsCategory.class), any(Pageable.class));
        verify(newsMapper, times(1)).toNewsListResponse(newsPage);
    }

    @Test
    @DisplayName("뉴스 목록 조회 성공 - 빈 문자열 카테고리 (전체 조회)")
    void getNewsList_성공_빈_문자열_카테고리() {
        // given
        NewsListRequest request = new NewsListRequest("", 1, 6);
        Page<News> newsPage = new PageImpl<>(List.of(testNews1, testNews2), PageRequest.of(0, 6), 2);
        
        given(newsRepository.findAllNewsOrderByIdDesc(any(Pageable.class))).willReturn(newsPage);
        given(newsMapper.toNewsListResponse(newsPage)).willReturn(expectedResponse);

        // when
        NewsListResponse response = newsService.getNewsList(request, testUser);

        // then
        assertThat(response).isEqualTo(expectedResponse);
        verify(newsRepository, times(1)).findAllNewsOrderByIdDesc(any(Pageable.class));
        verify(newsRepository, times(0)).findByCategoryOrderByIdDesc(any(NewsCategory.class), any(Pageable.class));
    }

    @ParameterizedTest
    @DisplayName("뉴스 목록 조회 성공 - 기본값 적용 테스트")
    @MethodSource("기본값_적용_테스트_데이터")
    void getNewsList_성공_기본값_적용(Integer requestPage, Integer requestSize, int expectedPage, int expectedSize) {
        // given
        NewsListRequest request = new NewsListRequest("ECONOMIES", requestPage, requestSize);
        Page<News> newsPage = new PageImpl<>(List.of(testNews1), PageRequest.of(expectedPage, expectedSize), 1);
        
        given(newsRepository.findByCategoryOrderByIdDesc(any(NewsCategory.class), any(Pageable.class)))
                .willReturn(newsPage);
        given(newsMapper.toNewsListResponse(newsPage)).willReturn(expectedResponse);

        // when
        newsService.getNewsList(request, testUser);

        // then
        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(newsRepository).findByCategoryOrderByIdDesc(any(NewsCategory.class), pageableCaptor.capture());
        
        Pageable capturedPageable = pageableCaptor.getValue();
        assertThat(capturedPageable.getPageNumber()).isEqualTo(expectedPage);
        assertThat(capturedPageable.getPageSize()).isEqualTo(expectedSize);
    }

    static Stream<Arguments> 기본값_적용_테스트_데이터() {
        return Stream.of(
                // requestPage, requestSize, expectedPage(0-based), expectedSize
                Arguments.of(null, null, 0, 6),        // 모두 기본값
                Arguments.of(1, null, 0, 6),           // page만 지정
                Arguments.of(null, 10, 0, 10),         // size만 지정
                Arguments.of(2, 5, 1, 5),              // 모두 지정
                Arguments.of(10, 3, 9, 3)              // 큰 페이지 번호
        );
    }

    @ParameterizedTest
    @DisplayName("뉴스 목록 조회 성공 - 다양한 카테고리")
    @MethodSource("카테고리_테스트_데이터")
    void getNewsList_성공_다양한_카테고리(String categoryString, NewsCategory expectedCategory) {
        // given
        NewsListRequest request = new NewsListRequest(categoryString, 1, 6);
        Page<News> newsPage = new PageImpl<>(List.of(testNews1), PageRequest.of(0, 6), 1);
        
        given(newsRepository.findByCategoryOrderByIdDesc(eq(expectedCategory), any(Pageable.class)))
                .willReturn(newsPage);
        given(newsMapper.toNewsListResponse(newsPage)).willReturn(expectedResponse);

        // when
        newsService.getNewsList(request, testUser);

        // then
        verify(newsRepository, times(1)).findByCategoryOrderByIdDesc(eq(expectedCategory), any(Pageable.class));
    }

    static Stream<Arguments> 카테고리_테스트_데이터() {
        return Stream.of(
                Arguments.of("SECURITIES", NewsCategory.SECURITIES),
                Arguments.of("REAL_ESTATES", NewsCategory.REAL_ESTATES),
                Arguments.of("ECONOMIES", NewsCategory.ECONOMIES)
        );
    }

    @Test
    @DisplayName("뉴스 목록 조회 성공 - 빈 결과")
    void getNewsList_성공_빈_결과() {
        // given
        NewsListRequest request = new NewsListRequest("ECONOMIES", 1, 6);
        Page<News> emptyPage = new PageImpl<>(List.of(), PageRequest.of(0, 6), 0);
        NewsListResponse emptyResponse = createTestNewsListResponse(List.of(), 0, 1, 6);
        
        given(newsRepository.findByCategoryOrderByIdDesc(any(NewsCategory.class), any(Pageable.class)))
                .willReturn(emptyPage);
        given(newsMapper.toNewsListResponse(emptyPage)).willReturn(emptyResponse);

        // when
        NewsListResponse response = newsService.getNewsList(request, testUser);

        // then
        assertThat(response).isEqualTo(emptyResponse);
        assertThat(response.content()).isEmpty();
        assertThat(response.totalElements()).isZero();
    }

    @Test
    @DisplayName("뉴스 목록 조회 - Validator 호출 확인")
    void getNewsList_Validator_호출_확인() {
        // given
        NewsListRequest request = new NewsListRequest("ECONOMIES", 1, 6);
        Page<News> newsPage = new PageImpl<>(List.of(testNews1), PageRequest.of(0, 6), 1);
        
        given(newsRepository.findByCategoryOrderByIdDesc(any(NewsCategory.class), any(Pageable.class)))
                .willReturn(newsPage);
        given(newsMapper.toNewsListResponse(newsPage)).willReturn(expectedResponse);

        // when
        newsService.getNewsList(request, testUser);

        // then
        verify(newsValidator, times(1)).validateNewsListRequest(request);
    }

    // 테스트용 헬퍼 메서드들
    private User createTestUser() {
        School school = new School("테스트 학교", "테스트시", false);

        return User.builder()
                .uuid(UUID.randomUUID())
                .email("test@example.com")
                .nickname("테스트유저")
                .name("테스트")
                .password("password123!")
                .grade(2)
                .className("1")
                .school(school)
                .provider(Provider.LOCAL)
                .ssal(1000)
                .boolBlocked(false)
                .boolActive(true)
                .quizStreak(0)
                .accumulatedSsal(0)
                .build();
    }

    private News createTestNews(int id, String title, NewsCategory category) {
        return News.builder()
                .newsUrl("https://test.com/news/" + id)
                .title(title)
                .body("테스트 뉴스 본문 " + id)
                .summary("테스트 뉴스 요약 " + id)
                .imageUrl("https://test.com/image/" + id + ".jpg")
                .newsDate(LocalDateTime.now().minusDays(1))
                .category(category)
                .build();
    }

    private NewsItem createTestNewsItem(int id, String title) {
        return new NewsItem(
                id,
                title,
                "테스트 뉴스 요약 " + id,
                NewsCategory.ECONOMIES.toString(),
                LocalDateTime.now().minusDays(1),
                "https://test.com/news/" + id,
                "https://test.com/image/" + id + ".jpg",
                LocalDateTime.now().minusDays(1)
        );
    }

    private NewsListResponse createTestNewsListResponse(List<NewsItem> content, int totalElements, int currentPage, int pageSize) {
        return new NewsListResponse(
                content,
                createTestPageInfo(currentPage - 1, pageSize),
                totalElements <= pageSize,            // last
                (totalElements + pageSize - 1) / pageSize, // totalPages
                totalElements,                       // totalElements
                currentPage == 1,                    // first
                pageSize,                           // size
                currentPage - 1,                    // number (0-based)
                createTestSortInfo(),               // sort
                content.size(),                     // numberOfElements
                content.isEmpty()                   // empty
        );
    }

    private NewsListResponse.PageInfo createTestPageInfo(int pageNumber, int pageSize) {
        return new NewsListResponse.PageInfo(
                pageNumber,
                pageSize,
                createTestSortInfo(),
                pageNumber * pageSize,
                true,
                false
        );
    }

    private NewsListResponse.SortInfo createTestSortInfo() {
        return new NewsListResponse.SortInfo(true, false, true);
    }
}
