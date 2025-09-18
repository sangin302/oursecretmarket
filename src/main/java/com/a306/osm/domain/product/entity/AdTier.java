package com.a306.osm.domain.product.entity;

import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AdTier {
    PREMIUM(1, 200_000),
    BASIC(2, 140_000),
    LITE(3, 100_000);

    private final int id;
    private final int requiredSsal;

    public static Optional<AdTier> fromId(final Integer id) {
        if (Objects.isNull(id)) {
            return Optional.empty();
        }
        return Arrays.stream(values())
                .filter(tier -> tier.id == id)
                .findFirst();
    }
}
