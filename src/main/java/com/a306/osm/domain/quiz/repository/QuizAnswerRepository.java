package com.a306.osm.domain.quiz.repository;

import com.a306.osm.domain.quiz.dto.query.DailyQuizStat;
import com.a306.osm.domain.quiz.entity.QuizAnswer;
import com.a306.osm.domain.user.entity.User;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface QuizAnswerRepository extends JpaRepository<QuizAnswer, Integer> {

    boolean existsByUserAndSolvedAt(User user, LocalDate solvedAt);

    @Query(value =
            "SELECT new com.a306.osm.domain.quiz.dto.query.DailyQuizStat(qa.solvedAt, SUM(CASE WHEN qa.boolCorrect = true THEN 1 ELSE 0 END)) "
                    +
                    "FROM QuizAnswer qa " +
                    "WHERE qa.user = :user " +
                    "AND (:fromDate IS NULL OR qa.solvedAt >= :fromDate) " +
                    "AND (:toDate IS NULL OR qa.solvedAt <= :toDate) " +
                    "GROUP BY qa.solvedAt",
            countQuery = "SELECT COUNT(DISTINCT qa.solvedAt) FROM QuizAnswer qa WHERE qa.user = :user " +
                    "AND (:fromDate IS NULL OR qa.solvedAt >= :fromDate) " +
                    "AND (:toDate IS NULL OR qa.solvedAt <= :toDate)")
    Page<DailyQuizStat> findDailyQuizStatsByUser(@Param("user") User user,
                                                 @Param("fromDate") LocalDate fromDate,
                                                 @Param("toDate") LocalDate toDate,
                                                 Pageable pageable);

}
