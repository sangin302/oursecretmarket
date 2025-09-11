package com.a306.osm.domain.auth.repository;

import java.util.Optional;

public interface AuthRepository {

    /**
     * Refresh Token을 저장합니다.
     *
     * @param userUuid       사용자의 고유 UUID
     * @param refreshToken 저장할 Refresh Token
     */
    void saveRefreshToken(String userUuid, String refreshToken);

    /**
     * 사용자 UUID를 기반으로 Refresh Token을 조회합니다.
     *
     * @param userUuid 사용자의 고유 UUID
     * @return Optional<String> Refresh Token
     */
    Optional<String> findRefreshTokenByUserUuid(String userUuid);

    /**
     * Refresh Token을 삭제합니다.
     *
     * @param userUuid 사용자의 고유 UUID
     */
    void deleteRefreshTokenByUserUuid(String userUuid);
}
