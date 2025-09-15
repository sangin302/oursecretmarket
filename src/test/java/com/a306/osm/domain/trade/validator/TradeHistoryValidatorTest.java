package com.a306.osm.domain.trade.validator;

import static com.a306.osm.global.constants.ErrorCode.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.a306.osm.domain.trade.entity.TradeHistory;
import com.a306.osm.domain.trade.entity.TradeType;
import com.a306.osm.global.exception.BusinessException;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TradeHistoryValidatorTest {

    private TradeHistoryValidator tradeHistoryValidator;

    @BeforeEach
    void setUp() {
        tradeHistoryValidator = new TradeHistoryValidator();
    }

    @Test
    void 거래내역_접근권한_검증을_성공한다() {
        // given
        int tradeHistoryUserId = 1;
        int requesterId = 1;

        // when & then
        tradeHistoryValidator.validateTradeHistoryAccess(tradeHistoryUserId, requesterId);
    }

    @Test
    void 권한없는_사용자가_접근시_예외발생() {
        // given
        int tradeHistoryUserId = 1;
        int requesterId = 2;

        // when & then
        assertThatThrownBy(() -> tradeHistoryValidator.validateTradeHistoryAccess(tradeHistoryUserId, requesterId))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", TRADE_HISTORY_ACCESS_DENIED);
    }

    @Test
    void 날짜범위_검증을_성공한다() {
        // given
        LocalDateTime startDate = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime endDate = LocalDateTime.of(2024, 12, 31, 23, 59);

        // when & then
        tradeHistoryValidator.validateDateRange(startDate, endDate);
    }

    @Test
    void 시작일시가_종료일시보다_늦으면_예외발생() {
        // given
        LocalDateTime startDate = LocalDateTime.of(2024, 12, 31, 23, 59);
        LocalDateTime endDate = LocalDateTime.of(2024, 1, 1, 0, 0);

        // when & then
        assertThatThrownBy(() -> tradeHistoryValidator.validateDateRange(startDate, endDate))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", INVALID_DATE_RANGE);
    }

    @Test
    void 날짜문자열_파싱을_성공한다() {
        // given
        String dateString = "2024-01-15";

        // when
        LocalDateTime result = tradeHistoryValidator.parseDate(dateString);

        // then
        assertThat(result).isEqualTo(LocalDateTime.of(2024, 1, 15, 0, 0));
    }

    @Test
    void null_날짜문자열은_null을_반환한다() {
        // given
        String dateString = null;

        // when
        LocalDateTime result = tradeHistoryValidator.parseDate(dateString);

        // then
        assertThat(result).isNull();
    }

    @Test
    void 빈_날짜문자열은_null을_반환한다() {
        // given
        String dateString = "";

        // when
        LocalDateTime result = tradeHistoryValidator.parseDate(dateString);

        // then
        assertThat(result).isNull();
    }

    @Test
    void 잘못된_날짜형식은_예외발생() {
        // given
        String dateString = "2024/01/15";

        // when & then
        assertThatThrownBy(() -> tradeHistoryValidator.parseDate(dateString))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", INVALID_DATE_FORMAT);
    }

    @Test
    void 종료날짜_파싱을_성공한다() {
        // given
        String dateString = "2024-01-15";

        // when
        LocalDateTime result = tradeHistoryValidator.parseEndDate(dateString);

        // then
        assertThat(result).isEqualTo(LocalDateTime.of(2024, 1, 15, 23, 59, 59));
    }

    @Test
    void 유효한_조회기간_검증을_성공한다() {
        // given
        String period = "month";

        // when & then
        tradeHistoryValidator.validatePeriod(period);
    }

    @Test
    void null_조회기간은_검증을_통과한다() {
        // given
        String period = null;

        // when & then
        tradeHistoryValidator.validatePeriod(period);
    }

    @Test
    void 잘못된_조회기간은_예외발생() {
        // given
        String period = "invalid";

        // when & then
        assertThatThrownBy(() -> tradeHistoryValidator.validatePeriod(period))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", INVALID_PERIOD_FORMAT);
    }

    @Test
    void 거래내역_소유권_검증을_성공한다() {
        // given
        TradeHistory tradeHistory = TradeHistory.builder()
                .price(50000)
                .tradeType(TradeType.ITEM)
                .userId(1)
                .productId(1)
                .depositId(1)
                .build();
        int userId = 1;

        // when & then
        tradeHistoryValidator.validateTradeHistoryOwnership(tradeHistory, userId);
    }

    @Test
    void 거래내역_소유자가_다르면_예외발생() {
        // given
        TradeHistory tradeHistory = TradeHistory.builder()
                .price(50000)
                .tradeType(TradeType.ITEM)
                .userId(1)
                .productId(1)
                .depositId(1)
                .build();
        int userId = 2;

        // when & then
        assertThatThrownBy(() -> tradeHistoryValidator.validateTradeHistoryOwnership(tradeHistory, userId))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", TRADE_HISTORY_ACCESS_DENIED);
    }

    @Test
    void 유효한_거래금액_검증을_성공한다() {
        // given
        int price = 50000;

        // when & then
        tradeHistoryValidator.validatePrice(price);
    }

    @Test
    void 거래금액이_0이면_예외발생() {
        // given
        int price = 0;

        // when & then
        assertThatThrownBy(() -> tradeHistoryValidator.validatePrice(price))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", INVALID_TRADE_PRICE);
    }
}