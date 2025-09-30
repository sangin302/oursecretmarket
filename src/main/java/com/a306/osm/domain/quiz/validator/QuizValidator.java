package com.a306.osm.domain.quiz.validator;

import com.a306.osm.domain.quiz.dto.request.QuizResult;
import com.a306.osm.domain.quiz.dto.request.QuizResultsRequest;
import com.a306.osm.domain.quiz.entity.Quiz;
import com.a306.osm.domain.quiz.entity.QuizType;
import com.a306.osm.domain.quiz.repository.QuizRepository;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class QuizValidator {

    private static final String LOG_PREFIX = "[QuizValidator] ";

    private final QuizRepository quizRepository;

    public void validateQuizResults(QuizResultsRequest request) {
        log.debug(LOG_PREFIX + "퀴즈 결과 검증 시작");

        for (QuizResult result : request.results()) {
            Quiz quiz = getQuizById(result.quizId());
            validateEarnedSsal(quiz, result);
        }
        log.debug(LOG_PREFIX + "퀴즈 결과 검증 완료");
    }

    // 퀴즈 존재 여부 확인위한 헬퍼 메서드
    private Quiz getQuizById(Integer quizId) {
        log.debug(LOG_PREFIX + "퀴즈 존재 여부 확인 및 조회: {}", quizId);
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> {
                    log.warn(LOG_PREFIX + "퀴즈가 존재하지 않습니다: {}", quizId);
                    return new BusinessException(ErrorCode.QUIZ_NOT_FOUND);
                });
        log.debug(LOG_PREFIX + "퀴즈 존재 여부 확인 및 조회 완료: {}", quizId);
        return quiz;
    }

    // 개별 퀴즈 결과의 earnedSsal 검증을 위한 헬퍼 메서드
    private void validateEarnedSsal(Quiz quiz, QuizResult result) {
        int expectedSsal = calculateExpectedSsal(quiz.getType(), result.boolCorrect());

        if (!Objects.equals(result.earnedSsal(), expectedSsal)) {
            log.warn(LOG_PREFIX + "잘못된 획득 쌀 점수 - 퀴즈ID: {}, 예상: {}, 실제: {}",
                    result.quizId(), expectedSsal, result.earnedSsal());
            throw new BusinessException(ErrorCode.QUIZ_EARNED_SSAL_INVALID);
        }
    }

    // 퀴즈 타입과 정답 여부에 따른 예상 획득 쌀 점수 계산 헬퍼 메서드
    private int calculateExpectedSsal(QuizType quizType, boolean isCorrect) {
        if (!isCorrect) {
            return 0;
        }

        return switch (quizType) {
            case SUBJECTIVE -> 10000;
            case OBJECTIVE -> 8000;
        };
    }

}
