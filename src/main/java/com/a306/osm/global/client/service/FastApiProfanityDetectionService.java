package com.a306.osm.global.client.service;

import com.a306.osm.global.client.dto.ContentFilterRequest;
import com.a306.osm.global.client.dto.ContentFilterResponse;
import com.a306.osm.global.client.dto.ProfanityDetectionResult;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class FastApiProfanityDetectionService implements ProfanityDetectionService {

    private static final String LOG_PREFIX = "[FastApiProfanityDetectionService] ";

    private final FastApiClient fastApiClient;

    @Override
    public ProfanityDetectionResult detectProfanity(final String title, final String content) {
        log.debug("{} FastAPI 욕설/비속어 감지 요청 시작: title='{}'", LOG_PREFIX, title);

        try {
            ContentFilterRequest request = new ContentFilterRequest(title, content);
            ContentFilterResponse response = fastApiClient.filterContent(request).block();

            if (Objects.isNull(response)) {
                log.warn("{} FastAPI 응답이 null입니다. 외부 서비스 오류로 간주합니다.", LOG_PREFIX);
                throw new BusinessException(ErrorCode.EXTERNAL_SERVICE_ERROR, "FastAPI profanity filter returned null response");
            }

            log.debug("{} FastAPI 욕설/비속어 감지 결과: isProfane={}, profaneReason={}, profaneCategory={}", LOG_PREFIX,
                    response.isProfane(), response.profaneReason(), response.profaneCategory());

            return new ProfanityDetectionResult(response.isProfane(), response.profaneReason(), response.profaneCategory());
        } catch (Exception e) {

            log.error("{} FastAPI 콘텐츠 필터링 API 호출 실패: {}", LOG_PREFIX, e.getMessage());
            throw new BusinessException(ErrorCode.EXTERNAL_SERVICE_ERROR, e.getMessage());
        }
    }
}
