package com.a306.osm.domain.advertisement.converter;

import com.a306.osm.domain.product.entity.AdTier;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class AdTierConverter implements AttributeConverter<AdTier, Integer> {

    @Override
    public Integer convertToDatabaseColumn(final AdTier adTier) {
        if (adTier == null) {
            return null;
        }
        return adTier.getId();
    }

    @Override
    public AdTier convertToEntityAttribute(final Integer id) {
        if (id == null) {
            return null;
        }
        // TODO: 예외 처리 수정하기
        return AdTier.fromId(id)
                .orElseThrow(() -> new IllegalArgumentException("유효하지 않은 AdTier ID: " + id));
    }
}