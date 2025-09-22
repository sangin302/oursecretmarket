package com.a306.osm.domain.news.repository;

import com.a306.osm.domain.news.entity.News;
import com.a306.osm.domain.news.entity.NewsCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NewsRepository extends JpaRepository<News, Integer> {

    // 기본 조회 메서드 (어제 이전 뉴스만)
    @Query("SELECT n FROM News n " +
            "WHERE DATE(n.newsDate) < CURRENT_DATE " +
            "ORDER BY n.id DESC")
    Page<News> findAllNewsOrderByIdDesc(Pageable pageable);

    // 카테고리별 조회 메서드 (어제 이전 뉴스만)
    @Query("SELECT n FROM News n " +
            "WHERE n.category = :category " +
            "AND DATE(n.newsDate) < CURRENT_DATE " +
            "ORDER BY n.id DESC")
    Page<News> findByCategoryOrderByIdDesc(@Param("category") NewsCategory category, Pageable pageable);

}
