package com.a306.osm.domain.auth.oauth.handler;

import com.a306.osm.domain.auth.jwt.SignUpTokenProvider;
import com.a306.osm.domain.auth.oauth.OAuth2UserInfo;
import com.a306.osm.global.exception.NewUserAuthenticationException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

@Slf4j
@Component
public class OAuth2AuthenticationFailureHandler extends SimpleUrlAuthenticationFailureHandler {

    private static final String PREFIX = "[OAuth2AuthenticationFailureHandler]";

    private final SignUpTokenProvider signUpTokenProvider;

    @Value("${oauth2.error-redirect-uri}")
    private String errorRedirectUri;

    @Value("${oauth2.signup-redirect-uri}")
    private String signupRedirectUri;

    public OAuth2AuthenticationFailureHandler(final SignUpTokenProvider signUpTokenProvider) {
        this.signUpTokenProvider = signUpTokenProvider;
    }

    @Override
    public void onAuthenticationFailure(final HttpServletRequest request, final HttpServletResponse response,
                                        final AuthenticationException exception) throws IOException {

        if (exception instanceof NewUserAuthenticationException) {
            handleNewUser(request, response, (NewUserAuthenticationException) exception);
        } else {
            handleGeneralFailure(request, response, exception);
        }
    }

    private void handleNewUser(final HttpServletRequest request, final HttpServletResponse response,
                               final NewUserAuthenticationException exception) throws IOException {
        log.info("{} New user detected. Redirecting to signup page.", PREFIX);

        OAuth2UserInfo oAuth2UserInfo = exception.getOAuth2UserInfo();
        String signupToken = signUpTokenProvider.generateToken(oAuth2UserInfo);

        String targetUrl = UriComponentsBuilder.fromUriString(signupRedirectUri)
            .queryParam("token", signupToken)
            .build().toUriString();

        log.info("{} Redirecting to frontend signup page: {}", PREFIX, targetUrl);
        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }

    private void handleGeneralFailure(final HttpServletRequest request, final HttpServletResponse response,
                                      final AuthenticationException exception) throws IOException {
        log.error("{} OAuth2 authentication failed. reason={}", PREFIX, exception.getMessage());

        String targetUrl = UriComponentsBuilder.fromUriString(errorRedirectUri)
            .queryParam("error", exception.getLocalizedMessage())
            .build().toUriString();

        log.info("{} Redirecting to frontend error page: {}", PREFIX, targetUrl);
        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}
