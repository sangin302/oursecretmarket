package com.a306.osm.domain.trade.validator;

import com.a306.osm.domain.trade.entity.TradeHistory;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class TradeValidator {

    private static final List<String> VALID_PERIODS = Arrays.asList("DAILY", "WEEKLY", "MONTHLY", "ALL");
    private static final List<String> VALID_TYPES = Arrays.asList("MANITO", "ITEM", "ALL");
    private static final List<String> VALID_CATEGORIES = Arrays.asList("STATIONERY", "CLOTHING", "HOBBIES", "BEAUTY", "BOOKS", "OTHERS", "ALL");

    /**
     * 거래 접근 권한을 검증합니다.
     *
     * @param tradeHistory 거래 내역
     * @param userId       요청 사용자 ID
     */
    public void validateTradeAccess(final TradeHistory tradeHistory, final int userId) {
        // TradeHistory의 userId는 거래 당사자 중 하나여야 함
        // Todo: 실제 구현에서는 Product의 sellerId와 Deposit의 buyerId도 확인해야 함
        boolean hasAccess = tradeHistory.getUser().getId() == userId;

        if (!hasAccess) {
            log.warn("거래 접근 권한 없음 - 거래 ID: {}, 요청 사용자: {}, 거래 사용자: {}",
                    tradeHistory.getId(), userId, tradeHistory.getUser().getId());
            throw new BusinessException(ErrorCode.TRADE_ACCESS_DENIED);
        }
    }

    /**
     * 통계 조회 파라미터를 검증합니다.
     *
     * @param period   조회 기간
     * @param type     거래 타입
     * @param category 상품 카테고리
     */
    public void validateStatisticsParameters(final String period, final String type, final String category) {
        if (period != null && !VALID_PERIODS.contains(period)) {
            log.warn("유효하지 않은 조회 기간: {}", period);
            throw new BusinessException(ErrorCode.INVALID_PERIOD);
        }

        if (type != null && !VALID_TYPES.contains(type)) {
            log.warn("유효하지 않은 거래 타입: {}", type);
            throw new BusinessException(ErrorCode.INVALID_TRADE_TYPE);
        }

        if (category != null && !VALID_CATEGORIES.contains(category)) {
            log.warn("유효하지 않은 상품 카테고리: {}", category);
            throw new BusinessException(ErrorCode.INVALID_TRADE_CATEGORY);
        }
    }
}
