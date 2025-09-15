package com.a306.osm.domain.user.service;

import com.a306.osm.domain.user.dto.request.EmailValidationRequest;
import com.a306.osm.domain.user.dto.request.NicknameValidationRequest;
import com.a306.osm.domain.user.dto.request.ProfileImageUploadUrlRequest;
import com.a306.osm.domain.user.dto.request.UserSignupRequest;
import com.a306.osm.domain.user.dto.response.ProfileImageUploadUrlResponse;
import com.a306.osm.domain.user.dto.response.SchoolListResponse;
import com.a306.osm.domain.user.dto.response.UserSignupResponse;
import com.a306.osm.domain.user.dto.response.UserSummaryResponse;
import org.springframework.security.core.Authentication;

public interface UserService {

    /**
     * 프로필 이미지 업로드를 위한 Presigned URL을 생성합니다.
     *
     * @param request Presigned URL 생성 요청 DTO
     * @return 생성된 Presigned URL과 파일 URL이 담긴 응답 DTO
     */
    ProfileImageUploadUrlResponse getProfileImageUploadUrl(ProfileImageUploadUrlRequest request);

    /**
     * 이메일 중복을 검증합니다.
     *
     * @param request 이메일 검증 요청 DTO
     */
    void validateDuplicateEmail(EmailValidationRequest request);

    /**
     * 닉네임 중복을 검증합니다.
     *
     * @param request 닉네임 검증 요청 DTO
     */
    void validateDuplicateNickname(NicknameValidationRequest request);

    /**
     * 학교 이름을 검색합니다.
     *
     * @param schoolName 검색할 학교 이름
     * @return 검색된 학교 목록 응답 DTO
     */
    SchoolListResponse searchSchools(String schoolName);

    /**
     * 회원가입을 처리합니다.
     *
     * @param request 회원가입 요청 DTO
     * @return 생성된 사용자의 UUID가 담긴 응답 DTO
     */
    UserSignupResponse signup(UserSignupRequest request);

    /**
     * 로그인된 사용자의 정보 요약을 조회합니다.
     *
     * @param authentication 인증 정보
     * @return 사용자의 닉네임과 누적 쌀이 담긴 응답 DTO
     */
    UserSummaryResponse getUserSummary(Authentication authentication);
}
