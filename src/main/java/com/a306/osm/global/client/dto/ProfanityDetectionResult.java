package com.a306.osm.global.client.dto;

public record ProfanityDetectionResult(
        boolean isProfane,
        String profaneReason,
        String profaneCategory
) {
}
