package com.a306.osm.domain.news.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 최근 뉴스 조회 응답 DTO
 * <p>
 * 오늘 날짜의 뉴스를 조회하여 반환하는 DTO
 * - 카테고리 미지정시: 각 카테고리별 최신 2개씩 총 6개
 * - 카테고리 지정시: 해당 카테고리 최신 6개
 */
public record RecentNewsResponse(

        @Schema(description = "최근 뉴스 목록")
        List<NewsItem> data

) {

    /**
     * 개별 뉴스 항목 정보
     * <p>
     * 중첩된 record 클래스: 응답 DTO 내부에서만 사용되는 데이터 구조
     */
    public record NewsItem(
            @Schema(description = "뉴스 ID", example = "105")
            Integer id,

            @Schema(description = "뉴스 제목", example = "디지털 화폐 도입 논의 본격화")
            String title,

            @Schema(description = "뉴스 요약", example = "정부가 중앙은행 디지털화폐(CBDC) 도입을 위한 본격적인 연구에 착수했습니다.")
            String summary,

            @Schema(description = "뉴스 카테고리", example = "SECURITIES")
            String category,

            @Schema(description = "뉴스 날짜", example = "2025-01-01")
            LocalDateTime newsDate,

            @Schema(description = "뉴스 원문 URL", example = "https://news.example.com/article/105")
            String newsUrl,

            @Schema(description = "뉴스 이미지 URL", example = "https://news.image.com/as12V5Fza")
            String imageUrl,

            @Schema(description = "생성 일시", example = "2025-01-01T11:00:00Z")
            LocalDateTime createdAt
    ) {
    }
}
