package com.a306.osm.domain.contenttest.service.impl;

import com.a306.osm.domain.contenttest.dto.request.ContentTestRequest;
import com.a306.osm.domain.contenttest.dto.response.ContentTestResponse;
import com.a306.osm.domain.contenttest.service.ContentTestService;
import com.a306.osm.global.client.dto.ContentFilterRequest;
import com.a306.osm.global.client.dto.ContentFilterResponse;
import com.a306.osm.global.client.service.FastApiClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class ContentTestServiceImpl implements ContentTestService {

    private static final String LOG_PREFIX = "[ContentTestService] ";

    private final FastApiClient fastApiClient;

    @Override
    public Mono<ContentTestResponse> filterContent(ContentTestRequest request) {
        log.info(LOG_PREFIX + "콘텐츠 필터링 요청 처리 시작: title={}", request.title());

        // Spring DTO를 FastAPI 요청 DTO로 변환
        // TODO: 별도 mapper 구현 예정
        ContentFilterRequest filterRequest = new ContentFilterRequest(
                request.title(),
                request.content()
        );

        return fastApiClient.filterContent(filterRequest)
                .map(this::mapToResponse)
                .doOnSuccess(response ->
                        log.info(LOG_PREFIX + "콘텐츠 필터링 완료: processedContent ={}", response.processedContent()))
                .doOnError(error ->
                        log.error(LOG_PREFIX + "콘텐츠 필터링 실패: {}", error.getMessage()));
    }

    // FastAPI 응답을 도메인 응답 DTO로 변환
    // TODO: 별도 mapper 구현 예정
    private ContentTestResponse mapToResponse(ContentFilterResponse filterResponse) {
        return new ContentTestResponse(
                filterResponse.content(),
                filterResponse.processedContent()
        );
    }
}
