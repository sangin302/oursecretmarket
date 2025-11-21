package com.a306.osm.domain.user.validator;

import static com.a306.osm.global.constants.ErrorCode.PASSWORD_CONFIRMATION_MISMATCH;

import com.a306.osm.domain.user.repository.UserRepository;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserValidator {

    private static final String LOG_PREFIX = "[UserValidator] ";

    private final UserRepository userRepository;

    public void validateDuplicateEmail(final String email) {
        log.debug(LOG_PREFIX + "이메일 중복 확인: {}", email);
        if (userRepository.existsByEmail(email)) {
            log.warn(LOG_PREFIX + "이메일 {}은(는) 이미 사용 중입니다.", email);
            throw new BusinessException(ErrorCode.EMAIL_DUPLICATED);
        }
        log.debug(LOG_PREFIX + "이메일 {}은(는) 사용 가능합니다.", email);
    }

    public void validateDuplicateNickname(final String nickname) {
        log.debug(LOG_PREFIX + "닉네임 중복 확인: {}", nickname);
        if (userRepository.existsByNickname(nickname)) {
            log.warn(LOG_PREFIX + "닉네임 {}은(는) 이미 사용 중입니다.", nickname);
            throw new BusinessException(ErrorCode.NICKNAME_DUPLICATED);
        }
        log.debug(LOG_PREFIX + "닉네임 {}은(는) 사용 가능합니다.", nickname);
    }

    public void validatePasswordConfirmation(final String password, final String passwordConfirm) {
        log.debug(LOG_PREFIX + "비밀번호 확인 일치 여부 검증 시작.");
        if (!password.equals(passwordConfirm)) {
            log.warn(LOG_PREFIX + "비밀번호가 일치하지 않습니다.");
            throw new BusinessException(PASSWORD_CONFIRMATION_MISMATCH);
        }
        log.debug(LOG_PREFIX + "비밀번호 확인 일치 검증 성공.");
    }
}
