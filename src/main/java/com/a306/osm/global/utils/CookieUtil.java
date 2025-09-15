package com.a306.osm.global.utils;

import com.a306.osm.domain.auth.jwt.JwtProperties;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public final class CookieUtil {

    private final JwtProperties jwtProperties;

    public ResponseCookie createRefreshTokenCookie(String refreshToken) {
        return ResponseCookie.from("refreshToken", refreshToken)
                .httpOnly(true)
                .secure(true)
                .path("/api/auth")
                .maxAge(Duration.ofSeconds(jwtProperties.refreshTokenValidityInSeconds()))
                .sameSite("Lax")
                .build();
    }

    public ResponseCookie expireRefreshTokenCookie() {
        return ResponseCookie.from("refreshToken", "")
                .maxAge(0)
                .path("/api/auth")
                .secure(true)
                .httpOnly(true)
                .sameSite("Lax")
                .build();
    }
}
