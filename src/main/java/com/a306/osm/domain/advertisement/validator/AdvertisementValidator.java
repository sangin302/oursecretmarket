package com.a306.osm.domain.advertisement.validator;

import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;

import java.util.Objects;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class AdvertisementValidator {

    private static final String LOG_PREFIX = "[AdvertisementValidator] ";
    private static final Set<String> VALID_PRODUCT_TYPES = Set.of("ITEM", "MANITO");

    public void validateProductType(final String type) {
        log.debug("{}상품 타입 유효성 검사: {}", LOG_PREFIX, type);

        if (Objects.isNull(type) || !VALID_PRODUCT_TYPES.contains(type)) {
            log.warn("{}유효하지 않은 상품 타입: {}", LOG_PREFIX, type);
            throw new BusinessException(ErrorCode.ADVERTISEMENT_TYPE_INVALID);
        }

        log.debug("{}상품 타입 {} 유효성 검사 통과", LOG_PREFIX, type);
    }
}
