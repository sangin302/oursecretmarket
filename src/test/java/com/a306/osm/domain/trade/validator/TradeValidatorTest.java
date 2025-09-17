package com.a306.osm.domain.trade.validator;

import static com.a306.osm.global.constants.ErrorCode.INVALID_PERIOD;
import static com.a306.osm.global.constants.ErrorCode.INVALID_TRADE_CATEGORY;
import static com.a306.osm.global.constants.ErrorCode.INVALID_TRADE_TYPE;
import static com.a306.osm.global.constants.ErrorCode.TRADE_ACCESS_DENIED;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.a306.osm.domain.trade.entity.TradeHistory;
import com.a306.osm.domain.trade.entity.TradeType;
import com.a306.osm.global.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TradeValidatorTest {

    @InjectMocks
    private TradeValidator tradeValidator;

    @Test
    void 거래_접근권한_검증을_성공한다() {
        // given
        int userId = 1;
        TradeHistory tradeHistory = TradeHistory.builder()
                .price(50000)
                .tradeType(TradeType.ITEM)
                .userId(userId)
                .productId(1)
                .depositId(1)
                .build();

        // when & then
        assertThatNoException().isThrownBy(() ->
                tradeValidator.validateTradeAccess(tradeHistory, userId));
    }

    @Test
    void 다른사용자의_거래접근시_예외발생() {
        // given
        int ownerId = 1;
        int requesterId = 2;
        TradeHistory tradeHistory = TradeHistory.builder()
                .price(50000)
                .tradeType(TradeType.ITEM)
                .userId(ownerId)
                .productId(1)
                .depositId(1)
                .build();

        // when & then
        assertThatThrownBy(() -> tradeValidator.validateTradeAccess(tradeHistory, requesterId))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", TRADE_ACCESS_DENIED);
    }

    @Test
    void 통계파라미터_검증을_성공한다() {
        // given
        String period = "monthly";
        String type = "ITEM";
        String category = "도서";

        // when & then
        assertThatNoException().isThrownBy(() ->
                tradeValidator.validateStatisticsParameters(period, type, category));
    }

    @Test
    void 유효하지않은_기간으로_통계조회시_예외발생() {
        // given
        String invalidPeriod = "invalid";
        String type = "ITEM";
        String category = "도서";

        // when & then
        assertThatThrownBy(() ->
                tradeValidator.validateStatisticsParameters(invalidPeriod, type, category))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", INVALID_PERIOD);
    }

    @Test
    void 유효하지않은_타입으로_통계조회시_예외발생() {
        // given
        String period = "monthly";
        String invalidType = "invalid";
        String category = "도서";

        // when & then
        assertThatThrownBy(() ->
                tradeValidator.validateStatisticsParameters(period, invalidType, category))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", INVALID_TRADE_TYPE);
    }

    @Test
    void 유효하지않은_카테고리로_통계조회시_예외발생() {
        // given
        String period = "monthly";
        String type = "ITEM";
        String invalidCategory = "invalid";

        // when & then
        assertThatThrownBy(() ->
                tradeValidator.validateStatisticsParameters(period, type, invalidCategory))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", INVALID_TRADE_CATEGORY);
    }

    @Test
    void null_파라미터로_통계조회시_성공한다() {
        // given
        String period = null;
        String type = null;
        String category = null;

        // when & then
        assertThatNoException().isThrownBy(() ->
                tradeValidator.validateStatisticsParameters(period, type, category));
    }
}
