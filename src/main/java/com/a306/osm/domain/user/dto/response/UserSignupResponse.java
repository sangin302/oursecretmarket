package com.a306.osm.domain.user.dto.response;

import com.a306.osm.global.annotation.ExcludeFromLogging;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

public record UserSignupResponse(
        @ExcludeFromLogging
        @Schema(description = "생성된 사용자의 고유 식별자(UUID)", example = "a1b2c3d4-e5f6-7890-1234-567890abcdef")
        UUID userUuid
) {
}
