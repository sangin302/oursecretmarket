package com.a306.osm.domain.news.service.impl;

import com.a306.osm.domain.news.dto.request.NewsListRequest;
import com.a306.osm.domain.news.dto.response.FavoritesNewsResponse;
import com.a306.osm.domain.news.dto.response.NewsListResponse;
import com.a306.osm.domain.news.dto.response.RecentNewsResponse;
import com.a306.osm.domain.news.entity.News;
import com.a306.osm.domain.news.entity.NewsCategory;
import com.a306.osm.domain.news.mapper.NewsMapper;
import com.a306.osm.domain.news.repository.NewsRepository;
import com.a306.osm.domain.news.service.NewsService;
import com.a306.osm.domain.news.validator.NewsValidator;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class NewsServiceImpl implements NewsService {

    private static final String LOG_PREFIX = "[NewsService]";
    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_SIZE = 6;
    private static final int DEFAULT_CATEGORY_SIZE = 2;

    private final NewsRepository newsRepository;
    private final NewsValidator newsValidator;
    private final NewsMapper newsMapper;

    @Override
    public NewsListResponse getNewsList(final String category, final NewsListRequest request, final User user) {
        log.debug("{} 뉴스 목록 조회 요청: category={}, page={}, size={}, userId={}", LOG_PREFIX,
                category, request.page(), request.size(), user.getId());

        newsValidator.validateNewsListRequest(request);
        newsValidator.validateCategory(category);

        int page = Optional.ofNullable(request.page()).orElse(DEFAULT_PAGE);
        int size = Optional.ofNullable(request.size()).orElse(DEFAULT_SIZE);
        Pageable pageable = PageRequest.of(page - 1, size);
        NewsCategory newsCategory = StringUtils.hasText(category)
                ? NewsCategory.valueOf(category)
                : null;

        Page<News> newsPage = newsRepository.findNewsByCriteria(newsCategory, pageable);

        log.debug("{} 조회 결과: totalElements={}, totalPages={}, currentPage={}, numberOfElements={}",
                LOG_PREFIX, newsPage.getTotalElements(), newsPage.getTotalPages(),
                newsPage.getNumber() + 1, newsPage.getNumberOfElements());

        return newsMapper.toNewsListResponse(newsPage);
    }

    @Override
    public RecentNewsResponse getRecentNews(final String category, final Integer size, final User user) {
        log.debug("{} 최근 뉴스 조회 요청: category={}, size={}, userId={}", LOG_PREFIX, category, size, user.getId());

        newsValidator.validateCategory(category);

        List<News> recentNewsList = StringUtils.hasText(category)
                ? getSpecificCategoryNews(category, size)
                : getAllCategoriesNews();

        // 뉴스가 하나도 없는 경우 예외 발생
        if (recentNewsList.isEmpty()) {
            log.warn("{} 조회 가능한 최근 뉴스가 없음: userId={}", LOG_PREFIX, user.getId());
            throw new BusinessException(ErrorCode.NEWS_NOT_FOUND);
        }

        log.debug("{} 최근 뉴스 조회 완료: category={}, userId={}, newsCount={}",
                LOG_PREFIX, category, user.getId(), recentNewsList.size());

        return newsMapper.toRecentNewsResponse(recentNewsList);
    }

    private List<News> getSpecificCategoryNews(final String category, final Integer size) {
        NewsCategory newsCategory = NewsCategory.valueOf(category);
        int requestSize = Optional.ofNullable(size).orElse(DEFAULT_SIZE);
        Pageable pageable = PageRequest.of(DEFAULT_PAGE - 1, requestSize);

        return newsRepository.findTodayNewsByCategory(newsCategory, pageable).getContent();
    }

    private List<News> getAllCategoriesNews() {
        List<News> recentNewsList = new ArrayList<>();
        for (NewsCategory newsCategory : NewsCategory.values()) {
            Pageable pageable = PageRequest.of(DEFAULT_PAGE - 1, DEFAULT_CATEGORY_SIZE);
            List<News> categoryNews = newsRepository.findTodayNewsByCategory(newsCategory, pageable).getContent();
            recentNewsList.addAll(categoryNews);
        }

        log.debug("{} 전체 카테고리 최근 뉴스 조회 완료: newsCount={}", LOG_PREFIX, recentNewsList.size());
        return recentNewsList;
    }

    @Override
    public FavoritesNewsResponse getFavoriteNews(final List<Integer> ids, final User user) {
        log.debug("{} 즐겨찾기 뉴스 조회 요청: ids={}, userId={}", LOG_PREFIX, ids, user.getId());

        List<News> favoriteNewsList = (Objects.isNull(ids) || ids.isEmpty())
                ? Collections.emptyList()
                : newsRepository.findByIdIn(ids);

        log.debug("{} 즐겨찾기 뉴스 조회 완료: userId={}, newsCount={}",
                LOG_PREFIX, user.getId(), favoriteNewsList.size());

        return newsMapper.toFavoritesNewsResponse(favoriteNewsList);
    }
}
