package com.a306.osm.domain.quiz.repository;

import com.a306.osm.domain.quiz.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface QuizRepository extends JpaRepository<Quiz, Integer> {

    List<Quiz> findTop10ByOrderByIdDesc();

    @Query("SELECT q FROM Quiz q " +
            "LEFT JOIN QuizAnswer qa ON q.id = qa.quiz.id AND qa.user.id = :userId " +
            "WHERE qa.id IS NULL")
    List<Quiz> findUnsolvedQuizzesByUser(@Param("userId") Integer userId);
}
