package com.a306.osm.domain.auth.oauth.handler;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * OAuth2 로그인 실패 시 동작하는 핸들러 - 에러 로그 출력 - 프론트엔드 에러 페이지로 리다이렉트 (쿼리 파라미터에 error 메시지 포함)
 */
@Slf4j
@Component
public class OAuth2AuthenticationFailureHandler extends SimpleUrlAuthenticationFailureHandler {

    private static final String PREFIX = "[OAuth2AuthenticationFailureHandler]";

    @Value("${oauth2.error-redirect-uri}")
    private String errorRedirectUri;

    @Override
    public void onAuthenticationFailure(final HttpServletRequest request, final HttpServletResponse response,
                                        final AuthenticationException exception) throws IOException {
        log.error("{} OAuth2 authentication failed. reason={}", PREFIX, exception.getMessage());

        // 실패 시 프론트엔드로 리다이렉트할 URL 구성
        String targetUrl = UriComponentsBuilder.fromUriString(errorRedirectUri)
                .queryParam("error", exception.getLocalizedMessage())
                .build().toUriString();

        log.info("{} Redirecting to frontend error page: {}", PREFIX, targetUrl);

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}
