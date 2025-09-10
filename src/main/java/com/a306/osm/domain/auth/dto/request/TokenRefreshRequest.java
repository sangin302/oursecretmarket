package com.a306.osm.domain.auth.dto.request;

import com.a306.osm.global.annotation.Sensitive;
import jakarta.validation.constraints.NotBlank;

public record TokenRefreshRequest(

        @Sensitive
        @NotBlank(message = "리프레시 토큰은 필수 입력입니다.")
        String refreshToken
) {
}
