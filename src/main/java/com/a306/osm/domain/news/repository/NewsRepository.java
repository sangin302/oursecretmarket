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
            "AND FUNCTION('DATE', n.newsDate) >= :startDate " +
            "AND FUNCTION('DATE', n.newsDate) <= :endDate " +
            "ORDER BY n.newsDate DESC, n.id DESC")
    Page<News> findNewsByDateRange(@Param("category") NewsCategory category, 
                                   @Param("startDate") LocalDate startDate, 
                                   @Param("endDate") LocalDate endDate, 
                                   Pageable pageable);

    @Query("SELECT MAX(FUNCTION('DATE', n.newsDate)) FROM News n")
    LocalDate findLatestNewsDate();

    @Query("SELECT n FROM News n " +
            "WHERE FUNCTION('DATE', n.newsDate) = :latestDate " +
            "ORDER BY n.newsDate DESC, n.id DESC")
    List<News> findNewsByLatestDate(@Param("latestDate") LocalDate latestDate);

    List<News> findByIdIn(List<Integer> ids);
    
    @Query("SELECT n FROM News n WHERE n.id IN :ids ORDER BY n.newsDate DESC, n.id DESC")
    Page<News> findByIdInWithPaging(@Param("ids") List<Integer> ids, Pageable pageable);

}
