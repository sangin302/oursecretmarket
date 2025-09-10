package com.a306.osm.domain.auth.jwt;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * JWT 관련 설정값을 application.yml에서 매핑하는 record
 */
@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(
        String secret,
        long accessTokenValidityInSeconds,
        long refreshTokenValidityInSeconds
) {
}
