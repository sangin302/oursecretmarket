package com.a306.osm.domain.auth.jwt;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.auth.service.CustomUserDetailsService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class JwtTokenProvider {

    private static final String LOG_PREFIX = "[JwtTokenProvider]";
    private static final String AUTHORITIES_KEY = "auth";

    private final Key key;
    private final long accessTokenValidityInMilliseconds;
    private final long refreshTokenValidityInMilliseconds;
    private final CustomUserDetailsService customUserDetailsService;

    public JwtTokenProvider(final JwtProperties jwtProperties,
                            final CustomUserDetailsService customUserDetailsService) {
        byte[] keyBytes = Decoders.BASE64.decode(jwtProperties.secret());
        this.key = Keys.hmacShaKeyFor(keyBytes);
        this.accessTokenValidityInMilliseconds = jwtProperties.accessTokenValidityInSeconds() * 1000;
        this.refreshTokenValidityInMilliseconds = jwtProperties.refreshTokenValidityInSeconds() * 1000;
        this.customUserDetailsService = customUserDetailsService;
    }

        public Jwt generateJwt(final Authentication authentication) {
            String accessToken = generateAccessToken(authentication);
            String refreshToken = generateRefreshToken(authentication);
            return Jwt.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .build();
        }


        // 인증 정보를 기반으로 Access Token 생성
        public String generateAccessToken(final Authentication authentication) {
            String authorities = authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority)
                    .collect(Collectors.joining(","));

            long now = (new Date()).getTime();
            Date validity = new Date(now + this.accessTokenValidityInMilliseconds);

        return Jwts.builder()
                .setSubject(authentication.getName())
                .claim(AUTHORITIES_KEY, authorities)
                .claim("jti", UUID.randomUUID().toString())
                .signWith(key, SignatureAlgorithm.HS512)
                .setExpiration(validity)
                .compact();
    }

        // Refresh Token 생성 (Access Token보다 만료 시간이 길다)
        public String generateRefreshToken(final Authentication authentication) {
            long now = (new Date()).getTime();
            Date validity = new Date(now + this.refreshTokenValidityInMilliseconds);

        return Jwts.builder()
                .setSubject(authentication.getName()) // Access Token 재발급 시 사용자 식별을 위해 필요
                .claim("jti", UUID.randomUUID().toString())
                .signWith(key, SignatureAlgorithm.HS512)
                .setExpiration(validity)
                .compact();
    }

        // JWT 토큰에서 인증 정보 조회
        public Authentication getAuthentication(final String token) {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            Collection<? extends GrantedAuthority> authorities = Arrays.stream(
                            claims.get(AUTHORITIES_KEY, String.class).split(","))
                    .filter(s -> !s.trim().isEmpty())
                    .map(SimpleGrantedAuthority::new)
                    .toList();

        // CustomUserDetails를 사용하여 인증 정보 생성
        String username = claims.getSubject();
        CustomUserDetails principal = (CustomUserDetails) customUserDetailsService.loadUserByUsername(username);
        return new UsernamePasswordAuthenticationToken(principal, token, authorities);
    }

    // 토큰에서 사용자 ID(Subject) 추출
    public String getSubject(final String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    // 만료된 토큰에서 사용자 ID(Subject) 추출
    public String getSubjectFromExpiredToken(final String token) {
        try {
            return getSubject(token);
        } catch (ExpiredJwtException e) {
            return e.getClaims().getSubject();
        }
    }

        // 토큰의 유효성 및 만료일자 확인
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
