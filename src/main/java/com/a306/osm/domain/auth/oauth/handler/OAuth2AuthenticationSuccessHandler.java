package com.a306.osm.domain.auth.oauth.handler;

import com.a306.osm.domain.auth.dto.response.SignInResponse;
import com.a306.osm.domain.auth.jwt.Jwt;
import com.a306.osm.domain.auth.jwt.JwtTokenProvider;
import com.a306.osm.domain.auth.mapper.AuthMapper;
import com.a306.osm.domain.auth.repository.AuthRepository;
import com.a306.osm.global.constants.SuccessCode;
import com.a306.osm.global.dto.response.SuccessResponse;
import com.a306.osm.global.utils.CookieUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private static final String PREFIX = "[OAuth2AuthenticationSuccessHandler]";

    private final JwtTokenProvider jwtTokenProvider;
    private final AuthRepository authRepository;
    private final CookieUtil cookieUtil;
    private final AuthMapper authMapper;
    private final ObjectMapper objectMapper;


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

        // 3. Refresh Token 쿠키 생성
        ResponseCookie refreshTokenCookie = cookieUtil.createRefreshTokenCookie(jwt.getRefreshToken());

        // 4. 응답 데이터 생성
        SignInResponse signInResponse = authMapper.toSignInResponse(jwt);
        SuccessResponse<SignInResponse> successResponse = SuccessResponse.of(SuccessCode.SIGN_IN_SUCCESS,
                signInResponse);

        // 5. 응답 설정 및 전송
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_OK);
        response.addHeader("Set-Cookie", refreshTokenCookie.toString());
        response.getWriter().write(objectMapper.writeValueAsString(successResponse));

        log.info("{} OAuth2 로그인 응답 전송 완료: {}", PREFIX, authentication.getName());
    }
}
