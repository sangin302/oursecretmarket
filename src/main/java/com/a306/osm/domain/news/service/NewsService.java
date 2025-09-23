package com.a306.osm.domain.news.service;

import com.a306.osm.domain.news.dto.request.NewsListRequest;
import com.a306.osm.domain.news.dto.response.FavoritesNewsResponse;
import com.a306.osm.domain.news.dto.response.NewsListResponse;
import com.a306.osm.domain.news.dto.response.RecentNewsResponse;
import com.a306.osm.domain.user.entity.User;
import java.util.List;

public interface NewsService {

    /**
     * 뉴스 목록을 조회합니다.
     *
     * @param request 뉴스 목록 조회 요청 정보
     * @param user    현재 로그인한 사용자 정보
     * @return 뉴스 목록 응답 DTO
     */
    NewsListResponse getNewsList(String category, NewsListRequest request, User user);

    /**
     * 오늘 날짜의 최근 뉴스를 조회합니다. - 카테고리 미지정시: 각 카테고리별 최신 2개씩 총 6개 - 카테고리 지정시: 해당 카테고리 최신 6개
     *
     * @param category 뉴스 카테고리 (optional)
     * @param user     현재 로그인한 사용자 정보
     * @return 최근 뉴스 응답 DTO
     */
    RecentNewsResponse getRecentNews(String category, Integer size, User user);

    /**
     * 즐겨찾기 뉴스 목록을 조회합니다.
     *
     * @param ids  조회할 뉴스 ID 목록 (optional)
     * @param user 현재 로그인한 사용자 정보
     * @return 즐겨찾기 뉴스 응답 DTO
     */
    FavoritesNewsResponse getFavoriteNews(List<Integer> ids, User user);
}
