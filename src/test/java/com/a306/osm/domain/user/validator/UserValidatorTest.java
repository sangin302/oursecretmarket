package com.a306.osm.domain.user.validator;

import static com.a306.osm.global.constants.ErrorCode.EMAIL_DUPLICATED;
import static com.a306.osm.global.constants.ErrorCode.NICKNAME_DUPLICATED;
import static com.a306.osm.global.constants.ErrorCode.PASSWORD_CONFIRMATION_MISMATCH;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.times;

import com.a306.osm.domain.user.repository.UserRepository;
import com.a306.osm.global.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserValidatorTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserValidator userValidator;

    @Test
    void 이메일_중복되지_않으면_예외를_발생시키지_않는다() {
        // given
        String email = "new@example.com";
        given(userRepository.existsByEmail(email)).willReturn(false);

        // when & then
        userValidator.validateDuplicateEmail(email);
        then(userRepository).should(times(1)).existsByEmail(email);
    }

    @Test
    void 이메일_중복되면_BusinessException_EMAIL_DUPLICATED_을_발생시킨다() {
        // given
        String email = "existing@example.com";
        given(userRepository.existsByEmail(email)).willReturn(true);

        // when & then
        assertThatThrownBy(() -> userValidator.validateDuplicateEmail(email))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", EMAIL_DUPLICATED);

        then(userRepository).should(times(1)).existsByEmail(email);
    }

    @Test
    void 닉네임_중복되지_않으면_예외를_발생시키지_않는다() {
        // given
        String nickname = "newNickname";
        given(userRepository.existsByNickname(nickname)).willReturn(false);

        // when & then
        userValidator.validateDuplicateNickname(nickname);
        then(userRepository).should(times(1)).existsByNickname(nickname);
    }

    @Test
    void 닉네임_중복되면_BusinessException_NICKNAME_DUPLICATED_을_발생시킨다() {
        // given
        String nickname = "existingNickname";
        given(userRepository.existsByNickname(nickname)).willReturn(true);

        // when & then
        assertThatThrownBy(() -> userValidator.validateDuplicateNickname(nickname))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", NICKNAME_DUPLICATED);

        then(userRepository).should(times(1)).existsByNickname(nickname);
    }

    @Test
    void 비밀번호와_비밀번호_확인이_일치하면_예외를_발생시키지_않는다() {
        // given
        String password = "password123!";
        String passwordConfirm = "password123!";

        // when & then
        userValidator.validatePasswordConfirmation(password, passwordConfirm);
    }

    @Test
    void 비밀번호와_비밀번호_확인이_일치하지_않으면_BusinessException_CPASSWORD_CONFIRMATION_MISMATCH_을_발생시킨다() {
        // given
        String password = "password123!";
        String passwordConfirm = "password1234!";

        // when & then
        assertThatThrownBy(() -> userValidator.validatePasswordConfirmation(password, passwordConfirm))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", PASSWORD_CONFIRMATION_MISMATCH);
    }
}
