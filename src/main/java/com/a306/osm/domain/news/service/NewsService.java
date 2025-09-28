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
     * 가장 최신 날짜의 모든 뉴스를 조회합니다.
     *
     * @param user 현재 로그인한 사용자 정보
     * @return 최근 뉴스 응답 DTO
     */
    RecentNewsResponse getRecentNews(User user);

    /**
     * 즐겨찾기 뉴스 목록을 조회합니다.
     *
     * @param ids  조회할 뉴스 ID 목록 (optional)
     * @param page 페이지 번호 (1부터 시작)
     * @param size 페이지 크기
     * @param user 현재 로그인한 사용자 정보
     * @return 즐겨찾기 뉴스 응답 DTO
     */
    FavoritesNewsResponse getFavoriteNews(List<Integer> ids, int page, int size, User user);
}
