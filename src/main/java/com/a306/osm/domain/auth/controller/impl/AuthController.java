package com.a306.osm.domain.auth.controller.impl;

import com.a306.osm.domain.auth.controller.AuthApi;
import com.a306.osm.domain.auth.dto.request.SignInRequest;
import com.a306.osm.domain.auth.dto.request.SignUpRequest;
import com.a306.osm.domain.auth.dto.response.SignInResponse;
import com.a306.osm.domain.auth.dto.response.TokenRefreshResponse;
import com.a306.osm.domain.auth.jwt.Jwt;
import com.a306.osm.domain.auth.mapper.AuthMapper;
import com.a306.osm.domain.auth.service.AuthService;
import com.a306.osm.global.annotation.Sensitive;
import com.a306.osm.global.constants.SuccessCode;
import com.a306.osm.global.dto.response.ApiResponseFactory;
import com.a306.osm.global.dto.response.BaseResponse;
import com.a306.osm.global.utils.CookieUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController implements AuthApi {

    private final AuthService authService;
    private final AuthMapper authMapper;
    private final CookieUtil cookieUtil;

    @PostMapping("/sign-up")
    @Override
    public ResponseEntity<? extends BaseResponse> signUp(@Valid @RequestBody final SignUpRequest request) {
        Jwt jwt = authService.completeSignUp(request);
        ResponseCookie cookie = cookieUtil.createRefreshTokenCookie(jwt.getRefreshToken());
        SignInResponse data = authMapper.toSignInResponse(jwt);
        return ApiResponseFactory.success(SuccessCode.USER_SIGNUP, data, cookie);
    }

    /**
     * 사용자 로그인을 처리합니다.
     *
     * @param request 이메일, 비밀번호를 담은 로그인 요청 DTO
     * @return Access Token을 Body에, Refresh Token을 HttpOnly 쿠키에 담아 반환합니다.
     */
    @PostMapping("/sign-in")
    public ResponseEntity<? extends BaseResponse> signIn(@Valid @RequestBody final SignInRequest request) {
        // 1. 서비스 레이어 호출하여 로그인 처리 및 JWT 발급
        Jwt jwt = authService.signIn(request);
        // 2. Refresh Token으로 쿠키 생성
        ResponseCookie cookie = cookieUtil.createRefreshTokenCookie(jwt.getRefreshToken());
        // 3. 응답 DTO 매핑
        SignInResponse data = authMapper.toSignInResponse(jwt);
        // 4. 쿠키를 포함한 성공 응답 반환
        return ApiResponseFactory.success(SuccessCode.SIGN_IN_SUCCESS, data, cookie);
    }

    /**
     * Access Token을 재발급합니다.
     *
     * @param authHeader   Authorization 헤더에 담긴 만료된 Access Token
     * @param refreshToken @CookieValue를 통해 쿠키에서 추출한 Refresh Token
     * @return 새로운 Access Token을 Body에, 갱신된 Refresh Token을 HttpOnly 쿠키에 담아 반환합니다.
     */
    @PostMapping("/token")
    public ResponseEntity<? extends BaseResponse> reissueToken(
            @Sensitive @RequestHeader("Authorization") final String authHeader,
            @Sensitive @CookieValue("refreshToken") final String refreshToken) {

        // 1. "Bearer " 접두사 제거
        String accessToken = authHeader.substring(7);

        // 2. 서비스 레이어 호출하여 토큰 재발급
        Jwt newJwt = authService.reissueToken(accessToken, refreshToken);
        // 3. 갱신된 Refresh Token으로 쿠키 생성
        ResponseCookie cookie = cookieUtil.createRefreshTokenCookie(newJwt.getRefreshToken());
        // 4. 응답 DTO 매핑
        TokenRefreshResponse data = authMapper.toTokenRefreshResponse(newJwt);
        // 5. 갱신된 쿠키를 포함한 성공 응답 반환
        return ApiResponseFactory.success(SuccessCode.TOKEN_REFRESHED, data, cookie);
    }

    /**
     * 사용자 로그아웃을 처리합니다.
     *
     * @param authentication 현재 인증된 사용자 정보
     * @return Refresh Token 쿠키를 만료시키는 응답을 반환합니다.
     */
    @PostMapping("/sign-out")
    public ResponseEntity<? extends BaseResponse> signOut(final Authentication authentication) {
        // 1. 서비스 레이어 호출하여 Redis의 Refresh Token 삭제
        authService.signOut(authentication);
        // 2. 클라이언트의 쿠키를 만료시키는 쿠키 생성
        ResponseCookie cookie = cookieUtil.expireRefreshTokenCookie();
        // 3. 만료 쿠키를 포함한 성공 응답 반환
        return ApiResponseFactory.success(SuccessCode.SIGN_OUT_SUCCESS, cookie);
    }
}
