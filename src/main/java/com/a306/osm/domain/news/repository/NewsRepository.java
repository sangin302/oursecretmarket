package com.a306.osm.domain.news.repository;

import com.a306.osm.domain.news.entity.News;
import com.a306.osm.domain.news.entity.NewsCategory;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NewsRepository extends JpaRepository<News, Integer> {

    @Query("SELECT n FROM News n " +
            "WHERE (:category IS NULL OR n.category = :category) " +
            "AND n.newsDate < CURRENT_DATE " +
            "ORDER BY n.id DESC")
    Page<News> findNewsByCriteria(@Param("category") NewsCategory category, Pageable pageable);

    @Query("SELECT n FROM News n " +
            "WHERE (:category IS NULL OR n.category = :category) " +
            "AND FUNCTION('DATE', n.newsDate) >= :startDate " +
            "AND FUNCTION('DATE', n.newsDate) <= :endDate " +
            "ORDER BY n.newsDate DESC, n.id DESC")
    Page<News> findNewsByDateRange(@Param("category") NewsCategory category, 
                                   @Param("startDate") LocalDate startDate, 
                                   @Param("endDate") LocalDate endDate, 
                                   Pageable pageable);

    @Query("SELECT n FROM News n " +
            "WHERE n.category = :category " +
            "AND FUNCTION('DATE', n.newsDate) = CURRENT_DATE " +
            "ORDER BY n.newsDate DESC, n.id DESC")
    List<News> findAllTodayNewsByCategory(@Param("category") NewsCategory category);

    @Query("SELECT n FROM News n " +
            "WHERE FUNCTION('DATE', n.newsDate) = CURRENT_DATE " +
            "ORDER BY n.newsDate DESC, n.id DESC")
    List<News> findAllTodayNews();

    List<News> findByIdIn(List<Integer> ids);

}
