package com.a306.osm.domain.quiz.service.Impl;

import com.a306.osm.domain.quiz.dto.request.QuizResult;
import com.a306.osm.domain.quiz.dto.request.QuizResultsRequest;
import com.a306.osm.domain.quiz.dto.response.DailyQuizResponse;
import com.a306.osm.domain.quiz.dto.response.QuizResultsResponse;
import com.a306.osm.domain.quiz.dto.response.QuizWithNews;
import com.a306.osm.domain.quiz.entity.Quiz;
import com.a306.osm.domain.quiz.entity.QuizAnswer;
import com.a306.osm.domain.quiz.mapper.QuizMapper;
import com.a306.osm.domain.quiz.repository.QuizAnswerRepository;
import com.a306.osm.domain.quiz.repository.QuizRepository;
import com.a306.osm.domain.quiz.service.QuizService;
import com.a306.osm.domain.quiz.validator.QuizValidator;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.domain.user.repository.UserRepository;

import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class QuizServiceImpl implements QuizService {

    private static final String LOG_PREFIX = "[QuizService] ";

    private final QuizRepository quizRepository;
    private final QuizAnswerRepository quizAnswerRepository;
    private final QuizMapper quizMapper;
    private final QuizValidator quizValidator;
    private final UserRepository userRepository;

    @Override
    public DailyQuizResponse getDailyQuizzes(Integer userId) {
//        log.info(LOG_PREFIX + "일일 퀴즈 조회 시도 - 사용자 ID: {}", userId);

        // TODO: 사용자가 푼 기록이 없는 퀴즈 랜덤으로 10개 조회
        // 우선은 내림차순 기준 퀴즈 10개
        List<Quiz> quizzes = quizRepository.findTop10ByOrderByIdDesc();
        log.debug(LOG_PREFIX + "퀴즈 조회 완료: {}건", quizzes.size());

        List<QuizWithNews> quizWithNewsList = quizMapper.toQuizWithNews(quizzes);
        log.debug(LOG_PREFIX + "퀴즈 DTO 매핑 완료");
        log.info(LOG_PREFIX + "일일 퀴즈 조회 성공: {}건", quizzes.size());

        return new DailyQuizResponse(quizWithNewsList, quizzes.size());
    }

    @Override
    @Transactional
    public QuizResultsResponse submitQuizResults(QuizResultsRequest request, Integer userId) {
        log.info(LOG_PREFIX + "퀴즈 결과 제출 시도 - 사용자 ID: {}", userId);

        // TODO: user ssal, accumulatedSsal, quizStreak 업데이트

        // 각 결과에 대한 유효성 검증
        validateQuizResults(request);

        // 퀴즈 답변 매핑 및 저장
        saveQuizAnswers(request, userId);

        // 응답 데이터 계산 및 반환
        return calculateQuizResultsResponse(request);
    }

    // TODO: 퀴즈 ID를 반복문으로 검증하는 부분을 QuizValidator에 일괄 검증 메서드로 분리하기
    private void validateQuizResults(QuizResultsRequest request) {
        for (QuizResult result : request.results()) {
            quizValidator.validateQuizExistence(result.quizId());
        }
        log.debug(LOG_PREFIX + "퀴즈 결과 개별 유효성 검증 완료");
    }

    private void saveQuizAnswers(QuizResultsRequest request, Integer userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        List<QuizAnswer> quizAnswers = request.results().stream()
                .map(result -> {
                    Quiz quiz = quizRepository.findById(result.quizId())
                            .orElseThrow(() -> new BusinessException(ErrorCode.QUIZ_NOT_FOUND));

                    QuizAnswer quizAnswer = quizMapper.toQuizAnswer(result);
                    return QuizAnswer.builder()
                            .boolCorrect(quizAnswer.isBoolCorrect())
                            .quizAnswer(quizAnswer.getQuizAnswer())
                            .userAnswer(quizAnswer.getUserAnswer())
                            .earnSsal(quizAnswer.getEarnSsal())
                            .solvedAt(quizAnswer.getSolvedAt())
                            .user(user)
                            .quiz(quiz)
                            .build();
                })
                .toList();

        log.debug(LOG_PREFIX + "퀴즈 결과 DTO 매핑 완료");

        quizAnswerRepository.saveAll(quizAnswers);
        log.debug(LOG_PREFIX + "퀴즈 결과 저장 완료: {}건", quizAnswers.size());
    }

    private QuizResultsResponse calculateQuizResultsResponse(QuizResultsRequest request) {
        int totalEarnedSsal = request.results().stream()
                .mapToInt(QuizResult::earnedSsal)
                .sum();
        
        long correctCount = request.results().stream()
                .filter(QuizResult::boolCorrect)
                .count();
        
        int totalCount = request.results().size();
        
        log.info(LOG_PREFIX + "퀴즈 결과 제출 성공: 총 {}쌀, {}문제 정답, 총 {}문제", 
                totalEarnedSsal, correctCount, totalCount);
        return new QuizResultsResponse(totalEarnedSsal, (int) correctCount, totalCount);
    }
}
