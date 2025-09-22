package com.a306.osm.domain.news.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.a306.osm.domain.news.dto.request.NewsListRequest;
import com.a306.osm.domain.news.dto.response.FavoritesNewsResponse;
import com.a306.osm.domain.news.dto.response.NewsListResponse;
import com.a306.osm.domain.news.dto.response.RecentNewsResponse;
import com.a306.osm.domain.news.entity.News;
import com.a306.osm.domain.news.entity.NewsCategory;
import com.a306.osm.domain.news.mapper.NewsMapper;
import com.a306.osm.domain.news.repository.NewsRepository;
import com.a306.osm.domain.news.validator.NewsValidator;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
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
import org.springframework.data.domain.Pageable;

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

    @Mock
    private User testUser;

    private News testNews;
    private NewsListResponse expectedResponse;
    private RecentNewsResponse expectedRecentResponse;
    private FavoritesNewsResponse expectedFavoritesResponse;

    @BeforeEach
    void setUp() {
        given(testUser.getId()).willReturn(1);
        testNews = News.builder().title("Test News").build();
        expectedResponse = new NewsListResponse(Collections.emptyList(), null, true, 1, 1, true, 10, 0, null, 0, true);
        expectedRecentResponse = new RecentNewsResponse(Collections.emptyList());
        expectedFavoritesResponse = new FavoritesNewsResponse(Collections.emptyList());
    }

    @Test
    void 카테고리를_지정한_뉴스_목록_조회에_성공한다() {
        String category = "ECONOMIES";
        NewsListRequest request = new NewsListRequest(1, 6);
        Page<News> newsPage = new PageImpl<>(List.of(testNews));
        given(newsRepository.findNewsByCriteria(eq(NewsCategory.ECONOMIES), any(Pageable.class))).willReturn(newsPage);
        given(newsMapper.toNewsListResponse(newsPage)).willReturn(expectedResponse);

        NewsListResponse response = newsService.getNewsList(category, request, testUser);

        assertThat(response).isEqualTo(expectedResponse);
        verify(newsValidator).validateNewsListRequest(request);
        verify(newsValidator).validateCategory(category);
        verify(newsRepository).findNewsByCriteria(eq(NewsCategory.ECONOMIES), any(Pageable.class));
        verify(newsMapper).toNewsListResponse(newsPage);
    }

    @Test
    void 카테고리_미지정해도_뉴스_목록_조회에_성공한다() {
        String category = null;
        NewsListRequest request = new NewsListRequest(1, 6);
        Page<News> newsPage = new PageImpl<>(List.of(testNews));
        given(newsRepository.findNewsByCriteria(eq(null), any(Pageable.class))).willReturn(newsPage);
        given(newsMapper.toNewsListResponse(newsPage)).willReturn(expectedResponse);

        NewsListResponse response = newsService.getNewsList(category, request, testUser);

        assertThat(response).isEqualTo(expectedResponse);
        verify(newsValidator).validateNewsListRequest(request);
        verify(newsValidator).validateCategory(category);
        verify(newsRepository).findNewsByCriteria(eq(null), any(Pageable.class));
        verify(newsMapper).toNewsListResponse(newsPage);
    }

    @Test
    void 빈_문자열_카테고리로_조회하면_전체가_조회된다() {
        String category = "";
        NewsListRequest request = new NewsListRequest(1, 6);
        Page<News> newsPage = new PageImpl<>(List.of(testNews));
        given(newsRepository.findNewsByCriteria(eq(null), any(Pageable.class))).willReturn(newsPage);
        given(newsMapper.toNewsListResponse(newsPage)).willReturn(expectedResponse);

        NewsListResponse response = newsService.getNewsList(category, request, testUser);

        assertThat(response).isEqualTo(expectedResponse);
        verify(newsRepository).findNewsByCriteria(eq(null), any(Pageable.class));
    }

    @ParameterizedTest
    @MethodSource("defaultPaginationArguments")
    void 기본값_적용_뉴스_목록_조회(Integer reqPage, Integer reqSize, int expectedPage, int expectedSize) {
        NewsListRequest request = new NewsListRequest(reqPage, reqSize);
        Page<News> newsPage = new PageImpl<>(Collections.emptyList());
        given(newsRepository.findNewsByCriteria(any(), any(Pageable.class))).willReturn(newsPage);
        given(newsMapper.toNewsListResponse(any())).willReturn(expectedResponse);

        newsService.getNewsList(null, request, testUser);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(newsRepository).findNewsByCriteria(any(), pageableCaptor.capture());
        Pageable captured = pageableCaptor.getValue();
        assertThat(captured.getPageNumber()).isEqualTo(expectedPage);
        assertThat(captured.getPageSize()).isEqualTo(expectedSize);
    }

    static Stream<Arguments> defaultPaginationArguments() {
        return Stream.of(
                Arguments.of(null, null, 0, 6),
                Arguments.of(1, null, 0, 6),
                Arguments.of(null, 10, 0, 10),
                Arguments.of(2, 5, 1, 5)
        );
    }

    @Test
    void 빈_결과가_성공적으로_조회된다() {
        String category = "ECONOMIES";
        NewsListRequest request = new NewsListRequest(1, 6);
        Page<News> emptyPage = Page.empty();
        given(newsRepository.findNewsByCriteria(any(), any())).willReturn(emptyPage);
        given(newsMapper.toNewsListResponse(emptyPage)).willReturn(expectedResponse);

        NewsListResponse response = newsService.getNewsList(category, request, testUser);

        assertThat(response).isEqualTo(expectedResponse);
    }

    @Test
    @DisplayName("카테고리를_지정한_최근_뉴스_조회에_성공한다")
    void 카테고리를_지정한_최근_뉴스_조회에_성공한다() {
        // given
        String category = "ECONOMIES";
        List<News> mockNews = List.of(
                News.builder().title("Test News 1").category(NewsCategory.ECONOMIES).build(),
                News.builder().title("Test News 2").category(NewsCategory.ECONOMIES).build()
        );
        given(newsRepository.findTodayNewsByCategory(eq(NewsCategory.ECONOMIES), any())).willReturn(mockNews);
        given(newsMapper.toRecentNewsResponse(mockNews)).willReturn(expectedRecentResponse);

        // when
        RecentNewsResponse response = newsService.getRecentNews(category, testUser);

        // then
        assertThat(response).isEqualTo(expectedRecentResponse);
        verify(newsValidator).validateCategory(category);
        verify(newsRepository).findTodayNewsByCategory(eq(NewsCategory.ECONOMIES), any());
        verify(newsMapper).toRecentNewsResponse(mockNews);
    }

    @Test
    @DisplayName("카테고리_미지정시_모든_카테고리의_최근_뉴스를_조회한다")
    void 카테고리_미지정시_모든_카테고리의_최근_뉴스를_조회한다() {
        // given
        String category = null;
        List<News> securitiesNews = List.of(
                News.builder().title("Securities News 1").category(NewsCategory.SECURITIES).build(),
                News.builder().title("Securities News 2").category(NewsCategory.SECURITIES).build()
        );
        List<News> realEstatesNews = List.of(
                News.builder().title("Real Estates News 1").category(NewsCategory.REAL_ESTATES).build(),
                News.builder().title("Real Estates News 2").category(NewsCategory.REAL_ESTATES).build()
        );
        List<News> economiesNews = List.of(
                News.builder().title("Economies News 1").category(NewsCategory.ECONOMIES).build(),
                News.builder().title("Economies News 2").category(NewsCategory.ECONOMIES).build()
        );

        given(newsRepository.findTodayNewsByCategory(eq(NewsCategory.SECURITIES), any())).willReturn(securitiesNews);
        given(newsRepository.findTodayNewsByCategory(eq(NewsCategory.REAL_ESTATES), any())).willReturn(realEstatesNews);
        given(newsRepository.findTodayNewsByCategory(eq(NewsCategory.ECONOMIES), any())).willReturn(economiesNews);
        
        List<News> allNews = List.of(
                securitiesNews.get(0), securitiesNews.get(1),
                realEstatesNews.get(0), realEstatesNews.get(1),
                economiesNews.get(0), economiesNews.get(1)
        );
        given(newsMapper.toRecentNewsResponse(allNews)).willReturn(expectedRecentResponse);

        // when
        RecentNewsResponse response = newsService.getRecentNews(category, testUser);

        // then
        assertThat(response).isEqualTo(expectedRecentResponse);
        verify(newsValidator).validateCategory(category);
        verify(newsRepository).findTodayNewsByCategory(eq(NewsCategory.SECURITIES), any());
        verify(newsRepository).findTodayNewsByCategory(eq(NewsCategory.REAL_ESTATES), any());
        verify(newsRepository).findTodayNewsByCategory(eq(NewsCategory.ECONOMIES), any());
        verify(newsMapper).toRecentNewsResponse(allNews);
    }

    @Test
    @DisplayName("빈_문자열_카테고리로_최근_뉴스_조회시_모든_카테고리를_조회한다")
    void 빈_문자열_카테고리로_최근_뉴스_조회시_모든_카테고리를_조회한다() {
        // given
        String category = "";
        List<News> mockNews = List.of(testNews);
        given(newsRepository.findTodayNewsByCategory(any(), any())).willReturn(mockNews);
        given(newsMapper.toRecentNewsResponse(any())).willReturn(expectedRecentResponse);

        // when
        RecentNewsResponse response = newsService.getRecentNews(category, testUser);

        // then
        assertThat(response).isEqualTo(expectedRecentResponse);
        verify(newsValidator).validateCategory(category);
        // 모든 카테고리가 호출되는지 확인
        verify(newsRepository).findTodayNewsByCategory(eq(NewsCategory.SECURITIES), any());
        verify(newsRepository).findTodayNewsByCategory(eq(NewsCategory.REAL_ESTATES), any());
        verify(newsRepository).findTodayNewsByCategory(eq(NewsCategory.ECONOMIES), any());
    }

    @Test
    @DisplayName("최근_뉴스가_없을_때_BusinessException이_발생한다")
    void 최근_뉴스가_없을_때_BusinessException이_발생한다() {
        // given
        String category = "ECONOMIES";
        given(newsRepository.findTodayNewsByCategory(any(), any())).willReturn(Collections.emptyList());

        // when & then
        assertThatThrownBy(() -> newsService.getRecentNews(category, testUser))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.NEWS_NOT_FOUND);

        verify(newsValidator).validateCategory(category);
        verify(newsRepository).findTodayNewsByCategory(eq(NewsCategory.ECONOMIES), any());
    }

    @Test
    @DisplayName("모든_카테고리에서_뉴스가_없을_때_BusinessException이_발생한다")
    void 모든_카테고리에서_뉴스가_없을_때_BusinessException이_발생한다() {
        // given
        String category = null;
        given(newsRepository.findTodayNewsByCategory(any(), any())).willReturn(Collections.emptyList());

        // when & then
        assertThatThrownBy(() -> newsService.getRecentNews(category, testUser))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.NEWS_NOT_FOUND);

        verify(newsValidator).validateCategory(category);
        // 모든 카테고리가 호출되는지 확인
        verify(newsRepository).findTodayNewsByCategory(eq(NewsCategory.SECURITIES), any());
        verify(newsRepository).findTodayNewsByCategory(eq(NewsCategory.REAL_ESTATES), any());
        verify(newsRepository).findTodayNewsByCategory(eq(NewsCategory.ECONOMIES), any());
    }

    @ParameterizedTest
    @DisplayName("다양한_카테고리로_최근_뉴스_조회가_성공한다")
    @MethodSource("categoryArguments")
    void 다양한_카테고리로_최근_뉴스_조회가_성공한다(String category, NewsCategory expectedCategory) {
        // given
        List<News> mockNews = List.of(testNews);
        given(newsRepository.findTodayNewsByCategory(any(), any())).willReturn(mockNews);
        given(newsMapper.toRecentNewsResponse(any())).willReturn(expectedRecentResponse);

        // when
        RecentNewsResponse response = newsService.getRecentNews(category, testUser);

        // then
        assertThat(response).isEqualTo(expectedRecentResponse);
        verify(newsValidator).validateCategory(category);
        if (expectedCategory != null) {
            verify(newsRepository).findTodayNewsByCategory(eq(expectedCategory), any());
        }
    }

    static Stream<Arguments> categoryArguments() {
        return Stream.of(
                Arguments.of("SECURITIES", NewsCategory.SECURITIES),
                Arguments.of("REAL_ESTATES", NewsCategory.REAL_ESTATES),
                Arguments.of("ECONOMIES", NewsCategory.ECONOMIES)
        );
    }

    @Test
    @DisplayName("ID_목록과_함께_즐겨찾기_뉴스_조회에_성공한다")
    void ID_목록과_함께_즐겨찾기_뉴스_조회에_성공한다() {
        // given
        List<Integer> ids = List.of(1, 2, 3);
        List<News> mockNews = List.of(
                News.builder().title("Favorite News 1").build(),
                News.builder().title("Favorite News 2").build(),
                News.builder().title("Favorite News 3").build()
        );
        given(newsRepository.findByIdIn(ids)).willReturn(mockNews);
        given(newsMapper.toFavoritesNewsResponse(mockNews)).willReturn(expectedFavoritesResponse);

        // when
        FavoritesNewsResponse response = newsService.getFavoriteNews(ids, testUser);

        // then
        assertThat(response).isEqualTo(expectedFavoritesResponse);
        verify(newsRepository).findByIdIn(ids);
        verify(newsMapper).toFavoritesNewsResponse(mockNews);
    }

    @Test
    @DisplayName("ID_목록이_null일_때_빈_목록을_반환한다")
    void ID_목록이_null일_때_빈_목록을_반환한다() {
        // given
        List<Integer> ids = null;
        given(newsMapper.toFavoritesNewsResponse(Collections.emptyList())).willReturn(expectedFavoritesResponse);

        // when
        FavoritesNewsResponse response = newsService.getFavoriteNews(ids, testUser);

        // then
        assertThat(response).isEqualTo(expectedFavoritesResponse);
        verify(newsMapper).toFavoritesNewsResponse(Collections.emptyList());
        // Repository는 호출되지 않아야 함
        verify(newsRepository, never()).findByIdIn(any());
    }

    @Test
    @DisplayName("ID_목록이_비어있을_때_빈_목록을_반환한다")
    void ID_목록이_비어있을_때_빈_목록을_반환한다() {
        // given
        List<Integer> ids = Collections.emptyList();
        given(newsMapper.toFavoritesNewsResponse(Collections.emptyList())).willReturn(expectedFavoritesResponse);

        // when
        FavoritesNewsResponse response = newsService.getFavoriteNews(ids, testUser);

        // then
        assertThat(response).isEqualTo(expectedFavoritesResponse);
        verify(newsMapper).toFavoritesNewsResponse(Collections.emptyList());
        // Repository는 호출되지 않아야 함
        verify(newsRepository, never()).findByIdIn(any());
    }

    @Test
    @DisplayName("존재하지_않는_ID로_조회시_빈_결과를_반환한다")
    void 존재하지_않는_ID로_조회시_빈_결과를_반환한다() {
        // given
        List<Integer> ids = List.of(999, 1000);
        List<News> emptyNews = Collections.emptyList();
        given(newsRepository.findByIdIn(ids)).willReturn(emptyNews);
        given(newsMapper.toFavoritesNewsResponse(emptyNews)).willReturn(expectedFavoritesResponse);

        // when
        FavoritesNewsResponse response = newsService.getFavoriteNews(ids, testUser);

        // then
        assertThat(response).isEqualTo(expectedFavoritesResponse);
        verify(newsRepository).findByIdIn(ids);
        verify(newsMapper).toFavoritesNewsResponse(emptyNews);
    }

    @Test
    @DisplayName("단일_ID로_즐겨찾기_뉴스_조회에_성공한다")
    void 단일_ID로_즐겨찾기_뉴스_조회에_성공한다() {
        // given
        List<Integer> ids = List.of(5);
        List<News> mockNews = List.of(
                News.builder().title("Single Favorite News").build()
        );
        given(newsRepository.findByIdIn(ids)).willReturn(mockNews);
        given(newsMapper.toFavoritesNewsResponse(mockNews)).willReturn(expectedFavoritesResponse);

        // when
        FavoritesNewsResponse response = newsService.getFavoriteNews(ids, testUser);

        // then
        assertThat(response).isEqualTo(expectedFavoritesResponse);
        verify(newsRepository).findByIdIn(ids);
        verify(newsMapper).toFavoritesNewsResponse(mockNews);
    }

    @ParameterizedTest
    @DisplayName("다양한_ID_목록_크기로_즐겨찾기_뉴스_조회가_성공한다")
    @MethodSource("favoritesIdsArguments")
    void 다양한_ID_목록_크기로_즐겨찾기_뉴스_조회가_성공한다(List<Integer> ids, int expectedSize) {
        // given
        List<News> mockNews = ids.stream()
                .map(id -> News.builder().title("News " + id).build())
                .collect(Collectors.toList());
        given(newsRepository.findByIdIn(ids)).willReturn(mockNews);
        given(newsMapper.toFavoritesNewsResponse(mockNews)).willReturn(expectedFavoritesResponse);

        // when
        FavoritesNewsResponse response = newsService.getFavoriteNews(ids, testUser);

        // then
        assertThat(response).isEqualTo(expectedFavoritesResponse);
        verify(newsRepository).findByIdIn(ids);
        verify(newsMapper).toFavoritesNewsResponse(mockNews);
    }

    static Stream<Arguments> favoritesIdsArguments() {
        return Stream.of(
                Arguments.of(List.of(1), 1),
                Arguments.of(List.of(1, 2), 2),
                Arguments.of(List.of(1, 2, 3, 4, 5), 5),
                Arguments.of(List.of(10, 20, 30, 40, 50, 60, 70, 80, 90, 100), 10)
        );
    }
}
