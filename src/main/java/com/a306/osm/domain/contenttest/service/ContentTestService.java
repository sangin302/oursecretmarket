package com.a306.osm.domain.contenttest.service;

import com.a306.osm.domain.contenttest.dto.request.ContentTestRequest;
import com.a306.osm.domain.contenttest.dto.response.ContentTestResponse;
import reactor.core.publisher.Mono;

public interface ContentTestService {

    /**
     * FastAPI 서버를 통해 콘텐츠를 필터링
     *
     * @param request 필터링할 콘텐츠 정보
     * @return 필터링 결과
     */
    Mono<ContentTestResponse> filterContent(ContentTestRequest request);
}
