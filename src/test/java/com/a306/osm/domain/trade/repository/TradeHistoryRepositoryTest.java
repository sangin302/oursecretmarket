package com.a306.osm.domain.trade.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.a306.osm.domain.trade.entity.TradeHistory;
import com.a306.osm.domain.trade.entity.TradeType;
import com.a306.osm.domain.user.entity.User;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@DataJpaTest
@EnableJpaAuditing
class TradeHistoryRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private TradeHistoryRepository tradeHistoryRepository;

    private User user;
    private TradeHistory incomeTradeHistory;
    private TradeHistory expenseTradeHistory;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .uuid(UUID.randomUUID())
                .name("Test User")
                .email("test@example.com")
                .nickname("testuser")
                .password("password")
                .grade(1)
                .className("A")
                .ssal(0)
                .accumulatedSsal(0)
                .boolBlocked(false)
                .quizStreak(0)
                .boolActive(true)
                .build();
        entityManager.persistAndFlush(user);

        // 수입 거래 내역
        incomeTradeHistory = TradeHistory.builder()
                .price(50000)
                .tradeType(TradeType.ITEM)
                .user(user)
                .productId(1)
                .depositId(1)
                .build();

        // 지출 거래 내역
        expenseTradeHistory = TradeHistory.builder()
                .price(-30000)
                .tradeType(TradeType.ITEM)
                .user(user)
                .productId(2)
                .depositId(2)
                .build();

        entityManager.persistAndFlush(incomeTradeHistory);
        entityManager.persistAndFlush(expenseTradeHistory);
    }

    @Test
    void 사용자별_필터링_거래내역_조회를_성공한다() {
        // given
        int userId = user.getId();
        TradeType type = TradeType.ITEM;
        Pageable pageable = PageRequest.of(0, 10);

        // when
        Page<TradeHistory> result = tradeHistoryRepository.findByUserIdWithFilters(
                userId, type, null, null, pageable);

        // then
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent()).containsExactlyInAnyOrder(incomeTradeHistory, expenseTradeHistory);
    }

    @Test
    void 날짜범위로_거래내역_조회를_성공한다() {
        // given
        int userId = user.getId();
        LocalDateTime startDate = LocalDateTime.now().minusDays(1);
        LocalDateTime endDate = LocalDateTime.now().plusDays(1);
        Pageable pageable = PageRequest.of(0, 10);

        // when
        Page<TradeHistory> result = tradeHistoryRepository.findByUserIdWithFilters(
                userId, null, startDate, endDate, pageable);

        // then
        assertThat(result.getContent()).hasSize(2);
    }

    @Test
    void 기간별_총수입_계산을_성공한다() {
        // given
        int userId = user.getId();
        LocalDateTime startDate = LocalDateTime.now().minusDays(1);
        LocalDateTime endDate = LocalDateTime.now().plusDays(1);

        // when
        int totalIncome = tradeHistoryRepository.getTotalIncomeByPeriod(userId, startDate, endDate, null);

        // then
        assertThat(totalIncome).isEqualTo(50000); // 양수 금액만 합산
    }

    @Test
    void 기간별_총지출_계산을_성공한다() {
        // given
        int userId = user.getId();
        LocalDateTime startDate = LocalDateTime.now().minusDays(1);
        LocalDateTime endDate = LocalDateTime.now().plusDays(1);

        // when
        int totalExpense = tradeHistoryRepository.getTotalExpenseByPeriod(userId, startDate, endDate, null);

        // then
        assertThat(totalExpense).isEqualTo(-30000); // 음수 금액만 합산
    }

    @Test
    void 기간별_거래횟수_계산을_성공한다() {
        // given
        int userId = user.getId();
        LocalDateTime startDate = LocalDateTime.now().minusDays(1);
        LocalDateTime endDate = LocalDateTime.now().plusDays(1);

        // when
        long transactionCount = tradeHistoryRepository.getTransactionCountByPeriod(userId, startDate, endDate, null);

        // then
        assertThat(transactionCount).isEqualTo(2);
    }

    @Test
    void 상품별_거래내역_조회를_성공한다() {
        // given
        int productId = 1;
        Pageable pageable = PageRequest.of(0, 10);

        // when
        Page<TradeHistory> result = tradeHistoryRepository.findByProductId(productId, pageable);

        // then
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getProductId()).isEqualTo(productId);
    }

    @Test
    void 예치금별_거래내역_조회를_성공한다() {
        // given
        int depositId = 1;
        Pageable pageable = PageRequest.of(0, 10);

        // when
        Page<TradeHistory> result = tradeHistoryRepository.findByDepositId(depositId, pageable);

        // then
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getDepositId()).isEqualTo(depositId);
    }

    @Test
    void 거래타입별_기간내_거래횟수_조회를_성공한다() {
        // given
        TradeType type = TradeType.ITEM;
        LocalDateTime startDate = LocalDateTime.now().minusDays(1);
        LocalDateTime endDate = LocalDateTime.now().plusDays(1);

        // when
        long count = tradeHistoryRepository.countByTradeTypeAndDateRange(type, startDate, endDate);

        // then
        assertThat(count).isEqualTo(2); // 두 개의 ITEM 거래
    }

    @Test
    void 거래타입_필터링_조회를_성공한다() {
        // given
        TradeHistory quizTradeHistory = TradeHistory.builder()
                .price(10000)
                .tradeType(TradeType.QUIZ)
                .user(user)
                .productId(null)
                .depositId(null)
                .build();
        entityManager.persistAndFlush(quizTradeHistory);

        int userId = user.getId();
        TradeType type = TradeType.QUIZ;
        Pageable pageable = PageRequest.of(0, 10);

        // when
        Page<TradeHistory> result = tradeHistoryRepository.findByUserIdWithFilters(
                userId, type, null, null, pageable);

        // then
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getTradeType()).isEqualTo(TradeType.QUIZ);
    }
}
