package com.a306.osm.domain.quiz.repository;

import com.a306.osm.domain.quiz.entity.QuizAnswer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizAnswerRepository extends JpaRepository<QuizAnswer, Integer> {
}
