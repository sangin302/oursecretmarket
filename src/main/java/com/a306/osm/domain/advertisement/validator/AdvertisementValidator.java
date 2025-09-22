package com.a306.osm.domain.advertisement.validator;

import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.constants.TradeType;
import com.a306.osm.global.exception.BusinessException;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class AdvertisementValidator {

    private static final String LOG_PREFIX = "[AdvertisementValidator] ";
    private static final Set<TradeType> VALID_PRODUCT_TYPES = Set.of(TradeType.ITEM, TradeType.MANITO);

    public void validateProductType(final String type) {
        log.debug("{}상품 타입 유효성 검사: {}", LOG_PREFIX, type);

        try {
            TradeType tradeType = TradeType.valueOf(type.toUpperCase());
            if (!VALID_PRODUCT_TYPES.contains(tradeType)) {
                throw new BusinessException(ErrorCode.ADVERTISEMENT_TYPE_INVALID);
            }
        } catch (IllegalArgumentException | NullPointerException e) {
            log.warn("{}유효하지 않은 상품 타입: {}", LOG_PREFIX, type);
            throw new BusinessException(ErrorCode.ADVERTISEMENT_TYPE_INVALID);
        }

        log.debug("{}상품 타입 {} 유효성 검사 통과", LOG_PREFIX, type);
    }
}
