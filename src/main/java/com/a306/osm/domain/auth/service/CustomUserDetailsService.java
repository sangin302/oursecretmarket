package com.a306.osm.domain.auth.service;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.user.repository.UserRepository;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(final String identifier) throws UsernameNotFoundException {
        // Attempt to parse as UUID first
        try {
            UUID userUuid = UUID.fromString(identifier);
            return userRepository.findByUuid(userUuid)
                    .map(CustomUserDetails::new)
                    .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        } catch (IllegalArgumentException e) {
            // If not a valid UUID, assume it's an email
            return userRepository.findByEmail(identifier)
                    .map(CustomUserDetails::new)
                    .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        }
    }
}
