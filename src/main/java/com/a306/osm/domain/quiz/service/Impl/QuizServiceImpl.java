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
import com.a306.osm.domain.tax.entity.Tax;
import com.a306.osm.domain.tax.entity.TaxBracket;
import com.a306.osm.domain.tax.repository.TaxRepository;
import com.a306.osm.domain.trade.service.TradeService;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.domain.user.repository.UserRepository;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.constants.TradeType;
import com.a306.osm.global.exception.BusinessException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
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
    private static final int DAILY_QUIZ_COUNT = 10;

    private final QuizRepository quizRepository;
    private final QuizAnswerRepository quizAnswerRepository;
    private final QuizMapper quizMapper;
    private final QuizValidator quizValidator;
    private final UserRepository userRepository;
    private final TaxRepository taxRepository;
    private final TradeService tradeService;

    @Override
    public DailyQuizResponse getDailyQuizzes(Integer userId) {
        log.info(LOG_PREFIX + "일일 퀴즈 조회 시도 - 사용자 ID: {}", userId);

        List<Quiz> unsolvedQuizzes = findUnsolvedQuizzes(userId);
        List<Quiz> selectedQuizzes = selectRandomQuizzesWithUniqueNews(unsolvedQuizzes);

        List<QuizWithNews> quizWithNewsList = quizMapper.toQuizWithNews(selectedQuizzes);
        log.info(LOG_PREFIX + "일일 퀴즈 조회 성공: {}건", selectedQuizzes.size());

        return new DailyQuizResponse(quizWithNewsList, selectedQuizzes.size());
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

        // 결과 계산
        int totalEarnedSsal = calculateTotalEarnedSsal(request);
        TaxBracket currentTaxBracket = managedUser.getTaxBracket();
        int taxAmount = (int) (totalEarnedSsal * currentTaxBracket.getTaxRate());
        long correctCount = request.results().stream().filter(QuizResult::boolCorrect).count();
        int totalCount = request.results().size();

        // 사용자 상태 업데이트 (ssal, accumulatedSsal, quizStreak)
        updateUserStats(managedUser, totalEarnedSsal, taxAmount);

        // 응답 데이터 계산 및 반환
        return createQuizResultsResponse(totalEarnedSsal, taxAmount, currentTaxBracket, (int) correctCount, totalCount);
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

    private QuizResultsResponse createQuizResultsResponse(int totalEarnedSsal, int taxAmount, TaxBracket taxBracket,
                                                          int correctCount, int totalCount) {
        log.info(LOG_PREFIX + "퀴즈 결과 제출 성공: 총 {}쌀, 세금 {}, {}문제 정답, 총 {}문제",
                totalEarnedSsal, taxAmount, correctCount, totalCount);
        return new QuizResultsResponse(totalEarnedSsal, taxAmount, taxBracket, correctCount, totalCount);
    }

    private void updateUserStats(User user, int totalEarnedSsal, int taxAmount) {
        int netSsal = totalEarnedSsal - taxAmount;

        if (taxAmount > 0) {
            Tax tax = Tax.builder()
                    .amount(taxAmount)
                    .bracket(user.getTaxBracket())
                    .user(user)
                    .build();
            taxRepository.save(tax);
        }

        // 쌀 추가, 누적 쌀 및 세금 업데이트
        user.addSsal(netSsal);
        if (netSsal != 0) {
            tradeService.createTradeHistory(user.getId(), TradeType.QUIZ.getDescription(), netSsal, TradeType.QUIZ);
        }
        user.updateAccumulatedSsal(netSsal); // 누적 쌀은 세후 금액으로
        user.addMonthlyQuizIncome(totalEarnedSsal);
        user.increaseAccumulatedTax(taxAmount);

        // TaxBracket 업데이트
        TaxBracket newBracket = Arrays.stream(TaxBracket.values())
                .filter(bracket -> user.getMonthlyQuizIncome() >= bracket.getMinIncome())
                .max(Comparator.comparing(TaxBracket::getMinIncome))
                .orElse(TaxBracket.BRACKET_1);

        if (user.getTaxBracket() != newBracket) {
            user.updateTaxBracket(newBracket);
            log.info(LOG_PREFIX + "사용자 ID: {}의 TaxBracket 업데이트 -> {}", user.getId(), newBracket);
        }

        // 퀴즈 연속 학습일 업데이트
        updateQuizStreak(user);

        log.debug(LOG_PREFIX + "사용자 상태 업데이트 완료 - 사용자 ID: {}, 획득 쌀: {}, 세금: {}",
                user.getId(), netSsal, taxAmount);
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

    private List<Quiz> findUnsolvedQuizzes(Integer userId) {
        List<Quiz> unsolvedQuizzes = quizRepository.findUnsolvedQuizzesByUser(userId);
        log.debug(LOG_PREFIX + "사용자가 풀지 않은 퀴즈 조회 완료: {}건", unsolvedQuizzes.size());
        return unsolvedQuizzes;
    }

    private List<Quiz> selectRandomQuizzesWithUniqueNews(List<Quiz> availableQuizzes) {
//        Collections.shuffle(availableQuizzes);
        log.debug(LOG_PREFIX + "퀴즈 랜덤 셔플 완료");

        Set<Integer> selectedNewsIds = new HashSet<>();
        List<Quiz> selectedQuizzes = new ArrayList<>();

        for (Quiz quiz : availableQuizzes) {
            if (selectedQuizzes.size() >= DAILY_QUIZ_COUNT) {
                break;
            }

            Integer newsId = quiz.getNews().getId();
            if (!selectedNewsIds.contains(newsId)) {
                selectedNewsIds.add(newsId);
                selectedQuizzes.add(quiz);
            }
        }

        if (selectedQuizzes.size() < DAILY_QUIZ_COUNT) {
            log.error(LOG_PREFIX + "선택 가능한 퀴즈 부족: 필요 {}개, 실제 {}개", DAILY_QUIZ_COUNT, selectedQuizzes.size());
            throw new BusinessException(ErrorCode.QUIZ_INSUFFICIENT_AVAILABLE);
        }

        log.debug(LOG_PREFIX + "중복되지 않는 뉴스의 퀴즈 {}개 선택 완료", selectedQuizzes.size());
        return selectedQuizzes;
    }
}
