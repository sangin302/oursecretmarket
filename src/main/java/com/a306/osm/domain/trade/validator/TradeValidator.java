package com.a306.osm.domain.trade.validator;

import com.a306.osm.domain.trade.entity.TradeHistory;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import java.util.Objects;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class TradeValidator {

    private static final String LOG_PREFIX = "[TradeValidator] ";

    private static final Set<String> VALID_PERIODS = Set.of("DAILY", "WEEKLY", "MONTHLY", "ALL");
    private static final Set<String> VALID_TYPES = Set.of("MANITO", "ITEM", "ALL");
    private static final Set<String> VALID_CATEGORIES = Set.of("STATIONERY", "CLOTHING", "HOBBIES", "BEAUTY",
            "BOOKS", "OTHERS", "ALL");

    /**
     * 거래 접근 권한을 검증합니다. 거래 당사자만 거래 정보를 조회할 수 있습니다.
     *
     * @param tradeHistory 거래 내역
     * @param userId       요청 사용자 ID
     */
    public void validateTradeAccess(final TradeHistory tradeHistory, final int userId) {
        // 오직 TradeHistory의 user만 접근 가능
        if (tradeHistory.getUser().getId() != userId) {
            log.warn("{} 거래 접근 권한 없음 - 거래 ID: {}, 요청 사용자: {}, 거래 사용자: {}",
                    LOG_PREFIX, tradeHistory.getId(), userId, tradeHistory.getUser().getId());
            throw new BusinessException(ErrorCode.TRADE_ACCESS_DENIED);
        }

        log.debug("{} 거래 접근 권한 확인 완료 - 거래 ID: {}, 사용자: {}", LOG_PREFIX, tradeHistory.getId(), userId);
    }

    /**
     * 통계 조회 파라미터를 검증합니다.
     *
     * @param period   조회 기간
     * @param type     거래 타입
     * @param category 상품 카테고리
     */
    public void validateStatisticsParameters(final String period,
                                             final String type,
                                             final String category) {
        validateParameter(period, VALID_PERIODS, ErrorCode.INVALID_PERIOD, "조회 기간");
        validateParameter(type, VALID_TYPES, ErrorCode.INVALID_TRADE_TYPE, "거래 타입");
        validateParameter(category, VALID_CATEGORIES, ErrorCode.INVALID_TRADE_CATEGORY, "상품 카테고리");
    }

    private void validateParameter(final String value,
                                   final Set<String> validValues,
                                   final ErrorCode errorCode,
                                   final String fieldName) {
        if (!Objects.isNull(value) && !validValues.contains(value)) {
            log.warn("{} 유효하지 않은 {}: {}", LOG_PREFIX, fieldName, value);
            throw new BusinessException(errorCode);
        }
    }
}
