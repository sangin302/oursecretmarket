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
import java.time.LocalDate;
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

    private final NewsRepository newsRepository;
    private final NewsValidator newsValidator;
    private final NewsMapper newsMapper;

    @Override
    public NewsListResponse getNewsList(final String category, final NewsListRequest request, final User user) {
        log.debug("{} 뉴스 목록 조회 요청: category={}, page={}, size={}, startDate={}, endDate={}, userId={}", 
                LOG_PREFIX, category, request.page(), request.size(), request.startDate(), request.endDate(), user.getId());

        newsValidator.validateNewsListRequest(request);
        newsValidator.validateCategory(category);

        int page = Optional.ofNullable(request.page()).orElse(DEFAULT_PAGE);
        int size = Optional.ofNullable(request.size()).orElse(DEFAULT_SIZE);
        Pageable pageable = PageRequest.of(page - 1, size);
        NewsCategory newsCategory = StringUtils.hasText(category)
                ? NewsCategory.valueOf(category)
                : null;

        Page<News> newsPage = newsRepository.findNewsByDateRange(
                newsCategory, request.startDate(), request.endDate(), pageable);

        log.debug("{} 조회 결과: totalElements={}, totalPages={}, currentPage={}, numberOfElements={}",
                LOG_PREFIX, newsPage.getTotalElements(), newsPage.getTotalPages(),
                newsPage.getNumber() + 1, newsPage.getNumberOfElements());

        return newsMapper.toNewsListResponse(newsPage);
    }

    @Override
    public RecentNewsResponse getRecentNews(final User user) {
        log.debug("{} 최근 뉴스 조회 요청: userId={}", LOG_PREFIX, user.getId());

        // DB에서 가장 최신 날짜 조회
        LocalDate latestDate = newsRepository.findLatestNewsDate();
        if (latestDate == null) {
            log.warn("{} DB에 뉴스가 존재하지 않음: userId={}", LOG_PREFIX, user.getId());
            throw new BusinessException(ErrorCode.NEWS_NOT_FOUND);
        }

        // 최신 날짜의 모든 뉴스 조회
        List<News> recentNewsList = newsRepository.findNewsByLatestDate(latestDate);

        // 뉴스가 하나도 없는 경우 예외 발생
        if (recentNewsList.isEmpty()) {
            log.warn("{} 조회 가능한 최근 뉴스가 없음: latestDate={}, userId={}", 
                    LOG_PREFIX, latestDate, user.getId());
            throw new BusinessException(ErrorCode.NEWS_NOT_FOUND);
        }

        log.debug("{} 최근 뉴스 조회 완료: latestDate={}, userId={}, newsCount={}",
                LOG_PREFIX, latestDate, user.getId(), recentNewsList.size());

        return newsMapper.toRecentNewsResponse(recentNewsList);
    }

    @Override
    public FavoritesNewsResponse getFavoriteNews(final List<Integer> ids, final int page, final int size, final User user) {
        log.debug("{} 즐겨찾기 뉴스 조회 요청: ids={}, page={}, size={}, userId={}", LOG_PREFIX, ids, page, size, user.getId());

        if (Objects.isNull(ids) || ids.isEmpty()) {
            log.debug("{} 즐겨찾기 뉴스 ID 목록이 비어있음: userId={}", LOG_PREFIX, user.getId());
            return newsMapper.toFavoritesNewsResponse(Page.empty());
        }

        Pageable pageable = PageRequest.of(page - 1, size); // page는 1부터 시작하므로 -1
        Page<News> favoriteNewsPage = newsRepository.findByIdInWithPaging(ids, pageable);

        log.debug("{} 즐겨찾기 뉴스 조회 완료: userId={}, newsCount={}, totalElements={}",
                LOG_PREFIX, user.getId(), favoriteNewsPage.getContent().size(), favoriteNewsPage.getTotalElements());

        return newsMapper.toFavoritesNewsResponse(favoriteNewsPage);
    }
}
