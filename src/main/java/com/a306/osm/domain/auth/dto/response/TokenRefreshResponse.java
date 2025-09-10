package com.a306.osm.domain.auth.dto.response;

import com.a306.osm.global.annotation.Sensitive;

public record TokenRefreshResponse(

        @Sensitive
        String accessToken,

        @Sensitive
        String refreshToken
) {
}
