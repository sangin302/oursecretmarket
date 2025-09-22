package com.a306.osm.domain.news.service.impl;

import com.a306.osm.domain.news.dto.request.NewsListRequest;
import com.a306.osm.domain.news.dto.response.NewsListResponse;
import com.a306.osm.domain.news.entity.News;
import com.a306.osm.domain.news.entity.NewsCategory;
import com.a306.osm.domain.news.mapper.NewsMapper;
import com.a306.osm.domain.news.repository.NewsRepository;
import com.a306.osm.domain.news.service.NewsService;
import com.a306.osm.domain.news.validator.NewsValidator;
import com.a306.osm.domain.user.entity.User;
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
}
