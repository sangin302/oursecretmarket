package com.a306.osm.domain.user.controller;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.user.dto.request.EmailValidationRequest;
import com.a306.osm.domain.user.dto.request.NicknameValidationRequest;
import com.a306.osm.domain.user.dto.request.UserSignupRequest;
import com.a306.osm.domain.user.dto.response.SchoolListResponse;
import com.a306.osm.domain.user.dto.response.UserSignupResponse;
import com.a306.osm.global.config.swagger.annotation.ApiInternalServerError;
import com.a306.osm.global.config.swagger.annotation.ApiUnauthorizedError;
import com.a306.osm.global.dto.response.BaseResponse;
import com.a306.osm.global.dto.response.ErrorResponse;
import com.a306.osm.global.dto.response.SuccessResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@ApiInternalServerError
@Tag(name = "User API", description = "사용자 관련 API")
public interface UserApi {

    @Operation(
            summary = "회원가입",
            description = "사용자 정보를 받아 회원가입을 처리합니다.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "회원가입 성공", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserSignupResponse.class),
                            examples = @ExampleObject(name = "SignupSuccess", summary = "회원가입 성공 예시", value = """
                                    {
                                      "code": "USER_SIGNUP",
                                      "message": "회원가입이 완료되었습니다.",
                                      "status": 201,
                                      "data": {
                                        "userUuid": "a1b2c3d4-e5f6-7890-1234-567890abcdef"
                                      },
                                      "timestamp": "2025-09-07T12:30:00Z"
                                    }
                                    """
                            ))),
                    @ApiResponse(responseCode = "400", description = "입력값 유효성 검증 실패", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "SignupValidationFail", summary = "회원가입 유효성 검증 실패 예시", value = """
                                    {
                                      "code": "VALIDATION_FAILED",
                                      "message": "입력값이 유효하지 않습니다.",
                                      "status": 400,
                                      "timestamp": "2025-09-07T12:31:00Z",
                                      "data": {
                                        "path": "/api/users",
                                        "errors": [
                                          {
                                            "field": "passwordConfirm",
                                            "code": "PASSWORD_CONFIRMATION_MISMATCH",
                                            "reason": "비밀번호가 일치하지 않습니다.",
                                            "rejectedValue": "Abcdefg2!"
                                          },
                                          {
                                            "field": "grade",
                                            "code": "GRADE_OUT_OF_RANGE",
                                            "reason": "학년은 1~3 사이여야 합니다.",
                                            "rejectedValue": 5
                                          }
                                        ]
                                      }
                                    }
                                    """
                            )))
            }
    )
    ResponseEntity<? extends BaseResponse> signup(@Valid @RequestBody UserSignupRequest request);

    @Operation(
            summary = "이메일 중복 검사",
            description = "입력된 이메일의 중복 여부를 검사합니다.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "사용 가능한 이메일", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = SuccessResponse.class),
                            examples = @ExampleObject(name = "EmailAvailable", summary = "사용 가능한 이메일 예시", value = """
                                    {
                                      "code": "EMAIL_AVAILABLE",
                                      "message": "사용 가능한 이메일입니다.",
                                      "status": 200,
                                      "timestamp": "2025-09-07T12:00:00Z"
                                    }
                                    """
                            ))),
                    @ApiResponse(responseCode = "400", description = "유효성 실패", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "EmailValidationFail", summary = "이메일 유효성 검증 실패 예시", value = """
                                    {
                                      "code": "VALIDATION_FAILED",
                                      "message": "입력값이 유효하지 않습니다.",
                                      "status": 400,
                                      "timestamp": "2025-09-07T12:00:00Z",
                                      "data": {
                                        "path": "/api/users/validation/email",
                                        "errors": [
                                          {
                                            "field": "email",
                                            "code": "EMAIL_INVALID_FORMAT",
                                            "reason": "이메일 형식이 올바르지 않습니다.",
                                            "rejectedValue": "osm@"
                                          }
                                        ]
                                      }
                                    }
                                    """
                            ))),
                    @ApiResponse(responseCode = "409", description = "이미 사용 중인 이메일", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "EmailDuplicated", summary = "이메일 중복 예시", value = """
                                    {
                                      "code": "EMAIL_DUPLICATED",
                                      "message": "이미 사용 중인 이메일입니다.",
                                      "status": 409,
                                      "timestamp": "2025-09-07T12:00:00Z"
                                    }
                                    """
                            )))
            }
    )
    ResponseEntity<? extends BaseResponse> validateEmail(@Valid @RequestBody EmailValidationRequest request);

    @Operation(
            summary = "닉네임 중복 검사",
            description = "입력된 닉네임의 중복 여부를 검사합니다.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "사용 가능한 닉네임", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = SuccessResponse.class),
                            examples = @ExampleObject(name = "NicknameAvailable", summary = "사용 가능한 닉네임 예시", value = """
                                    {
                                      "code": "NICKNAME_AVAILABLE",
                                      "message": "사용 가능한 닉네임입니다.",
                                      "status": 200,
                                      "timestamp": "2025-09-07T12:00:00Z"
                                    }
                                    """
                            ))),
                    @ApiResponse(responseCode = "400", description = "유효성 실패", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "NicknameValidationFail", summary = "닉네임 유효성 검증 실패 예시", value = """
                                    {
                                      "code": "VALIDATION_FAILED",
                                      "message": "입력값이 유효하지 않습니다.",
                                      "status": 400,
                                      "timestamp": "2025-09-07T12:00:00Z",
                                      "data": {
                                        "path": "/api/users/validation/nickname",
                                        "errors": [
                                          {
                                            "field": "nickname",
                                            "code": "NICKNAME_INVALID_FORMAT",
                                            "reason": "한글 또는 영문자가 포함되어야 하며, 특수문자와 공백은 사용할 수 없습니다.",
                                            "rejectedValue": "홍길동!"
                                          }
                                        ]
                                      }
                                    }
                                    """
                            ))),
                    @ApiResponse(responseCode = "409", description = "이미 사용 중인 닉네임", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "NicknameDuplicated", summary = "닉네임 중복 예시", value = """
                                    {
                                      "code": "NICKNAME_DUPLICATED",
                                      "message": "이미 사용 중인 닉네임입니다.",
                                      "status": 409,
                                      "timestamp": "2025-09-07T12:00:00Z"
                                    }
                                    """
                            )))
            }
    )
    ResponseEntity<? extends BaseResponse> validateNickname(@Valid @RequestBody NicknameValidationRequest request);

    @Operation(
            summary = "학교 검색",
            description = "키워드를 포함하는 학교 목록을 검색합니다.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "학교 검색 성공", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = SchoolListResponse.class),
                            examples = @ExampleObject(name = "SchoolSearchSuccess", summary = "학교 검색 성공 예시", value = """
                                      {
                                        "code": "SCHOOL_SEARCH_SUCCESS",
                                        "message": "검색된 학교 목록입니다.",
                                        "status": 200,
                                        "timestamp": "2025-09-07T12:20:00Z",
                                        "data": {
                                          "items": [
                                            {
                                              "schoolId": 511,
                                              "name": "영일고등학교",
                                              "city": "서울특별시",
                                              "level": "HIGH"
                                            },
                                            {
                                              "schoolId": 2717,
                                              "name": "영일중학교",
                                              "city": "경기도",
                                              "level": "MIDDLE"
                                            },
                                            {
                                              "schoolId": 4937,
                                              "name": "영일고등학교",
                                              "city": "경상북도",
                                              "level": "HIGH"
                                            },
                                            {
                                              "schoolId": 4938,
                                              "name": "영일중학교",
                                              "city": "경상북도",
                                              "level": "MIDDLE"
                                            }
                                          ]
                                        }
                                      }
                                    """
                            ))),
                    @ApiResponse(responseCode = "400", description = "유효성 실패", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "SchoolSearchFail", summary = "학교 검색 유효성 검증 실패 예시", value = """
                                    {
                                      "code": "VALIDATION_FAILED",
                                      "message": "입력값이 유효하지 않습니다.",
                                      "status": 400,
                                      "timestamp": "2025-09-07T12:30:00Z",
                                      "data": {
                                        "path": "/api/users/schools",
                                        "errors": [
                                          {
                                            "field": "schoolName",
                                            "code": "SIZE_INVALID",
                                            "reason": "검색어는 최소 2자 이상 입력해야 합니다.",
                                            "rejectedValue": "영"
                                          }
                                        ]
                                      }
                                    }
                                    """
                            )))
            }
    )
    ResponseEntity<? extends BaseResponse> searchSchools(@RequestParam("name") String schoolName);

    @Operation(
            summary = "내 정보 요약 조회",
            description = "로그인된 사용자의 닉네임과 누적 쌀 포인트를 조회합니다.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "회원 정보 요약 조회 성공", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = SuccessResponse.class),
                            examples = @ExampleObject(name = "UserSummarySuccess", summary = "회원 정보 요약 조회 성공 예시", value = """
                                    {
                                      "code": "USERS_SUMMARY_SUCCESS",
                                      "message": "회원 정보 요약 조회가 완료되었습니다.",
                                      "status": 200,
                                      "data": {
                                        "userId": 2,
                                        "name": "김건학",
                                        "email": "gonagi@example.com",
                                        "nickname": "gonagi",
                                        "grade": 3,
                                        "className": "10",
                                        "imageUrl": "https://cdn.yourdomain.com/profile.jpg",
                                        "ssal": 0,
                                        "accumulatedSsal": 0,
                                        "accumulatedTax": 0,
                                        "quizStreak": 0,
                                        "taxBracketName": "소득세구간1",
                                        "schoolName": "가락고등학교",
                                        "schoolCity": "서울특별시",
                                        "schoolStudentsNum": 0,
                                        "schoolTotalTax": 132300
                                      },
                                      "timestamp": "2025-09-25T15:47:00.481Z"
                                    }
                                    """
                            )))
            }
    )
    @ApiUnauthorizedError
    ResponseEntity<? extends BaseResponse> getUserSummary(@AuthenticationPrincipal CustomUserDetails userDetails);

    /***   // Todo: 추후 CDN 변경
     *     @Operation(summary = "프로필 이미지 업로드 URL 생성",
     *             description = "S3에 프로필 이미지를 업로드하기 위한 Presigned URL을 생성합니다.",
     *             responses = {
     *                     @ApiResponse(responseCode = "200", description = "URL 생성 성공", content = @Content(mediaType = "application/json",
     *                             schema = @Schema(implementation = ProfileImageUploadUrlResponse.class)))
     *             }
     *     )
     *
     *     ResponseEntity<? extends BaseResponse> getProfileImageUploadUrl(
     *             @Valid @RequestBody ProfileImageUploadUrlRequest request);
     */
}
