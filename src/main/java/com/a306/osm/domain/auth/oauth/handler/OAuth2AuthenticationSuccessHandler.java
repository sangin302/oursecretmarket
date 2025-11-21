package com.a306.osm.domain.auth.oauth.handler;

import com.a306.osm.domain.auth.jwt.Jwt;
import com.a306.osm.domain.auth.jwt.JwtTokenProvider;
import com.a306.osm.domain.auth.repository.AuthRepository;
import com.a306.osm.global.utils.CookieUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private static final String PREFIX = "[OAuth2AuthenticationSuccessHandler]";

    private final JwtTokenProvider jwtTokenProvider;
    private final AuthRepository authRepository;
    private final CookieUtil cookieUtil;

    @Value("${oauth2.success-redirect-uri}")
    private String successRedirectUri;


    @Override
    public void onAuthenticationSuccess(final HttpServletRequest request, final HttpServletResponse response,
                                        final Authentication authentication) throws IOException {

        log.info("{} OAuth2 authentication success for user: {}", PREFIX, authentication.getName());

        // 1. JWT 생성
        Jwt jwt = jwtTokenProvider.generateJwt(authentication);
        log.debug(PREFIX + "JWT 생성 완료: {}", authentication.getName());

        // 2. Refresh Token 저장
        authRepository.saveRefreshToken(authentication.getName(), jwt.getRefreshToken());
        log.debug(PREFIX + "Refresh Token 저장 완료: {}", authentication.getName());

        // 3. Refresh Token 쿠키 생성 및 응답 헤더에 추가
        ResponseCookie refreshTokenCookie = cookieUtil.createRefreshTokenCookie(jwt.getRefreshToken());
        response.addHeader("Set-Cookie", refreshTokenCookie.toString());

        // 4. 리디렉션 URL 생성 (AccessToken 포함)
        String targetUrl = UriComponentsBuilder.fromUriString(successRedirectUri)
            .queryParam("accessToken", jwt.getAccessToken())
            .build().toUriString();

        // 5. 리디렉션
        getRedirectStrategy().sendRedirect(request, response, targetUrl);

        log.info("{} Redirecting to frontend with access token: {}", PREFIX, targetUrl);
    }
}
