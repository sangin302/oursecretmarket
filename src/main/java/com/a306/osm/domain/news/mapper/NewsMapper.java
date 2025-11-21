package com.a306.osm.domain.news.mapper;

import com.a306.osm.domain.news.dto.response.FavoritesNewsResponse;
import com.a306.osm.domain.news.dto.response.NewsListResponse;
import com.a306.osm.domain.news.dto.response.RecentNewsResponse;
import com.a306.osm.domain.news.entity.News;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.springframework.data.domain.Page;

//@formatter:off
/**
 * News 도메인의 Entity와 DTO 간 변환을 담당하는 MapStruct 매퍼
 * <p>
 * MapStruct란?
 * - 컴파일 시점에 매핑 코드를 자동 생성하는 라이브러리
 * - 리플렉션을 사용하지 않아 성능이 좋음
 * - 타입 안정성 보장 (컴파일 시점에 오류 발견)
 *
 * @Mapper 어노테이션 옵션 설명:
 * - componentModel = "spring": Spring Bean으로 등록
 * - unmappedTargetPolicy = IGNORE: 매핑되지 않은 필드 무시 (경고 없음)
 */
//@formatter:on
@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface NewsMapper {

    NewsListResponse.NewsItem toNewsItem(News news);

    @Mapping(target = "content", expression = "java(mapNewsItems(newsPage.getContent()))")
    @Mapping(target = "pageable", expression = "java(mapPageInfo(newsPage))")
    @Mapping(target = "sort", expression = "java(mapSortInfo(newsPage))")
    NewsListResponse toNewsListResponse(Page<News> newsPage);

    RecentNewsResponse.NewsItem toRecentNewsItem(News news);
    default RecentNewsResponse toRecentNewsResponse(List<News> newsList) {
        return new RecentNewsResponse(mapRecentNewsItems(newsList));
    }

    // 뉴스 아이템 리스트 변환 헬퍼
    default List<NewsListResponse.NewsItem> mapNewsItems(List<News> newsList) {
        return newsList.stream()
                .map(this::toNewsItem)
                .toList();
    }

    // 페이지 정보 변환 헬퍼
    default NewsListResponse.PageInfo mapPageInfo(Page<News> newsPage) {
        return new NewsListResponse.PageInfo(
                newsPage.getNumber(),
                newsPage.getSize(),
                mapSortInfo(newsPage),
                newsPage.getPageable().getOffset(),
                newsPage.getPageable().isPaged(),
                newsPage.getPageable().isUnpaged()
        );
    }

    // 정렬 정보 변환 헬퍼
    default NewsListResponse.SortInfo mapSortInfo(Page<News> newsPage) {
        return new NewsListResponse.SortInfo(
                newsPage.getSort().isEmpty(),
                newsPage.getSort().isSorted(),
                newsPage.getSort().isUnsorted()
        );
    }

    // 최근 뉴스 아이템 리스트 변환 헬퍼
    default List<RecentNewsResponse.NewsItem> mapRecentNewsItems(List<News> newsList) {
        return newsList.stream()
                .map(this::toRecentNewsItem)
                .toList();
    }

    /**
     * News 엔티티를 FavoritesNewsItem으로 변환합니다.
     *
     * @param news 뉴스 엔티티
     * @return FavoritesNewsItem
     */
    @Mapping(target = "newsDate", expression = "java(formatNewsDate(news.getNewsDate()))")
    FavoritesNewsResponse.FavoritesNewsItem toFavoritesNewsItem(News news);

    /**
     * News 엔티티 페이지를 FavoritesNewsResponse로 변환합니다.
     *
     * @param newsPage 뉴스 엔티티 페이지
     * @return FavoritesNewsResponse
     */
    default FavoritesNewsResponse toFavoritesNewsResponse(Page<News> newsPage) {
        List<FavoritesNewsResponse.FavoritesNewsItem> items = newsPage.getContent().stream()
                .map(this::toFavoritesNewsItem)
                .toList();
        
        FavoritesNewsResponse.PageInfo pageInfo = new FavoritesNewsResponse.PageInfo(
                newsPage.getNumber() + 1, // 0-based를 1-based로 변환
                newsPage.getSize(),
                newsPage.getTotalElements(),
                newsPage.getTotalPages()
        );
        
        return new FavoritesNewsResponse(items, pageInfo);
    }
    
    /**
     * LocalDateTime을 String 형식으로 변환합니다.
     *
     * @param newsDate 뉴스 날짜
     * @return 포맷된 날짜 문자열 (yyyy-MM-dd)
     */
    default String formatNewsDate(java.time.LocalDateTime newsDate) {
        if (newsDate == null) {
            return null;
        }
        return newsDate.toLocalDate().toString();
    }
}
