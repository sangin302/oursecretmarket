package com.a306.osm.domain.trade.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TradeType {
    MANITO("마니또"),
    ITEM("아이템"),
    ADVERTISEMENT("광고"),
    QUIZ("퀴즈");

    private final String description;
}