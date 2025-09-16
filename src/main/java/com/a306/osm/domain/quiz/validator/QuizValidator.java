package com.a306.osm.domain.quiz.validator;

import com.a306.osm.domain.quiz.repository.QuizRepository;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class QuizValidator {

    private static final String LOG_PREFIX = "[QuizValidator] ";

    private final QuizRepository quizRepository;


    public void validateQuizExistence(Integer quizId) {
        log.debug(LOG_PREFIX + "퀴즈 존재 여부 확인: {}", quizId);
        if (!quizRepository.existsById(quizId)) {
            log.warn(LOG_PREFIX + "퀴즈가 존재하지 않습니다.");
            throw new BusinessException(ErrorCode.QUIZ_NOT_FOUND);
        }
        log.debug(LOG_PREFIX + "퀴즈 존재 여부 확인 완료");
    }

    // TODO: earnedSsal 검증 로직 추가 ()
//    public void validateEarnedSsal(int earnedSsal) {
//
//    }

}
