package com.a306.osm.domain.auth.jwt;

import com.a306.osm.domain.auth.oauth.OAuth2UserInfo;
import com.a306.osm.domain.user.entity.Provider;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import java.util.Date;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class SignUpTokenProvider {

    private static final String LOG_PREFIX = "[SignUpTokenProvider]";
    private static final String PROVIDER_ID_KEY = "providerId";
    private static final String PROVIDER_KEY = "provider";
    private static final String NAME_KEY = "name";
    private static final String IMAGE_URL_KEY = "imageUrl";

    private final Key key;
    private final long validityInMilliseconds;

    public SignUpTokenProvider(
        @Value("${jwt.signup-token.secret}") final String secretKey,
        @Value("${jwt.signup-token.validity-in-seconds}") final long validityInSeconds) {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        this.key = Keys.hmacShaKeyFor(keyBytes);
        this.validityInMilliseconds = validityInSeconds * 1000;
    }

    public String generateToken(final OAuth2UserInfo userInfo) {
        long now = (new Date()).getTime();
        Date validity = new Date(now + this.validityInMilliseconds);

        return Jwts.builder()
            .setSubject(userInfo.getEmail()) // 이메일을 주체로 설정
            .claim(PROVIDER_ID_KEY, userInfo.getProviderId())
            .claim(PROVIDER_KEY, userInfo.getProvider().name())
            .claim(NAME_KEY, userInfo.getName())
            .claim(IMAGE_URL_KEY, userInfo.getImageUrl())
            .signWith(key, SignatureAlgorithm.HS512)
            .setExpiration(validity)
            .compact();
    }

    public Claims getClaims(final String token) {
        return Jwts.parserBuilder()
            .setSigningKey(key)
            .build()
            .parseClaimsJws(token)
            .getBody();
    }

    public boolean validateToken(final String token) {
        try {
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
            return true;
        } catch (io.jsonwebtoken.security.SecurityException | MalformedJwtException e) {
            log.info(LOG_PREFIX + "잘못된 JWT 서명입니다.");
        } catch (ExpiredJwtException e) {
            log.info(LOG_PREFIX + "만료된 JWT 토큰입니다.");
        } catch (UnsupportedJwtException e) {
            log.info(LOG_PREFIX + "지원되지 않는 JWT 토큰입니다.");
        } catch (IllegalArgumentException e) {
            log.info(LOG_PREFIX + "JWT 토큰이 잘못되었습니다.");
        }
        return false;
    }
}
