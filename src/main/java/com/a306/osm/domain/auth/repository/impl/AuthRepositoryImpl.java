package com.a306.osm.domain.auth.repository.impl;

import com.a306.osm.domain.auth.repository.AuthRepository;
import com.a306.osm.global.annotation.Sensitive;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class AuthRepositoryImpl implements AuthRepository {

    private final RedisTemplate<String, String> redisTemplate;

    @Value("${jwt.refresh-token-validity-in-seconds}")
    private long refreshTokenValidityInSeconds;

    @Override
    public void saveRefreshToken(String userUuid, @Sensitive String refreshToken) {
        redisTemplate.opsForValue().set(
                userUuid,
                refreshToken,
                refreshTokenValidityInSeconds,
                TimeUnit.SECONDS
        );
    }

    @Override
    public Optional<String> findRefreshTokenByUserUuid(String userUuid) {
        String refreshToken = redisTemplate.opsForValue().get(userUuid);
        return Optional.ofNullable(refreshToken);
    }

    @Override
    public void deleteRefreshTokenByUserUuid(String userUuid) {
        redisTemplate.delete(userUuid);
    }
}
