package com.a306.osm.domain.contenttest.dto.response;

/**
 * 콘텐츠 필터링 테스트 응답 Record
 *
 * @param content           원본 콘텐츠
 * @param processedContent  전처리된 콘텐츠
 */
public record ContentTestResponse(
        String content,
        String processedContent
) {
}