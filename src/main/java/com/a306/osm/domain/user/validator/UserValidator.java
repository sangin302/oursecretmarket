package com.a306.osm.domain.user.validator;

import com.a306.osm.domain.user.dto.request.UserSignupRequest;
import com.a306.osm.domain.user.repository.UserRepository;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserValidator {

    private final UserRepository userRepository;

    public void validateSignupRequest(UserSignupRequest request) {
        validateDuplicateEmail(request.email());
        validateDuplicateNickname(request.nickname());
        validatePasswordConfirmation(request.password(), request.passwordConfirm());
    }

    private void validateDuplicateEmail(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new BusinessException(ErrorCode.EMAIL_DUPLICATED);
        }
    }

    private void validateDuplicateNickname(String nickname) {
        if (userRepository.existsByNickname(nickname)) {
            throw new BusinessException(ErrorCode.NICKNAME_DUPLICATED);
        }
    }

    private void validatePasswordConfirmation(String password, String passwordConfirm) {
        if (!password.equals(passwordConfirm)) {
            throw new BusinessException(ErrorCode.CONFIRM_PASSWORD_MISMATCH);
        }
    }
}
