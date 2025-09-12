package com.a306.osm.domain.quiz.validator;

import com.a306.osm.domain.quiz.dto.request.QuizResultsRequest;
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

    public void validateResultsSize(QuizResultsRequest request) {
        log.debug(LOG_PREFIX + "퀴즈 결과 사이즈 유효성 검증 시작");
        
        if (request.results() == null || request.results().size() != 10) {
            log.warn(LOG_PREFIX + "퀴즈 결과 사이즈가 10이 아닙니다. 현재 사이즈: {}", 
                request.results() == null ? "null" : request.results().size());
            throw new BusinessException(ErrorCode.QUIZ_RESULTS_SIZE_INVALID);
        }
        
        log.debug(LOG_PREFIX + "퀴즈 결과 사이즈 유효성 검증 완료");
    }

    public void validateQuizExistence(Long quizId) {
        log.debug(LOG_PREFIX + "퀴즈 존재 여부 확인: {}", quizId);
        if (!quizRepository.existsById(quizId)) {
            log.warn(LOG_PREFIX + "퀴즈가 존재하지 않습니다.");
            throw new BusinessException(ErrorCode.QUIZ_NOT_FOUND);
        }
        log.debug(LOG_PREFIX + "퀴즈 존재 여부 확인 완료");
    }

    public void validateUserAnswer(String userAnswer) {
        log.debug(LOG_PREFIX + "userAnswer 유효성 검증 시작: {}", userAnswer);

        // 1. 길이 위반
        if (userAnswer == null || userAnswer.isEmpty() || userAnswer.length() > 50) {
            log.warn(LOG_PREFIX + "userAnswer 길이 유효성 검증 실패: {}", userAnswer);
            throw new BusinessException(ErrorCode.USER_INPUT_INVALID_LENGTH);
        }

        // 2. 공백만 입력
        if (userAnswer.trim().isEmpty()) {
            log.warn(LOG_PREFIX + "userAnswer 공백만 입력됨: {}", userAnswer);
            throw new BusinessException(ErrorCode.USER_INPUT_BLANK);
        }
        log.debug(LOG_PREFIX + "userAnswer 유효성 검증 완료");

    }

//    public void validateEarnedSsal(int earnedSsal) {
//
//    }

}
