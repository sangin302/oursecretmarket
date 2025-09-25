package com.a306.osm.global.client.profanity.client;

import com.a306.osm.global.client.profanity.dto.ContentFilterRequest;
import com.a306.osm.global.client.profanity.dto.ContentFilterResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * FastAPI 서버와의 통신을 담당하는 클라이언트 서비스
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FastApiClient {

    private static final String LOG_PREFIX = "[FastApiClient] ";

    @Qualifier("fastApiWebClient")
    private final WebClient webClient;

    // 콘텐츠 필터링 요청을 FastAPI 서버로 전송
    public Mono<ContentFilterResponse> filterContent(ContentFilterRequest request) {
        log.info(LOG_PREFIX + "콘텐츠 필터링 요청 시작: title={}", request.title());

        return webClient
                .post()
                .uri("/api/v1/filter/profanity")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(ContentFilterResponse.class)
                .doOnSuccess(response ->
                    log.info(LOG_PREFIX + "콘텐츠 필터링 응답 수신 완료"))
                .doOnError(error ->
                    log.error(LOG_PREFIX + "콘텐츠 필터링 요청 실패: {}", error.getMessage()));
    }
}