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
import java.time.LocalDate;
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
        expectedFavoritesResponse = new FavoritesNewsResponse(
                Collections.emptyList(), 
                new FavoritesNewsResponse.PageInfo(1, 4, 0, 0)
        );
    }

    @Test
    void 카테고리를_지정한_뉴스_목록_조회에_성공한다() {
        String category = "ECONOMIES";
        NewsListRequest request = new NewsListRequest(1, 6, LocalDate.of(2025, 9, 1), LocalDate.of(2025, 9, 3));
        Page<News> newsPage = new PageImpl<>(List.of(testNews));
        given(newsRepository.findNewsByDateRange(eq(NewsCategory.ECONOMIES), any(LocalDate.class), any(LocalDate.class), any(Pageable.class))).willReturn(newsPage);
        given(newsMapper.toNewsListResponse(newsPage)).willReturn(expectedResponse);

        NewsListResponse response = newsService.getNewsList(category, request, testUser);

        assertThat(response).isEqualTo(expectedResponse);
        verify(newsValidator).validateNewsListRequest(request);
        verify(newsValidator).validateCategory(category);
        verify(newsRepository).findNewsByDateRange(eq(NewsCategory.ECONOMIES), any(LocalDate.class), any(LocalDate.class), any(Pageable.class));
        verify(newsMapper).toNewsListResponse(newsPage);
    }

    @Test
    void 카테고리_미지정해도_뉴스_목록_조회에_성공한다() {
        String category = null;
        NewsListRequest request = new NewsListRequest(1, 6, LocalDate.of(2025, 9, 1), LocalDate.of(2025, 9, 3));
        Page<News> newsPage = new PageImpl<>(List.of(testNews));
        given(newsRepository.findNewsByDateRange(eq(null), any(LocalDate.class), any(LocalDate.class), any(Pageable.class))).willReturn(newsPage);
        given(newsMapper.toNewsListResponse(newsPage)).willReturn(expectedResponse);

        NewsListResponse response = newsService.getNewsList(category, request, testUser);

        assertThat(response).isEqualTo(expectedResponse);
        verify(newsValidator).validateNewsListRequest(request);
        verify(newsValidator).validateCategory(category);
        verify(newsRepository).findNewsByDateRange(eq(null), any(LocalDate.class), any(LocalDate.class), any(Pageable.class));
        verify(newsMapper).toNewsListResponse(newsPage);
    }

    @Test
    void 빈_문자열_카테고리로_조회하면_전체가_조회된다() {
        String category = "";
        NewsListRequest request = new NewsListRequest(1, 6, LocalDate.of(2025, 9, 1), LocalDate.of(2025, 9, 3));
        Page<News> newsPage = new PageImpl<>(List.of(testNews));
        given(newsRepository.findNewsByDateRange(eq(null), any(LocalDate.class), any(LocalDate.class), any(Pageable.class))).willReturn(newsPage);
        given(newsMapper.toNewsListResponse(newsPage)).willReturn(expectedResponse);

        NewsListResponse response = newsService.getNewsList(category, request, testUser);

        assertThat(response).isEqualTo(expectedResponse);
        verify(newsRepository).findNewsByDateRange(eq(null), any(LocalDate.class), any(LocalDate.class), any(Pageable.class));
    }

    @ParameterizedTest
    @MethodSource("defaultPaginationArguments")
    void 기본값_적용_뉴스_목록_조회를_성공합니다(Integer reqPage, Integer reqSize, int expectedPage, int expectedSize) {
        NewsListRequest request = new NewsListRequest(reqPage, reqSize, LocalDate.of(2025, 9, 1), LocalDate.of(2025, 9, 3));
        Page<News> newsPage = new PageImpl<>(Collections.emptyList());
        given(newsRepository.findNewsByDateRange(any(), any(LocalDate.class), any(LocalDate.class), any(Pageable.class))).willReturn(newsPage);
        given(newsMapper.toNewsListResponse(any())).willReturn(expectedResponse);

        newsService.getNewsList(null, request, testUser);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(newsRepository).findNewsByDateRange(any(), any(LocalDate.class), any(LocalDate.class), pageableCaptor.capture());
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
        NewsListRequest request = new NewsListRequest(1, 6, LocalDate.of(2025, 9, 1), LocalDate.of(2025, 9, 3));
        Page<News> emptyPage = Page.empty();
        given(newsRepository.findNewsByDateRange(any(), any(LocalDate.class), any(LocalDate.class), any())).willReturn(emptyPage);
        given(newsMapper.toNewsListResponse(emptyPage)).willReturn(expectedResponse);

        NewsListResponse response = newsService.getNewsList(category, request, testUser);

        assertThat(response).isEqualTo(expectedResponse);
    }

    @Test
    void 가장_최신_날짜의_모든_뉴스_조회에_성공한다() {
        // given
        LocalDate latestDate = LocalDate.of(2025, 1, 15);
        List<News> mockNews = List.of(
                News.builder().title("Test News 1").category(NewsCategory.ECONOMIES).build(),
                News.builder().title("Test News 2").category(NewsCategory.SECURITIES).build(),
                News.builder().title("Test News 3").category(NewsCategory.REAL_ESTATES).build()
        );
        given(newsRepository.findLatestNewsDate()).willReturn(latestDate);
        given(newsRepository.findNewsByLatestDate(eq(latestDate))).willReturn(mockNews);
        given(newsMapper.toRecentNewsResponse(mockNews)).willReturn(expectedRecentResponse);

        // when
        RecentNewsResponse response = newsService.getRecentNews(testUser);

        // then
        assertThat(response).isEqualTo(expectedRecentResponse);
        verify(newsRepository).findLatestNewsDate();
        verify(newsRepository).findNewsByLatestDate(eq(latestDate));
        verify(newsMapper).toRecentNewsResponse(mockNews);
    }




    @Test
    void 뉴스가_없을_때_BusinessException이_발행한다() {
        LocalDate latestDate = LocalDate.of(2025, 1, 15);
        given(newsRepository.findLatestNewsDate()).willReturn(latestDate);
        given(newsRepository.findNewsByLatestDate(eq(latestDate))).willReturn(Collections.emptyList());

        assertThatThrownBy(() -> newsService.getRecentNews(testUser))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.NEWS_NOT_FOUND);

        verify(newsRepository).findLatestNewsDate();
        verify(newsRepository).findNewsByLatestDate(eq(latestDate));
    }


    @Test
    void ID_목록과_함께_즐겨찾기_뉴스_조회에_성공한다() {
        // given
        List<Integer> ids = List.of(1, 2, 3);
        List<News> mockNews = List.of(
                News.builder().title("Favorite News 1").build(),
                News.builder().title("Favorite News 2").build(),
                News.builder().title("Favorite News 3").build()
        );
        Page<News> mockPage = new PageImpl<>(mockNews);
        given(newsRepository.findByIdInWithPaging(eq(ids), any(Pageable.class))).willReturn(mockPage);
        given(newsMapper.toFavoritesNewsResponse(mockPage)).willReturn(expectedFavoritesResponse);

        // when
        FavoritesNewsResponse response = newsService.getFavoriteNews(ids, 1, 4, testUser);

        // then
        assertThat(response).isEqualTo(expectedFavoritesResponse);
        verify(newsRepository).findByIdInWithPaging(eq(ids), any(Pageable.class));
        verify(newsMapper).toFavoritesNewsResponse(mockPage);
    }

    @Test
    void ID_목록이_null일_때_빈_목록을_반환한다() {
        // given
        List<Integer> ids = null;
        Page<News> emptyPage = Page.empty();
        given(newsMapper.toFavoritesNewsResponse(emptyPage)).willReturn(expectedFavoritesResponse);

        // when
        FavoritesNewsResponse response = newsService.getFavoriteNews(ids, 1, 4, testUser);

        // then
        assertThat(response).isEqualTo(expectedFavoritesResponse);
        verify(newsMapper).toFavoritesNewsResponse(emptyPage);
        // Repository는 호출되지 않아야 함
        verify(newsRepository, never()).findByIdInWithPaging(any(), any());
    }

    @Test
    void ID_목록이_비어있을_때_빈_목록을_반환한다() {
        // given
        List<Integer> ids = Collections.emptyList();
        Page<News> emptyPage = Page.empty();
        given(newsMapper.toFavoritesNewsResponse(emptyPage)).willReturn(expectedFavoritesResponse);

        // when
        FavoritesNewsResponse response = newsService.getFavoriteNews(ids, 1, 4, testUser);

        // then
        assertThat(response).isEqualTo(expectedFavoritesResponse);
        verify(newsMapper).toFavoritesNewsResponse(emptyPage);
        // Repository는 호출되지 않아야 함
        verify(newsRepository, never()).findByIdInWithPaging(any(), any());
    }

    @Test
    void 존재하지_않는_ID로_조회시_빈_결과를_반환한다() {
        // given
        List<Integer> ids = List.of(999, 1000);
        Page<News> emptyPage = new PageImpl<>(Collections.emptyList());
        given(newsRepository.findByIdInWithPaging(eq(ids), any(Pageable.class))).willReturn(emptyPage);
        given(newsMapper.toFavoritesNewsResponse(emptyPage)).willReturn(expectedFavoritesResponse);

        // when
        FavoritesNewsResponse response = newsService.getFavoriteNews(ids, 1, 4, testUser);

        // then
        assertThat(response).isEqualTo(expectedFavoritesResponse);
        verify(newsRepository).findByIdInWithPaging(eq(ids), any(Pageable.class));
        verify(newsMapper).toFavoritesNewsResponse(emptyPage);
    }

    @Test
    void 단일_ID로_즐겨찾기_뉴스_조회에_성공한다() {
        // given
        List<Integer> ids = List.of(5);
        List<News> mockNews = List.of(
                News.builder().title("Single Favorite News").build()
        );
        Page<News> mockPage = new PageImpl<>(mockNews);
        given(newsRepository.findByIdInWithPaging(eq(ids), any(Pageable.class))).willReturn(mockPage);
        given(newsMapper.toFavoritesNewsResponse(mockPage)).willReturn(expectedFavoritesResponse);

        // when
        FavoritesNewsResponse response = newsService.getFavoriteNews(ids, 1, 4, testUser);

        // then
        assertThat(response).isEqualTo(expectedFavoritesResponse);
        verify(newsRepository).findByIdInWithPaging(eq(ids), any(Pageable.class));
        verify(newsMapper).toFavoritesNewsResponse(mockPage);
    }

    @ParameterizedTest
    @MethodSource("favoritesIdsArguments")
    void 다양한_ID_목록_크기로_즐겨찾기_뉴스_조회가_성공한다(List<Integer> ids, int expectedSize) {
        // given
        List<News> mockNews = ids.stream()
                .map(id -> News.builder().title("News " + id).build())
                .collect(Collectors.toList());
        Page<News> mockPage = new PageImpl<>(mockNews);
        given(newsRepository.findByIdInWithPaging(eq(ids), any(Pageable.class))).willReturn(mockPage);
        given(newsMapper.toFavoritesNewsResponse(mockPage)).willReturn(expectedFavoritesResponse);

        // when
        FavoritesNewsResponse response = newsService.getFavoriteNews(ids, 1, 4, testUser);

        // then
        assertThat(response).isEqualTo(expectedFavoritesResponse);
        verify(newsRepository).findByIdInWithPaging(eq(ids), any(Pageable.class));
        verify(newsMapper).toFavoritesNewsResponse(mockPage);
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
