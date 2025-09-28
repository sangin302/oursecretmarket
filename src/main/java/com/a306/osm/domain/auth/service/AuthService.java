package com.a306.osm.domain.auth.service;

import com.a306.osm.domain.auth.dto.request.SignInRequest;
import com.a306.osm.domain.auth.dto.request.SignUpRequest;
import com.a306.osm.domain.auth.jwt.Jwt;
import org.springframework.security.core.Authentication;

public interface AuthService {

    /**
     * OAuth2 신규 회원 최종 가입 처리
     *
     * @param request 가입 토큰 및 추가 정보
     * @return JWT (Access Token, Refresh Token)
     */
    Jwt completeSignUp(SignUpRequest request);

    /**
     * 사용자 로그인 처리
     *
     * @param request 로그인 요청 DTO (email, password)
     * @return JWT (Access Token, Refresh Token)
     */
    Jwt signIn(SignInRequest request);

    /**
     * Access Token 재발급
     *
     * @param accessToken  만료된 Access Token
     * @param refreshToken 유효한 Refresh Token
     * @return 새로운 JWT (Access Token, Refresh Token)
     */
    Jwt reissueToken(String accessToken, String refreshToken);

    /**
     * 사용자 로그아웃 처리
     *
     * @param authentication 현재 인증된 사용자 정보
     */
    void signOut(Authentication authentication);
}

