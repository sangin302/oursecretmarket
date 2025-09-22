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
@Transactional(readOnly = true) // 읽기 전용 트랜젝션 -> DB 성능 최적화 및 데이터 변경 방지지
@Slf4j // 로깅 기능 자동 추가가
public class NewsServiceImpl implements NewsService {

    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_SIZE = 6;

    private final NewsRepository newsRepository;
    private final NewsValidator newsValidator;
    private final NewsMapper newsMapper;

    @Override
    public NewsListResponse getNewsList(final NewsListRequest request, final User user) {
        // AOP는 메서드 진입/종료만 로깅, 명시적으로 파라미터 로깅
        log.debug("뉴스 목록 조회 요청: category={}, page={}, size={}, userId={}", 
                request.category(), request.page(), request.size(), user.getId());

        newsValidator.validateNewsListRequest(request);

        // 기본값 적용 후 실제 사용값 로깅
        String category = request.category();
        int page = Optional.ofNullable(request.page()).orElse(DEFAULT_PAGE);
        int size = Optional.ofNullable(request.size()).orElse(DEFAULT_SIZE);
        
        log.debug("정규화된 파라미터: category={}, page={}, size={}", category, page, size);

        Pageable pageable = PageRequest.of(
            page - 1,
            size
        );

        Page<News> newsPage;
        
        if (StringUtils.hasText(category)) {
            NewsCategory newsCategory = NewsCategory.valueOf(category);
            log.debug("카테고리별 뉴스 조회: category={}", newsCategory);
            newsPage = newsRepository.findByCategoryOrderByIdDesc(newsCategory, pageable);
        } else {
            log.debug("전체 뉴스 조회 (어제 이전)");
            newsPage = newsRepository.findAllNewsOrderByIdDesc(pageable);
        }

        // 조회 결과 로깅
        log.debug("뉴스 조회 결과: totalElements={}, totalPages={}, currentPage={}, numberOfElements={}", 
                newsPage.getTotalElements(), newsPage.getTotalPages(), 
                newsPage.getNumber() + 1, newsPage.getNumberOfElements());

        NewsListResponse response = newsMapper.toNewsListResponse(newsPage);

        log.debug("뉴스 목록 조회 완료: 응답 데이터 크기={}", response.content().size());

        return response;
    }
}
