package com.a306.osm.domain.auth.controller;

import com.a306.osm.domain.auth.dto.request.SignInRequest;
import com.a306.osm.domain.auth.dto.request.TokenRefreshRequest;
import com.a306.osm.global.dto.response.BaseResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.RequestBody;

public interface AuthApi {

    /**
     * 사용자 로그인
     */
    ResponseEntity<? extends BaseResponse> signIn(@Valid @RequestBody SignInRequest request);

    /**
     * 토큰 재발급
     */
    ResponseEntity<? extends BaseResponse> reissueToken(@Valid @RequestBody TokenRefreshRequest request);

    /**
     * 로그아웃
     */
    ResponseEntity<? extends BaseResponse> signOut(Authentication authentication);
}
