package com.a306.osm.domain.trade.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TradeType {
    MANITO("MANITO"),
    ITEM("ITEM"),
    ADVERTISEMENT("ADVERTISEMENT"),
    QUIZ("QUIZ");

    private final String description;
}
