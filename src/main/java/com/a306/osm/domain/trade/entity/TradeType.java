package com.a306.osm.domain.trade.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TradeType {
    MANITO("MANITO", "마니또"),
    ITEM("ITEM", "아이템"),
    ADVERTISEMENT("ADVERTISEMENT", "광고"),
    QUIZ("QUIZ", "퀴즈");

    private final String name;
    private final String description;
}
