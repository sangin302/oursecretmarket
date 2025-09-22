package com.a306.osm.domain.news.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import com.a306.osm.domain.news.dto.request.NewsListRequest;
import com.a306.osm.domain.news.dto.response.NewsListResponse;
import com.a306.osm.domain.news.entity.News;
import com.a306.osm.domain.news.entity.NewsCategory;
import com.a306.osm.domain.news.mapper.NewsMapper;
import com.a306.osm.domain.news.repository.NewsRepository;
import com.a306.osm.domain.news.validator.NewsValidator;
import com.a306.osm.domain.user.entity.User;
import java.util.Collections;
import java.util.List;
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

    @BeforeEach
    void setUp() {
        given(testUser.getId()).willReturn(1);
        testNews = News.builder().title("Test News").build();
        expectedResponse = new NewsListResponse(Collections.emptyList(), null, true, 1, 1, true, 10, 0, null, 0, true);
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
}
