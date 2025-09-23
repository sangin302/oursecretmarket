package com.a306.osm.domain.auth.jwt;

import com.a306.osm.domain.auth.oauth.OAuth2UserInfo;
import com.a306.osm.global.constants.Messages;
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

    private final Key key;
    private final long validityInMilliseconds;

    public SignUpTokenProvider(
            @Value("${jwt.secret}") final String secretKey,
            @Value("${jwt.access-token-validity-in-seconds}") final long validityInSeconds) {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        this.key = Keys.hmacShaKeyFor(keyBytes);
        this.validityInMilliseconds = validityInSeconds * 1000;
    }

    public String generateToken(final OAuth2UserInfo userInfo) {
        long now = (new Date()).getTime();
        Date validity = new Date(now + this.validityInMilliseconds);

        System.out.println("AAAAAAAAAAAAAAAAA");
        System.out.println(userInfo.getProviderId());
        System.out.println(userInfo.getProvider().name());
        System.out.println(userInfo.getName());
        System.out.println(userInfo.getImageUrl());
        System.out.println(userInfo.getEmail());

        return Jwts.builder()
                .setSubject(userInfo.getEmail()) // 이메일을 주체로 설정
                .claim(Messages.PROVIDER_ID_KEY.message(), userInfo.getProviderId() )
                .claim(Messages.PROVIDER_KEY.message(), userInfo.getProvider().name())
                .claim(Messages.NAME_KEY.message(), userInfo.getName())
                .claim(Messages.IMAGE_URL_KEY.message(), userInfo.getImageUrl())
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
