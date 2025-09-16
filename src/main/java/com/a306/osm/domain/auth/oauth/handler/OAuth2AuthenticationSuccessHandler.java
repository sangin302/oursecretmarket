package com.a306.osm.domain.auth.oauth.handler;

import com.a306.osm.domain.auth.jwt.Jwt;
import com.a306.osm.domain.auth.jwt.JwtTokenProvider;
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
    private final CookieUtil cookieUtil;

    @Value("${oauth2.redirect-uri}")
    private String redirectUri;

    @Override
    public void onAuthenticationSuccess(final HttpServletRequest request, final HttpServletResponse response,
                                        final Authentication authentication) throws IOException {

        log.info("{} OAuth2 authentication success for user: {}", PREFIX, authentication.getName());
        Jwt jwt = jwtTokenProvider.generateJwt(authentication);

        String targetUrl = UriComponentsBuilder.fromUriString(redirectUri)
                .queryParam("accessToken", jwt.getAccessToken())
                .build().toUriString();

        ResponseCookie refreshTokenCookie = cookieUtil.createRefreshTokenCookie(jwt.getRefreshToken());
        response.addHeader("Set-Cookie", refreshTokenCookie.toString());
        log.info("{} Redirecting to frontend: {}", PREFIX, targetUrl);

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}
