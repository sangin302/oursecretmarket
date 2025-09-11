package com.a306.osm.domain.auth.service.impl;

import com.a306.osm.domain.auth.dto.request.SignInRequest;
import com.a306.osm.domain.auth.jwt.Jwt;
import com.a306.osm.domain.auth.jwt.JwtTokenProvider;
import com.a306.osm.domain.auth.repository.AuthRepository;
import com.a306.osm.domain.auth.service.AuthService;
import com.a306.osm.domain.auth.service.CustomUserDetailsService;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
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
    public Jwt reissueToken(final String refreshToken) {
        log.info(LOG_PREFIX + "토큰 재발급 시도");
        // 1. Refresh Token 유효성 검증
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            log.warn(LOG_PREFIX + "토큰 재발급 실패: 유효하지 않은 Refresh Token");
            throw new BusinessException(ErrorCode.REFRESH_TOKEN_INVALID);
        }

        // 2. 토큰에서 사용자 정보(ID) 가져오기
        String userUuid = jwtTokenProvider.getSubject(refreshToken);
        log.debug(LOG_PREFIX + "Refresh Token 소유자 확인: {}", userUuid);

        // 3. 사용자 정보(UserDetails) 로드 및 Authentication 객체 생성
        UserDetails userDetails = customUserDetailsService.loadUserByUsername(userUuid);
        log.debug(LOG_PREFIX + "사용자 정보(UserDetails) 로드 완료: {}", userUuid);
        Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, "",
                userDetails.getAuthorities());

        // 4. Repository에 저장된 Refresh Token과 일치하는지 확인
        String storedRefreshToken = authRepository.findRefreshTokenByUserUuid(userUuid)
                .orElseThrow(() -> {
                    log.warn(LOG_PREFIX + "토큰 재발급 실패: 저장된 Refresh Token 없음 - 사용자 UUID: {}", userUuid);
                    return new BusinessException(ErrorCode.REFRESH_TOKEN_INVALID);
                });

        if (!storedRefreshToken.equals(refreshToken)) {
            log.warn(LOG_PREFIX + "토큰 재발급 실패: 저장된 토큰과 불일치 - 사용자 UUID: {}", userUuid);
            throw new BusinessException(ErrorCode.REFRESH_TOKEN_INVALID);
        }

        // 5. 새로운 JWT(Access + Refresh) 생성
        Jwt newJwt = jwtTokenProvider.generateJwt(authentication);
        log.debug(LOG_PREFIX + "새로운 JWT 생성 완료: {}", userUuid);

        // 6. Repository의 Refresh Token 정보 업데이트 (토큰 회전)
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
