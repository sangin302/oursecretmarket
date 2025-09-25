package com.a306.osm.global.client.profanity.dto;

/**
 * FastAPI 콘텐츠 필터링 응답 Record
 *
 * @param isProfane       욕설/비속어 포함 여부
 * @param profaneReason   욕설/비속어 이유 (nullable)
 * @param profaneCategory 욕설/비속어 카테고리 (nullable)
 */
public record ContentFilterResponse(
        boolean isProfane,
        String profaneReason,
        String profaneCategory
) {
}