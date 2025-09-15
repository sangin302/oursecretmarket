package com.a306.osm.domain.user.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

public record UserSummaryResponse(

        @Schema(description = "닉네임", example = "우갸갹")
        String nickname,

        @Schema(description = "누적 쌀", example = "10000")
        @JsonProperty("accumulated_ssal")
        int accumulatedSsal
) {
}
