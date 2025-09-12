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

    @Override
    public DailyQuizResponse getDailyQuizzes(Long userId) {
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
    public QuizResultsResponse submitQuizResults(QuizResultsRequest request, Long userId) {
        log.info(LOG_PREFIX + "퀴즈 결과 제출 시도 - 사용자 ID: {}", userId);

        // TODO: user ssal, accumulatedSsal, quizStreak 업데이트

        // 결과 사이즈 유효성 검증
        quizValidator.validateResultsSize(request);
        log.debug(LOG_PREFIX + "퀴즈 결과 사이즈 검증 완료");

        // 각 결과에 대한 유효성 검증
        for (QuizResult result : request.results()) {
            quizValidator.validateQuizExistence(result.quizId());
            quizValidator.validateUserAnswer(result.userAnswer());
        }
        log.debug(LOG_PREFIX + "퀴즈 결과 개별 유효성 검증 완료");

        // DTO를 엔티티로 변환
        List<QuizAnswer> quizAnswers = quizMapper.toQuizAnswersList(request.results(), userId);
        log.debug(LOG_PREFIX + "퀴즈 결과 DTO 매핑 완료");

        // 저장
        quizAnswerRepository.saveAll(quizAnswers);
        log.debug(LOG_PREFIX + "퀴즈 결과 저장 완료: {}건", quizAnswers.size());

        // 응답 데이터 계산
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
