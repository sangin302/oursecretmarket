package com.a306.osm.domain.auth.controller;

import com.a306.osm.domain.auth.dto.request.SignInRequest;
import com.a306.osm.domain.auth.dto.request.TokenRefreshRequest;
import com.a306.osm.domain.auth.dto.response.SignInResponse;
import com.a306.osm.domain.auth.dto.response.TokenRefreshResponse;
import com.a306.osm.global.config.swagger.annotation.ApiInternalServerError;
import com.a306.osm.global.config.swagger.annotation.ApiUnauthorizedError;
import com.a306.osm.global.dto.response.BaseResponse;
import com.a306.osm.global.dto.response.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.RequestBody;

@Tag(name = "Auth API", description = "사용자 인증 관련 API")
public interface AuthApi {

    @Operation(
            summary = "사용자 로그인",
            description = "이메일과 비밀번호를 사용하여 로그인하고, 성공 시 Access/Refresh 토큰을 발급합니다.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "로그인 성공", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = SignInResponse.class),
                            examples = @ExampleObject(name = "SignInSuccess", summary = "로그인 성공 예시", value = """
                                    {
                                      "code": "SIGN_IN_SUCCESS",
                                      "message": "로그인에 성공했습니다.",
                                      "status": 200,
                                      "data": {
                                        "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
                                        "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
                                      },
                                      "timestamp": "2025-09-07T13:12:00Z"
                                    }
                                    """
                            ))),
                    @ApiResponse(responseCode = "400", description = "입력값 유효성 검증 실패", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "SignInValidationFail", summary = "로그인 유효성 검증 실패 예시", value = """
                                    {
                                      "code": "VALIDATION_FAILED",
                                      "message": "입력값이 유효하지 않습니다.",
                                      "status": 400,
                                      "timestamp": "2025-09-07T13:12:00Z",
                                      "data": {
                                        "path": "/api/auth/sign-in",
                                        "errors": [
                                          {
                                            "field": "password",
                                            "code": "PASSWORD_REQUIRED",
                                            "reason": "비밀번호는 필수 입력입니다.",
                                            "rejectedValue": ""
                                          }
                                        ]
                                      }
                                    }
                                    """
                            ))),
                    @ApiResponse(responseCode = "401", description = "인증 실패 (이메일 또는 비밀번호 불일치)", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "SignInAuthFail", summary = "로그인 인증 실패 예시", value = """
                                    {
                                      "code": "INVALID_CREDENTIALS",
                                      "message": "이메일 또는 비밀번호가 일치하지 않습니다.",
                                      "status": 401,
                                      "timestamp": "2025-09-07T13:12:00Z"
                                    }
                                    """
                            )))
            }
    )
    @ApiInternalServerError
    ResponseEntity<? extends BaseResponse> signIn(@Valid @RequestBody SignInRequest request);

    @Operation(
            summary = "토큰 재발급",
            description = "유효한 Refresh Token을 사용하여 새로운 Access Token과 Refresh Token을 발급받습니다.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "토큰 재발급 성공", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = TokenRefreshResponse.class),
                            examples = @ExampleObject(name = "TokenRefreshSuccess", summary = "토큰 재발급 성공 예시", value = """
                                    {
                                      "code": "TOKEN_REFRESHED",
                                      "message": "토큰이 갱신되었습니다.",
                                      "status": 200,
                                      "data": {
                                        "accessToken": "eyNewAccessToken...",
                                        "refreshToken": "eyNewRefreshToken..."
                                      },
                                      "timestamp": "2025-09-07T13:12:00Z"
                                    }
                                    """
                            ))),
                    @ApiResponse(responseCode = "401", description = "유효하지 않거나 만료된 리프레시 토큰", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "TokenRefreshFail", summary = "토큰 재발급 실패 예시", value = """
                                    {
                                      "code": "REFRESH_TOKEN_INVALID",
                                      "message": "유효하지 않거나 만료된 리프레시 토큰입니다.",
                                      "status": 401,
                                      "timestamp": "2025-09-07T13:12:00Z"
                                    }
                                    """
                            )))
            }
    )
    @ApiInternalServerError
    ResponseEntity<? extends BaseResponse> reissueToken(@Valid @RequestBody TokenRefreshRequest request);

    @Operation(
            summary = "로그아웃",
            description = "서버에 저장된 Refresh Token을 무효화하여 현재 세션을 종료시킵니다. Authorization 헤더에 Access Token이 필요합니다.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "로그아웃 성공", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = BaseResponse.class),
                            examples = @ExampleObject(name = "SignOutSuccess", summary = "로그아웃 성공 예시", value = """
                                    {
                                      "code": "SIGN_OUT_SUCCESS",
                                      "message": "로그아웃이 완료되었습니다.",
                                      "status": 200,
                                      "timestamp": "2025-09-07T13:12:00Z"
                                    }
                                    """
                            )))
            }
    )
    @ApiUnauthorizedError
    @ApiInternalServerError
    ResponseEntity<? extends BaseResponse> signOut(Authentication authentication);
}
