package com.a306.osm.global.client.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;

/**
 * WebClient 설정을 위한 Configuration 클래스
 * FastAPI 서버와의 통신을 위한 WebClient Bean을 제공합니다.
 */
@Slf4j
@Configuration
public class WebClientConfig {

    private static final String LOG_PREFIX = "[WebClientConfig] ";

    @Value("${ai.fastapi.base-url:http://localhost:8080}")
    private String fastApiBaseUrl;

    @Value("${ai.fastapi.timeout:30000}")
    private int timeoutMillis;

    /**
     * FastAPI 서버와 통신하기 위한 WebClient Bean을 생성합니다.
     *
     * @return FastAPI 서버 통신용 WebClient
     */
    @Bean("fastApiWebClient")
    public WebClient fastApiWebClient() {
        HttpClient httpClient = HttpClient.create()
                .responseTimeout(Duration.ofMillis(timeoutMillis));

        return WebClient.builder()
                .baseUrl(fastApiBaseUrl)
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .filter(logRequest())
                .filter(logResponse())
                .build();
    }

    /**
     * 요청 로깅을 위한 필터
     */
    private ExchangeFilterFunction logRequest() {
        return ExchangeFilterFunction.ofRequestProcessor(clientRequest -> {
            log.info(LOG_PREFIX + "FastAPI 요청: {} {}", clientRequest.method(), clientRequest.url());
            return Mono.just(clientRequest);
        });
    }

    /**
     * 응답 로깅을 위한 필터
     */
    private ExchangeFilterFunction logResponse() {
        return ExchangeFilterFunction.ofResponseProcessor(clientResponse -> {
            log.info(LOG_PREFIX + "FastAPI 응답: {} {}", clientResponse.statusCode(), clientResponse.request().getURI());
            return Mono.just(clientResponse);
        });
    }
}