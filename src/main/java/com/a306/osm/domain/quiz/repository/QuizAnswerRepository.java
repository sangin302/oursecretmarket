package com.a306.osm.domain.quiz.repository;

import com.a306.osm.domain.quiz.entity.QuizAnswer;
import com.a306.osm.domain.user.entity.User;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizAnswerRepository extends JpaRepository<QuizAnswer, Integer> {

    boolean existsByUserAndSolvedAt(User user, LocalDate solvedAt);
}
