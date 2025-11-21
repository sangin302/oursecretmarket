package com.a306.osm.domain.quiz.repository;

import com.a306.osm.domain.quiz.entity.Quiz;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface QuizRepository extends JpaRepository<Quiz, Integer> {

    List<Quiz> findTop10ByOrderByIdDesc();

    @Query("SELECT q FROM Quiz q order by q.id")
    List<Quiz> findUnsolvedQuizzesByUser(@Param("userId") Integer userId);
}
