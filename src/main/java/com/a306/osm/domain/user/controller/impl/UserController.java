package com.a306.osm.domain.user.controller.impl;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.user.controller.UserApi;
import com.a306.osm.domain.user.dto.request.EmailValidationRequest;
import com.a306.osm.domain.user.dto.request.NicknameValidationRequest;
import com.a306.osm.domain.user.dto.request.UserSignupRequest;
import com.a306.osm.domain.user.dto.response.SchoolListResponse;
import com.a306.osm.domain.user.dto.response.UserSignupResponse;
import com.a306.osm.domain.user.dto.response.UserSummaryResponse;
import com.a306.osm.domain.user.service.UserService;
import com.a306.osm.global.constants.SuccessCode;
import com.a306.osm.global.dto.response.ApiResponseFactory;
import com.a306.osm.global.dto.response.BaseResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController implements UserApi {

    private final UserService userService;

    @PostMapping
    @Override
    public ResponseEntity<? extends BaseResponse> signup(@Valid @RequestBody UserSignupRequest request) {
        UserSignupResponse response = userService.signup(request);
        return ApiResponseFactory.success(SuccessCode.USER_SIGNUP, response);
    }

    @PostMapping("/emails")
    @Override
    public ResponseEntity<? extends BaseResponse> validateEmail(
            @Valid @RequestBody EmailValidationRequest request) {
        userService.validateDuplicateEmail(request);
        return ApiResponseFactory.success(SuccessCode.EMAIL_AVAILABLE);
    }

    @PostMapping("/nicknames")
    @Override
    public ResponseEntity<? extends BaseResponse> validateNickname(
            @Valid @RequestBody NicknameValidationRequest request) {
        userService.validateDuplicateNickname(request);
        return ApiResponseFactory.success(SuccessCode.NICKNAME_AVAILABLE);
    }

    @GetMapping("/schools")
    @Override
    public ResponseEntity<? extends BaseResponse> searchSchools(@RequestParam("name") final String schoolName) {
        SchoolListResponse response = userService.searchSchools(schoolName);
        return ApiResponseFactory.success(SuccessCode.SCHOOL_SEARCH_SUCCESS, response);
    }

    @GetMapping("/me/summary")
    @Override
    public ResponseEntity<? extends BaseResponse> getUserSummary(@AuthenticationPrincipal CustomUserDetails userDetails) {
        UserSummaryResponse response = userService.getUserSummary(userDetails);
        return ApiResponseFactory.success(SuccessCode.USERS_SUMMARY_SUCCESS, response);
    }

    /***   // Todo: 추후 CDN 변경
     *     @PostMapping("/profile-image/upload-url")
     *     @Override
     *     public ResponseEntity<? extends BaseResponse> getProfileImageUploadUrl(
     *             @Valid @RequestBody final ProfileImageUploadUrlRequest request) {
     *         ProfileImageUploadUrlResponse response = userService.getProfileImageUploadUrl(request);
     *         return ApiResponseFactory.success(SuccessCode.PROFILE_IMAGE_UPLOAD_READY, response);
     *     }
     */
}
