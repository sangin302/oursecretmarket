package com.a306.osm.domain.user.service.impl;

import com.a306.osm.domain.school.entity.School;
import com.a306.osm.domain.school.mapper.SchoolMapper;
import com.a306.osm.domain.school.repository.SchoolRepository;
import com.a306.osm.domain.user.dto.request.EmailValidationRequest;
import com.a306.osm.domain.user.dto.request.NicknameValidationRequest;
import com.a306.osm.domain.user.dto.request.ProfileImageUploadUrlRequest;
import com.a306.osm.domain.user.dto.request.UserSignupRequest;
import com.a306.osm.domain.user.dto.response.ProfileImageUploadUrlResponse;
import com.a306.osm.domain.user.dto.response.SchoolListResponse;
import com.a306.osm.domain.user.dto.response.UserSignupResponse;
import com.a306.osm.domain.user.dto.response.UserSummaryResponse;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.domain.user.mapper.UserMapper;
import com.a306.osm.domain.user.repository.UserRepository;
import com.a306.osm.domain.user.service.UserService;
import com.a306.osm.domain.user.validator.UserValidator;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class UserServiceImpl implements UserService {

    private static final String LOG_PREFIX = "[UserService] ";

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final UserValidator userValidator;
    private final PasswordEncoder passwordEncoder;
    private final SchoolRepository schoolRepository;
    private final SchoolMapper schoolMapper;

    @Override
    @Transactional
    public UserSignupResponse signup(final UserSignupRequest request) {
        log.info(LOG_PREFIX + "사용자 회원가입 시도: {}", request.email());

        // 1. 유효성 검증 (비밀번호 확인, 중복 검사)
        userValidator.validatePasswordConfirmation(request.password(), request.passwordConfirm());
        userValidator.validateDuplicateEmail(request.email());
        userValidator.validateDuplicateNickname(request.nickname());
        log.debug(LOG_PREFIX + "회원가입 유효성 검증 통과: {}", request.email());

        // 2. 학교 ID 조회
        // Todo: School 구현 후 적용 예정
//        School school = schoolRepository.findByName(request.schoolName())
//                .orElseThrow(() -> {
//                    log.warn(LOG_PREFIX + "존재하지 않는 학교: {}", request.schoolName());
//                    return new BusinessException(ErrorCode.SCHOOL_NAME_INVALID);
//                });
//        log.debug(LOG_PREFIX + "학교 정보 조회 완료: {}", school.getName());
        int schoolId = 1; // 임시 학교 ID

        // 3. 비밀번호 암호화
        String encodedPassword = passwordEncoder.encode(request.password());
        log.debug(LOG_PREFIX + "비밀번호 암호화 완료");

        // 4. User 엔티티 생성 및 저장
        // Todo: School 구현 후 적용 예정
        User user = userMapper.fromSignupRequest(request, schoolId, encodedPassword);
        User savedUser = userRepository.save(user);
        log.debug(LOG_PREFIX + "사용자 정보 저장 완료: {}", savedUser.getUuid());

        // 5. 응답 DTO 매핑 및 반환
        log.info(LOG_PREFIX + "회원가입 성공: {}", savedUser.getUuid());
        return userMapper.toUserSignupResponse(savedUser);
    }

    @Override
    public void validateDuplicateEmail(final EmailValidationRequest request) {
        log.info(LOG_PREFIX + "이메일 중복 검증 시도: {}", request.email());
        userValidator.validateDuplicateEmail(request.email());
        log.info(LOG_PREFIX + "이메일 사용 가능: {}", request.email());
    }

    @Override
    public void validateDuplicateNickname(final NicknameValidationRequest request) {
        log.info(LOG_PREFIX + "닉네임 중복 검증 시도: {}", request.nickname());
        userValidator.validateDuplicateNickname(request.nickname());
        log.info(LOG_PREFIX + "닉네임 사용 가능: {}", request.nickname());
    }

    @Override
    public SchoolListResponse searchSchools(final String schoolName) {
        log.info(LOG_PREFIX + "학교 검색 시도: {}", schoolName);
        List<School> schools = schoolRepository.findByNameContaining(schoolName);
        log.info(LOG_PREFIX + "학교 검색 완료: {}건 조회", schools.size());
        return new SchoolListResponse(schoolMapper.toSchoolResponseList(schools));
    }

    @Override
    public ProfileImageUploadUrlResponse getProfileImageUploadUrl(final ProfileImageUploadUrlRequest request) {
        log.info(LOG_PREFIX + "프로필 이미지 업로드 URL 요청: {}", request.fileName());
        // TODO: S3 Presigned URL 생성 로직 구현 (현재는 더미 데이터)
        // 실제 구현에서는 S3 클라이언트 등을 사용하여 Presigned URL을 생성하고 반환해야 합니다.
        ProfileImageUploadUrlResponse response = new ProfileImageUploadUrlResponse(
                "https://dummy-upload-url.s3.amazonaws.com/" + request.fileName(),
                "https://cdn.dummy-domain.com/" + request.fileName()
        );
        log.info(LOG_PREFIX + "프로필 이미지 업로드 URL 생성 완료");
        return response;
    }

    @Override
    public UserSummaryResponse getUserSummary(Authentication authentication) {
        String email = authentication.getName();
        log.info(LOG_PREFIX + "사용자 정보 요약 조회 시도: {}", email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.warn(LOG_PREFIX + "사용자를 찾을 수 없음: {}", email);
                    return new BusinessException(ErrorCode.USER_NOT_FOUND);
                });

        log.debug(LOG_PREFIX + "사용자 정보 조회 완료: {}", user.getNickname());

        return userMapper.toUserSummaryResponse(user);
    }
}
