package com.a306.osm.domain.auth.service.impl;

import com.a306.osm.domain.auth.dto.request.SignInRequest;
import com.a306.osm.domain.auth.dto.request.SignUpRequest;
import com.a306.osm.domain.auth.jwt.Jwt;
import com.a306.osm.domain.auth.jwt.JwtTokenProvider;
import com.a306.osm.domain.auth.jwt.SignUpTokenProvider;
import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.auth.repository.AuthRepository;
import com.a306.osm.domain.auth.service.AuthService;
import com.a306.osm.domain.auth.service.CustomUserDetailsService;
import com.a306.osm.domain.auth.validator.AuthValidator;
import com.a306.osm.domain.school.entity.School;
import com.a306.osm.domain.school.repository.SchoolRepository;
import com.a306.osm.domain.user.entity.Provider;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.domain.user.repository.UserRepository;
import com.a306.osm.global.annotation.Sensitive;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.constants.Messages;
import com.a306.osm.global.exception.BusinessException;
import io.jsonwebtoken.Claims;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private static final String LOG_PREFIX = "[AuthService] ";

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthRepository authRepository;
    private final CustomUserDetailsService customUserDetailsService;
    private final AuthValidator authValidator;
    private final SignUpTokenProvider signUpTokenProvider;
    private final UserRepository userRepository;
    private final SchoolRepository schoolRepository;

    @Override
    @Transactional
    public Jwt completeSignUp(final SignUpRequest request) {
        log.info(LOG_PREFIX + "OAuth2 신규 회원 최종 가입 시도: {}", request.getSignupToken());

        // 1. 가입 토큰 유효성 검증 및 정보 추출
        if (!signUpTokenProvider.validateToken(request.getSignupToken())) {
            log.warn(LOG_PREFIX + "유효하지 않은 가입 토큰: {}", request.getSignupToken());
            throw new BusinessException(ErrorCode.INVALID_TOKEN);
        }
        Claims claims = signUpTokenProvider.getClaims(request.getSignupToken());
        String email = claims.getSubject();
        Provider provider = Provider.valueOf(claims.get(Messages.PROVIDER_KEY.message(), String.class));
        String providerId = claims.get(Messages.PROVIDER_ID_KEY.message(), String.class);
        String name = claims.get(Messages.NAME_KEY.message(), String.class);
        String imageUrl = claims.get(Messages.IMAGE_URL_KEY.message(), String.class);

        // 2. 이메일 중복 확인 (혹시 모를 재시도나 비정상적인 흐름 방지)
        if (userRepository.findByEmail(email).isPresent()) {
            log.warn(LOG_PREFIX + "이미 존재하는 이메일로 최종 가입 시도: {}", email);
            throw new BusinessException(ErrorCode.EMAIL_DUPLICATED);
        }

        // 3. 닉네임 중복 확인
        if (userRepository.existsByNickname(request.getNickname())) {
            log.warn(LOG_PREFIX + "이미 존재하는 닉네임으로 최종 가입 시도: {}", request.getNickname());
            throw new BusinessException(ErrorCode.NICKNAME_DUPLICATED);
        }

        // 4. 학교 정보 조회
        School school = schoolRepository.findById(request.getSchoolId())
                .orElseThrow(() -> {
                    log.warn(LOG_PREFIX + "존재하지 않는 학교 ID로 최종 가입 시도: {}", request.getSchoolId());
                    return new BusinessException(ErrorCode.SCHOOL_NAME_INVALID);
                });

        // 5. User 엔티티 생성
        User newUser = User.builder()
                .uuid(UUID.randomUUID())
                .name(name)
                .email(email)
                .nickname(request.getNickname())
                .provider(provider)
                .providerId(providerId)
                .imageUrl(imageUrl)
                .grade(request.getGrade())
                .className(request.getClassName())
                .school(school)
                .ssal(0) // 초기 쌀값
                .accumulatedSsal(0) // 초기 누적 쌀값
                .boolBlocked(false)
                .quizStreak(0)
                .boolActive(true)
                .build();

        // 6. 사용자 저장
        userRepository.save(newUser);
        log.info(LOG_PREFIX + "신규 사용자 최종 가입 완료: {}", newUser.getEmail());

        // 7. 최종 JWT 생성 (로그인 처리)
        // CustomUserDetails를 사용하여 Authentication 객체 생성
        CustomUserDetails userDetails = new CustomUserDetails(newUser, null); // attributes는 필요 없으므로 null
        Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, null,
                userDetails.getAuthorities());

        Jwt jwt = jwtTokenProvider.generateJwt(authentication);
        log.debug(LOG_PREFIX + "최종 가입 후 JWT 생성 완료: {}", newUser.getEmail());

        // 8. Refresh Token 저장
        authRepository.saveRefreshToken(newUser.getUuid().toString(), jwt.getRefreshToken());
        log.debug(LOG_PREFIX + "최종 가입 후 Refresh Token 저장 완료: {}", newUser.getEmail());

        log.info(LOG_PREFIX + "최종 가입 및 로그인 성공: {}", newUser.getEmail());
        return jwt;
    }

    @Override
    @Transactional
    public Jwt signIn(final SignInRequest request) {
        log.info(LOG_PREFIX + "사용자 로그인 시도: {}", request.email());
        try {
            // 1. email/password 를 기반으로 Authentication 객체 생성
            UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                    request.email(), request.password());

            // 2. 실제 검증 (비밀번호 일치 확인)
            // AuthenticationManager가 UserDetailsService와 PasswordEncoder를 사용하여 인증 처리
            Authentication authentication = authenticationManager.authenticate(authenticationToken);
            log.debug(LOG_PREFIX + "사용자 인증 성공: {}", authentication.getName());

            // 3. 인증 정보를 기반으로 JWT 생성
            Jwt jwt = jwtTokenProvider.generateJwt(authentication);
            log.debug(LOG_PREFIX + "JWT 생성 완료: {}", authentication.getName());

            // 4. Refresh Token을 Repository를 통해 저장
            authRepository.saveRefreshToken(authentication.getName(), jwt.getRefreshToken());
            log.debug(LOG_PREFIX + "Refresh Token 저장 완료: {}", authentication.getName());

            log.info(LOG_PREFIX + "로그인 성공: {}", request.email());
            return jwt;
        } catch (AuthenticationException e) {
            log.warn(LOG_PREFIX + "로그인 실패: 이메일 또는 비밀번호 불일치 - {}", request.email());
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS);
        }
    }

    @Override
    @Transactional
    public Jwt reissueToken(@Sensitive final String accessToken,
                            @Sensitive final String refreshToken) {
        log.info(LOG_PREFIX + "토큰 재발급 시도");

        // 1. Validator를 통해 모든 토큰 검증을 위임하고, 검증된 사용자 UUID를 받음
        String userUuid = authValidator.validateRefreshToken(accessToken, refreshToken);
        log.debug(LOG_PREFIX + "Refresh Token 검증 완료: {}", userUuid);

        // 2. 사용자 정보로 Authentication 객체 생성
        UserDetails userDetails = customUserDetailsService.loadUserByUsername(userUuid);
        Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, "",
                userDetails.getAuthorities());
        log.debug(LOG_PREFIX + "Authentication 객체 생성 완료: {}", userUuid);

        // 3. 새로운 JWT(Access + Refresh) 생성
        Jwt newJwt = jwtTokenProvider.generateJwt(authentication);
        log.debug(LOG_PREFIX + "새로운 JWT 생성 완료: {}", userUuid);

        // 4. Repository의 Refresh Token 정보 업데이트 (토큰 회전)
        authRepository.saveRefreshToken(userUuid, newJwt.getRefreshToken());
        log.debug(LOG_PREFIX + "새로운 Refresh Token 저장 완료: {}", userUuid);

        log.info(LOG_PREFIX + "토큰 재발급 성공: {}", userUuid);
        return newJwt;
    }

    @Override
    @Transactional
    public void signOut(final Authentication authentication) {
        String userUuid = authentication.getName();
        log.info(LOG_PREFIX + "사용자 로그아웃 시도: {}", userUuid);
        authRepository.deleteRefreshTokenByUserUuid(userUuid);
        log.info(LOG_PREFIX + "로그아웃 처리 완료: Refresh Token 삭제 - {}", userUuid);
    }
}
