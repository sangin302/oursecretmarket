package com.a306.osm.domain.quiz.service.Impl;

import com.a306.osm.domain.quiz.dto.query.DailyQuizStat;
import com.a306.osm.domain.quiz.dto.request.QuizHistoriesRequest;
import com.a306.osm.domain.quiz.dto.request.QuizResult;
import com.a306.osm.domain.quiz.dto.request.QuizResultsRequest;
import com.a306.osm.domain.quiz.dto.response.DailyQuizResponse;
import com.a306.osm.domain.quiz.dto.response.QuizHistoriesResponse;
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
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class QuizServiceImpl implements QuizService {

    private static final String LOG_PREFIX = "[QuizService] ";
    private static final int MIN_PAGE = 1;
    private static final int MAX_PAGE = 10;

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
    public QuizResultsResponse submitQuizResults(QuizResultsRequest request, User user) {
        log.info(LOG_PREFIX + "퀴즈 결과 제출 시도 - 사용자 ID: {}", user.getId());

        User managedUser = userRepository.findById(user.getId())
            .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        // 각 결과에 대한 유효성 검증
        quizValidator.validateQuizResults(request);

        // 퀴즈 답변 매핑 및 저장
        saveQuizAnswers(request, managedUser);

        // 사용자 상태 업데이트 (ssal, accumulatedSsal, quizStreak)
        updateUserStats(request, managedUser);

        // 응답 데이터 계산 및 반환
        return calculateQuizResultsResponse(request);
    }

    @Override
    public QuizHistoriesResponse getQuizHistories(final User user, final QuizHistoriesRequest request) {
        log.info(LOG_PREFIX + "퀴즈 히스토리 조회 시도 - 사용자 ID: {}", user.getId());

        int page = Objects.isNull(request.page()) ? MIN_PAGE : request.page();
        int size = Objects.isNull(request.size()) ? MAX_PAGE : request.size();
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "solvedAt"));

        Page<DailyQuizStat> dailyStats = quizAnswerRepository.findDailyQuizStatsByUser(
                user,
                request.fromDate(),
                request.toDate(),
                pageable
        );

        log.info(LOG_PREFIX + "퀴즈 히스토리 조회 완료: {}건", dailyStats.getTotalElements());
        return quizMapper.toQuizHistoriesResponse(dailyStats);
    }

    private void saveQuizAnswers(QuizResultsRequest request, User user) {
        List<QuizAnswer> quizAnswers = request.results().stream()
                .map(result -> {
                    Quiz quiz = quizRepository.findById(result.quizId())
                            .orElseThrow(() -> new BusinessException(ErrorCode.QUIZ_NOT_FOUND));
                    return quizMapper.toQuizAnswer(result, user, quiz);
                })
                .toList();

        log.debug(LOG_PREFIX + "퀴즈 결과 DTO 매핑 완료");

        quizAnswerRepository.saveAll(quizAnswers);
        log.debug(LOG_PREFIX + "퀴즈 결과 저장 완료: {}건", quizAnswers.size());
    }

    private QuizResultsResponse calculateQuizResultsResponse(QuizResultsRequest request) {
        int totalEarnedSsal = calculateTotalEarnedSsal(request);

        long correctCount = request.results().stream()
                .filter(QuizResult::boolCorrect)
                .count();

        int totalCount = request.results().size();

        log.info(LOG_PREFIX + "퀴즈 결과 제출 성공: 총 {}쌀, {}문제 정답, 총 {}문제",
                totalEarnedSsal, correctCount, totalCount);
        return new QuizResultsResponse(totalEarnedSsal, (int) correctCount, totalCount);
    }

    private void updateUserStats(QuizResultsRequest request, User user) {
        int totalEarnedSsal = calculateTotalEarnedSsal(request);

        // 쌀 추가 및 누적 쌀 업데이트
        user.addSsal(totalEarnedSsal);
        user.updateAccumulatedSsal(totalEarnedSsal);

        // 퀴즈 연속 학습일 업데이트
        updateQuizStreak(user);

        log.debug(LOG_PREFIX + "사용자 상태 업데이트 완료 - 사용자 ID: {}, 획득 쌀: {}",
                user.getId(), totalEarnedSsal);
    }

    private int calculateTotalEarnedSsal(QuizResultsRequest request) {
        return request.results().stream()
                .mapToInt(QuizResult::earnedSsal)
                .sum();
    }

    private void updateQuizStreak(User user) {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        boolean hasYesterdayRecord = quizAnswerRepository.existsByUserAndSolvedAt(user, yesterday);

        user.updateQuizStreak(hasYesterdayRecord);

        log.debug(LOG_PREFIX + "퀴즈 연속 학습일 업데이트 완료 - 사용자 ID: {}, 어제 기록 존재: {}, 현재 연속일: {}",
                user.getId(), hasYesterdayRecord, user.getQuizStreak());
    }
}
