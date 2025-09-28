package com.a306.osm.domain.trade.validator;

import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class TradeValidator {

    private static final String LOG_PREFIX = "[TradeValidator]";

    public void validateSameUser(final Integer buyerId, final Integer sellerId) {
        log.debug("{} 구매자와 판매자가 같은 사용자인지 검증 시작: buyerId={}, sellerId={}", LOG_PREFIX, buyerId, sellerId);
        if (buyerId.equals(sellerId)) {
            log.warn("{} 구매자와 판매자가 같은 사용자입니다: buyerId={}, sellerId={}", LOG_PREFIX, buyerId, sellerId);
            throw new BusinessException(ErrorCode.TRADE_SAME_USER);
        }
        log.debug("{} 구매자와 판매자가 다른 사용자입니다: buyerId={}, sellerId={}", LOG_PREFIX, buyerId, sellerId);
    }
}
