package com.a306.osm.domain.news.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 즐겨찾기 뉴스 목록 조회 응답 DTO
 */
@Schema(description = "즐겨찾기 뉴스 목록 응답")
public record FavoritesNewsResponse(
        @Schema(description = "즐겨찾기 뉴스 목록", example = "[]")
        List<FavoritesNewsItem> data
) {

    @Schema(description = "즐겨찾기 뉴스 항목")
    public record FavoritesNewsItem(
            @Schema(description = "뉴스 ID", example = "105")
            Integer id,

            @Schema(description = "뉴스 제목", example = "디지털 화폐 도입 논의 본격화")
            String title,

            @Schema(description = "뉴스 날짜", example = "2025-01-01T00:00:00")
            LocalDateTime newsDate,

            @Schema(description = "뉴스 URL", example = "https://news.example.com/article/105")
            String newsUrl,

            @Schema(description = "이미지 URL", example = "https://news.image.com/as12V5Fza")
            String imageUrl
    ) {
    }
}
