package com.a306.osm.domain.auth.service;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.user.repository.UserRepository;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class CustomUserDetailsService implements UserDetailsService {

    private static final String LOG_PREFIX = "[CustomUserDetailsService] ";
    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(final String identifier) throws UsernameNotFoundException {
        log.debug(LOG_PREFIX + "식별자로 사용자 조회 시도: {}", identifier);
        // Attempt to parse as UUID first
        try {
            UUID userUuid = UUID.fromString(identifier);
            log.debug(LOG_PREFIX + "식별자는 UUID입니다. UUID로 사용자 검색: {}", userUuid);
            return userRepository.findByUuid(userUuid)
                    .map(user -> {
                        log.debug(LOG_PREFIX + "UUID로 사용자 찾음. DB UUID: {}", user.getUuid());
                        return new CustomUserDetails(user);
                    })
                    .orElseThrow(() -> {
                        log.warn(LOG_PREFIX + "UUID로 사용자를 찾지 못함: {}", userUuid);
                        return new BusinessException(ErrorCode.USER_NOT_FOUND);
                    });
        } catch (IllegalArgumentException e) {
            // If not a valid UUID, assume it's an email
            log.debug(LOG_PREFIX + "식별자가 UUID가 아니므로 이메일로 간주. 이메일로 사용자 검색: {}", identifier);
            return userRepository.findByEmail(identifier)
                    .map(user -> {
                        log.debug(LOG_PREFIX + "이메일로 사용자 찾음. DB UUID: {}", user.getUuid());
                        return new CustomUserDetails(user);
                    })
                    .orElseThrow(() -> {
                        log.warn(LOG_PREFIX + "이메일로 사용자를 찾지 못함: {}", identifier);
                        return new BusinessException(ErrorCode.USER_NOT_FOUND);
                    });
        }
    }
}
