package com.a306.osm.domain.news.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 뉴스 목록 조회 응답 DTO
 * <p>
 * Spring Data JPA의 Page 객체를 그대로 반환하지 않고 필요한 정보만 선별해서 클라이언트에게 전달하는 DTO
 */
public record NewsListResponse(

        // 뉴스 목록 데이터
        @Schema(description = "뉴스 목록")
        List<NewsItem> content,

        // 페이지네이션 정보들
        @Schema(description = "페이지네이션 정보")
        PageInfo pageable,

        @Schema(description = "마지막 페이지 여부", example = "false")
        boolean last,

        @Schema(description = "전체 페이지 수", example = "20")
        int totalPages,

        @Schema(description = "전체 요소 수", example = "58")
        long totalElements,

        @Schema(description = "첫 페이지 여부", example = "false") // [처음] [이전] [1] [2] [3] -> 페이지네이션 UI 논의 필요
        boolean first,

        @Schema(description = "현재 페이지 크기", example = "6") // 요청한 기본값 크기
        int size,

        @Schema(description = "현재 페이지 번호", example = "5")
        int number,

        @Schema(description = "정렬 정보")
        SortInfo sort,

        @Schema(description = "현재 페이지의 요소 수", example = "3") // 실제 반환된 갯수
        int numberOfElements,

        @Schema(description = "빈 페이지 여부", example = "false")
        boolean empty
) {

    /**
     * 개별 뉴스 항목 정보
     * <p>
     * 중첩된 record 클래스: 응답 DTO 내부에서만 사용되는 데이터 구조
     */
    public record NewsItem(
            @Schema(description = "뉴스 ID", example = "101")
            Integer id,

            @Schema(description = "뉴스 제목", example = "2025년 경제 성장률 전망 발표")
            String title,

            @Schema(description = "뉴스 요약", example = "올해 경제 성장률이 3.2%로 예상된다고 정부가 발표했습니다.")
            String summary,

            @Schema(description = "뉴스 카테고리", example = "ECONOMIES")
            String category,

            @Schema(description = "뉴스 날짜", example = "2025-01-01")
            LocalDateTime newsDate,

            @Schema(description = "뉴스 원문 URL", example = "https://news.example.com/article/101")
            String newsUrl,

            @Schema(description = "뉴스 이미지 URL", example = "https://news.image.com/as12V5Fza")
            String imageUrl,

            @Schema(description = "생성 일시", example = "2025-01-01T09:00:00Z")
            LocalDateTime createdAt
    ) {
    }

    /**
     * 페이지네이션 정보
     * <p>
     * Spring Data JPA의 Pageable 객체에서 필요한 정보만 추출
     */
    public record PageInfo(
            @Schema(description = "페이지 번호", example = "3")
            int pageNumber,

            @Schema(description = "페이지 크기", example = "6")
            int pageSize,

            @Schema(description = "정렬 정보")
            SortInfo sort,

            @Schema(description = "오프셋", example = "12") // 몇 번째부터 가져올지를 정함함
            long offset,

            @Schema(description = "페이지 여부", example = "true")
            boolean paged,

            @Schema(description = "비페이지 여부", example = "false")
            boolean unpaged
    ) {
    }

    /**
     * 정렬 정보
     * <p>
     * Spring Data의 Sort 객체에서 필요한 정보만 추출
     */
    public record SortInfo(
            @Schema(description = "정렬 조건 없음", example = "true")
            boolean empty,

            @Schema(description = "정렬됨 여부", example = "false")
            boolean sorted,

            @Schema(description = "정렬 안됨 여부", example = "true") // Spring 완전성 추구로 인한 sorted/unsorted 둘 다 존재
            boolean unsorted
    ) {
    }
}
