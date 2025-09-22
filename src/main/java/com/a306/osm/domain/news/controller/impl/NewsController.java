package com.a306.osm.domain.news.controller.impl;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.news.controller.NewsApi;
import com.a306.osm.domain.news.dto.request.NewsListRequest;
import com.a306.osm.domain.news.dto.response.NewsListResponse;
import com.a306.osm.domain.news.service.NewsService;
import com.a306.osm.global.constants.SuccessCode;
import com.a306.osm.global.dto.response.ApiResponseFactory;
import com.a306.osm.global.dto.response.BaseResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/news")
@RequiredArgsConstructor
public class NewsController implements NewsApi {

    private final NewsService newsService;

    @Override
    @GetMapping
    public ResponseEntity<? extends BaseResponse> getNewsList(
            @Valid final NewsListRequest request,
            @AuthenticationPrincipal final CustomUserDetails userDetails
    ) {
        NewsListResponse response = newsService.getNewsList(request, userDetails.getUser());
        return ApiResponseFactory.success(SuccessCode.NEWS_SEARCH_SUCCESS, response);
    }
}
