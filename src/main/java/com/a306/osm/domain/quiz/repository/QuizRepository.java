package com.a306.osm.domain.quiz.repository;

import com.a306.osm.domain.quiz.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizRepository extends JpaRepository<Quiz, Integer> {

    List<Quiz> findTop10ByOrderByIdDesc();
}
