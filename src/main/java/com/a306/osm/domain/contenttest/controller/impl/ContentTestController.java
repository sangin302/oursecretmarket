package com.a306.osm.domain.contenttest.controller.impl;

import com.a306.osm.domain.contenttest.controller.ContentTestApi;
import com.a306.osm.domain.contenttest.dto.request.ContentTestRequest;
import com.a306.osm.domain.contenttest.dto.response.ContentTestResponse;
import com.a306.osm.domain.contenttest.service.ContentTestService;
import com.a306.osm.global.constants.SuccessCode;
import com.a306.osm.global.dto.response.ApiResponseFactory;
import com.a306.osm.global.dto.response.BaseResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/contenttest")
@RequiredArgsConstructor
public class ContentTestController implements ContentTestApi {

    private static final String LOG_PREFIX = "[ContentTestController] ";

    private final ContentTestService contentTestService;

    // 콘텐츠 필터링 테스트용
    @PostMapping("/filter")
    public ResponseEntity<? extends BaseResponse> filterContent(@Valid @RequestBody ContentTestRequest request) {
        log.info(LOG_PREFIX + "콘텐츠 필터링 요청 수신: title={}", request.title());

        return contentTestService.filterContent(request)
                .map(response -> ApiResponseFactory.success(SuccessCode.REQUEST_SUCCESS, response))
                .block(); // 동기 처리를 위해 block() 사용 (테스트 목적)
    }
}
