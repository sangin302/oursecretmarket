package com.a306.osm.domain.auth.controller.impl;

import com.a306.osm.domain.auth.controller.AuthApi;
import com.a306.osm.domain.auth.dto.request.SignInRequest;
import com.a306.osm.domain.auth.dto.request.TokenRefreshRequest;
import com.a306.osm.domain.auth.jwt.Jwt;
import com.a306.osm.domain.auth.mapper.AuthMapper;
import com.a306.osm.domain.auth.service.AuthService;
import com.a306.osm.global.constants.SuccessCode;
import com.a306.osm.global.dto.response.ApiResponseFactory;
import com.a306.osm.global.dto.response.BaseResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController implements AuthApi {

    private final AuthService authService;
    private final AuthMapper authMapper;

    @PostMapping("/sign-in")
    public ResponseEntity<? extends BaseResponse> signIn(@Valid @RequestBody final SignInRequest request) {
        Jwt jwt = authService.signIn(request);
        return ApiResponseFactory.success(SuccessCode.SIGN_IN_SUCCESS, authMapper.toSignInResponse(jwt));
    }

    @PostMapping("/token")
    public ResponseEntity<? extends BaseResponse> reissueToken(@Valid @RequestBody final TokenRefreshRequest request) {
        Jwt newJwt = authService.reissueToken(request.refreshToken());
        return ApiResponseFactory.success(SuccessCode.TOKEN_REFRESHED, authMapper.toTokenRefreshResponse(newJwt));
    }

    @PostMapping("/sign-out")
    public ResponseEntity<? extends BaseResponse> signOut(final Authentication authentication) {
        authService.signOut(authentication);
        return ApiResponseFactory.success(SuccessCode.SIGN_OUT_SUCCESS);
    }
}
