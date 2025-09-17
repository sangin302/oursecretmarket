package com.a306.osm.global.client.dto;

/**
 * FastAPI 콘텐츠 필터링 응답 Record
 *
 * @param content           원본 콘텐츠
 * @param processedContent  전처리된 콘텐츠 (공백 제거)
 */
public record ContentFilterResponse(
        String content,
        String processedContent
) {
}