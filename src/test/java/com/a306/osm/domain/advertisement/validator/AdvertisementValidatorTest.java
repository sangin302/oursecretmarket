package com.a306.osm.domain.advertisement.validator;

import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.a306.osm.global.constants.TradeType;
import com.a306.osm.global.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class AdvertisementValidatorTest {

    private final AdvertisementValidator advertisementValidator = new AdvertisementValidator();

    @ParameterizedTest
    @EnumSource(value = TradeType.class, names = {"ITEM", "MANITO"})
    void 유효한_상품_타입_검증_성공(TradeType validType) {
        // when & then
        assertThatNoException()
                .isThrownBy(() -> advertisementValidator.validateProductType(validType));
    }

    @ParameterizedTest
    @EnumSource(value = TradeType.class, names = {"ADVERTISEMENT", "QUIZ"})
    void 유효하지_않은_상품_타입_검증_실패(TradeType invalidType) {
        // when & then
        assertThatThrownBy(() -> advertisementValidator.validateProductType(invalidType))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void null_상품_타입_검증_실패() {
        // when & then
        assertThatThrownBy(() -> advertisementValidator.validateProductType(null))
                .isInstanceOf(BusinessException.class);
    }
}
