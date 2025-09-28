package com.a306.osm.domain.news.controller.impl;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.news.controller.NewsApi;
import com.a306.osm.domain.news.dto.request.NewsListRequest;
import com.a306.osm.domain.news.dto.response.FavoritesNewsResponse;
import com.a306.osm.domain.news.dto.response.NewsListResponse;
import com.a306.osm.domain.news.dto.response.RecentNewsResponse;
import com.a306.osm.domain.news.service.NewsService;
import com.a306.osm.global.constants.SuccessCode;
import com.a306.osm.global.dto.response.ApiResponseFactory;
import com.a306.osm.global.dto.response.BaseResponse;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController // REST API 컨트롤러 설정
@RequestMapping("/api/news") // 기본 경로 설정
@RequiredArgsConstructor // 생성자 주입을 위한 lombok 어노테이션
public class NewsController implements NewsApi {

    private final NewsService newsService;

    @Override
    @GetMapping
    public ResponseEntity<? extends BaseResponse> getAllNewsList(
            @AuthenticationPrincipal final CustomUserDetails userDetails,
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "6") Integer size,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        NewsListRequest request = new NewsListRequest(page, size, startDate, endDate);
        NewsListResponse response = newsService.getNewsList(null, request, userDetails.getUser());
        return ApiResponseFactory.success(SuccessCode.NEWS_SEARCH_SUCCESS, response);
    }

    @Override
    @GetMapping("/{category}")
    public ResponseEntity<? extends BaseResponse> getNewsListByCategory(
            @AuthenticationPrincipal final CustomUserDetails userDetails,
            @PathVariable final String category,
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "6") Integer size,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        NewsListRequest request = new NewsListRequest(page, size, startDate, endDate);
        NewsListResponse response = newsService.getNewsList(category, request, userDetails.getUser());
        return ApiResponseFactory.success(SuccessCode.NEWS_CATEGORY_SEARCH_SUCCESS, response);
    }

        @Override
        @GetMapping("/recent")
        public ResponseEntity<? extends BaseResponse> getRecentNews(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
            RecentNewsResponse response = newsService.getRecentNews(userDetails.getUser());
            return ApiResponseFactory.success(SuccessCode.RECENT_NEWS_SUCCESS, response);
        }
    @Override
    @GetMapping("/favorites")
    public ResponseEntity<? extends BaseResponse> getFavoriteNews(
            @AuthenticationPrincipal final CustomUserDetails userDetails,
            @RequestParam(required = false) final List<Integer> ids,
            @RequestParam(defaultValue = "1") final int page,
            @RequestParam(defaultValue = "4") final int size
    ) {
        FavoritesNewsResponse response = newsService.getFavoriteNews(ids, page, size, userDetails.getUser());
        return ApiResponseFactory.success(SuccessCode.FAVORITES_SEARCH_SUCCESS, response);
    }
}
