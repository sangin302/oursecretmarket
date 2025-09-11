package com.a306.osm.domain.auth.dto.request;

import com.a306.osm.global.annotation.Sensitive;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record TokenRefreshRequest(

        @Schema(description = "토큰 재발급을 위한 리프레시 토큰", example = "eyJhbGciOiJIUzUxMiJ9")
        @Sensitive
        @NotBlank(message = "리프레시 토큰은 필수 입력입니다.")
        String refreshToken
) {
}
