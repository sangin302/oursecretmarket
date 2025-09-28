package com.a306.osm.domain.auth.validator;

import com.a306.osm.domain.auth.jwt.JwtTokenProvider;
import com.a306.osm.domain.auth.repository.AuthRepository;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AuthValidator {

    private static final String LOG_PREFIX = "[AuthValidator] ";
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthRepository authRepository;

    public String validateRefreshToken(final String accessToken, final String refreshToken) {
        // 1. Refresh Token 자체 유효성 검증
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            log.warn(LOG_PREFIX + "토큰 재발급 실패: 유효하지 않은 Refresh Token");
            throw new BusinessException(ErrorCode.REFRESH_TOKEN_INVALID);
        }

        // 2. Access Token과 Refresh Token의 소유자 일치 여부 확인
        String userUuidFromRt = jwtTokenProvider.getSubject(refreshToken);
        String userUuidFromAt = jwtTokenProvider.getSubjectFromExpiredToken(accessToken);

        if (!userUuidFromRt.equals(userUuidFromAt)) {
            log.warn(LOG_PREFIX + "토큰 재발급 실패: 토큰 소유자 불일치. RT sub: {}, AT sub: {}", userUuidFromRt, userUuidFromAt);
            throw new BusinessException(ErrorCode.REFRESH_TOKEN_INVALID);
        }

        // 3. Repository(Redis)에 저장된 Refresh Token과 일치하는지 확인
        String storedRefreshToken = authRepository.findRefreshTokenByUserUuid(userUuidFromRt)
                .orElseThrow(() -> {
                    log.warn(LOG_PREFIX + "토큰 재발급 실패: 저장된 Refresh Token 없음 - 사용자 UUID: {}", userUuidFromRt);
                    return new BusinessException(ErrorCode.REFRESH_TOKEN_INVALID);
                });

        if (!storedRefreshToken.equals(refreshToken)) {
            log.warn(LOG_PREFIX + "토큰 재발급 실패: 저장된 토큰과 불일치 - 사용자 UUID: {}", userUuidFromRt);
            throw new BusinessException(ErrorCode.REFRESH_TOKEN_INVALID);
        }

        // 모든 검증 통과 시, 사용자 UUID 반환
        return userUuidFromRt;
    }
}
