package com.a306.osm.domain.notification.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum NotificationType {
    COMMENT("댓글"),
    TRADE("거래"),
    MENTION("멘션"),
    SYSTEM("시스템");

    private final String description;
}
