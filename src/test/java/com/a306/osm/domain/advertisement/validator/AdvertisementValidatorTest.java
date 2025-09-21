package com.a306.osm.domain.advertisement.validator;

import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.a306.osm.global.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class AdvertisementValidatorTest {

    private final AdvertisementValidator advertisementValidator = new AdvertisementValidator();

    @ParameterizedTest
    @ValueSource(strings = {"ITEM", "MANITO"})
    void 유효한_상품_타입_검증_성공(String validType) {
        // when & then
        assertThatNoException()
                .isThrownBy(() -> advertisementValidator.validateProductType(validType));
    }

    @ParameterizedTest
    @ValueSource(strings = {"INVALID", "item", "manito", "", " "})
    void 유효하지_않은_상품_타입_검증_실패(String invalidType) {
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