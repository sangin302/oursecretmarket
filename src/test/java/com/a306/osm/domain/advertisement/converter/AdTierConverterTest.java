package com.a306.osm.domain.advertisement.converter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.a306.osm.domain.product.entity.AdTier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class AdTierConverterTest {

    private final AdTierConverter converter = new AdTierConverter();

    @ParameterizedTest
    @CsvSource({
            "PREMIUM, 1",
            "BASIC, 2",
            "LITE, 3"
    })
    void AdTier를_데이터베이스_컬럼값으로_변환한다(AdTier adTier, Integer expectedId) {
        // when
        Integer result = converter.convertToDatabaseColumn(adTier);

        // then
        assertThat(result).isEqualTo(expectedId);
    }

    @Test
    void null_AdTier를_null로_변환한다() {
        // when
        Integer result = converter.convertToDatabaseColumn(null);

        // then
        assertThat(result).isNull();
    }

    @ParameterizedTest
    @CsvSource({
            "1, PREMIUM",
            "2, BASIC",
            "3, LITE"
    })
    void 데이터베이스_컬럼값을_AdTier로_변환한다(Integer id, AdTier expectedAdTier) {
        // when
        AdTier result = converter.convertToEntityAttribute(id);

        // then
        assertThat(result).isEqualTo(expectedAdTier);
    }

    @ParameterizedTest
    @NullSource
    void null_ID를_null_AdTier로_변환한다(Integer nullId) {
        // when
        AdTier result = converter.convertToEntityAttribute(nullId);

        // then
        assertThat(result).isNull();
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 4, 5, -1, 999})
    void 유효하지_않은_ID로_예외를_발생시킨다(Integer invalidId) {
        // when & then
        assertThatThrownBy(() -> converter.convertToEntityAttribute(invalidId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("유효하지 않은 AdTier ID: " + invalidId);
    }

    @Test
    void 모든_AdTier_값에_대해_양방향_변환이_일관된다() {
        // given
        AdTier[] allTiers = AdTier.values();

        for (AdTier tier : allTiers) {
            // when
            Integer id = converter.convertToDatabaseColumn(tier);
            AdTier convertedBack = converter.convertToEntityAttribute(id);

            // then
            assertThat(convertedBack).isEqualTo(tier);
        }
    }

    @Test
    void AdTier_ID_매핑이_올바르다() {
        // when & then
        assertThat(converter.convertToDatabaseColumn(AdTier.PREMIUM)).isEqualTo(1);
        assertThat(converter.convertToDatabaseColumn(AdTier.BASIC)).isEqualTo(2);
        assertThat(converter.convertToDatabaseColumn(AdTier.LITE)).isEqualTo(3);

        assertThat(converter.convertToEntityAttribute(1)).isEqualTo(AdTier.PREMIUM);
        assertThat(converter.convertToEntityAttribute(2)).isEqualTo(AdTier.BASIC);
        assertThat(converter.convertToEntityAttribute(3)).isEqualTo(AdTier.LITE);
    }

    @Test
    void AdTier_가중치가_올바르게_매핑된다() {
        // when
        AdTier premium = converter.convertToEntityAttribute(1);
        AdTier basic = converter.convertToEntityAttribute(2);
        AdTier lite = converter.convertToEntityAttribute(3);

        // then
        assertThat(premium.getWeight()).isEqualTo(4);
        assertThat(basic.getWeight()).isEqualTo(2);
        assertThat(lite.getWeight()).isEqualTo(1);
    }
}