package com.a306.osm.domain.user.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record UserSignupResponse(
    @Schema(description = "생성된 사용자 ID", example = "123")
    Long userId
) {
}
