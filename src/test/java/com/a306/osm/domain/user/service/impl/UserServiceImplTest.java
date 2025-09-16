package com.a306.osm.domain.user.service.impl;

import static com.a306.osm.global.constants.ErrorCode.EMAIL_DUPLICATED;
import static com.a306.osm.global.constants.ErrorCode.PASSWORD_CONFIRMATION_MISMATCH;
import static com.a306.osm.global.constants.ErrorCode.SCHOOL_NAME_INVALID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.times;
import static org.mockito.BDDMockito.verify;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.school.entity.School;
import com.a306.osm.domain.school.repository.SchoolRepository;
import com.a306.osm.domain.user.dto.request.UserSignupRequest;
import com.a306.osm.domain.user.dto.response.UserSignupResponse;
import com.a306.osm.domain.user.dto.response.UserSummaryResponse;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.domain.user.mapper.UserMapper;
import com.a306.osm.domain.user.repository.UserRepository;
import com.a306.osm.domain.user.validator.UserValidator;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @InjectMocks
    private UserServiceImpl userService;

    @Mock
    private UserRepository userRepository;
    @Mock
    private UserMapper userMapper;
    @Mock
    private UserValidator userValidator;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private SchoolRepository schoolRepository;

    @Test
    void 회원가입을_성공한다() {
        // given
        UserSignupRequest request = createSignupRequest("test@test.com", "nickname", "Test School");
        School school = new School("Test School", true);
        User savedUser = User.builder()
                .uuid(UUID.randomUUID())
                .email(request.email())
                .nickname(request.nickname())
                .school(school)
                .build();
        UserSignupResponse response = new UserSignupResponse(savedUser.getUuid());

        // Mock 객체 행동 정의
        doNothing().when(userValidator).validatePasswordConfirmation(anyString(), anyString());
        doNothing().when(userValidator).validateDuplicateEmail(anyString());
        doNothing().when(userValidator).validateDuplicateNickname(anyString());
        given(schoolRepository.findByName(anyString())).willReturn(Optional.of(school));
        given(passwordEncoder.encode(request.password())).willReturn("encodedPassword");
        given(userMapper.fromSignupRequest(any(UserSignupRequest.class), any(School.class), anyString())).willReturn(
                User.builder().school(school).build());
        given(userRepository.save(any(User.class))).willReturn(savedUser);
        given(userMapper.toUserSignupResponse(any(User.class))).willReturn(response);

        // when
        UserSignupResponse result = userService.signup(request);

        // then
        assertThat(result).isNotNull();
        verify(userValidator, times(1)).validatePasswordConfirmation(anyString(), anyString());
        verify(userValidator, times(1)).validateDuplicateEmail("test@test.com");
        verify(userValidator, times(1)).validateDuplicateNickname("nickname");
        verify(passwordEncoder, times(1)).encode("password123!");
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void 존재하지_않는_학교로_회원가입하면_실패한다() {
        // given
        UserSignupRequest request = createSignupRequest("test@test.com", "nickname", "Non-existent School");

        doNothing().when(userValidator).validatePasswordConfirmation(anyString(), anyString());
        doNothing().when(userValidator).validateDuplicateEmail(anyString());
        doNothing().when(userValidator).validateDuplicateNickname(anyString());
        given(schoolRepository.findByName(request.schoolName())).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> userService.signup(request))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.SCHOOL_NAME_INVALID);

        verify(passwordEncoder, times(0)).encode(anyString());
        verify(userRepository, times(0)).save(any(User.class));
    }

    @Test
    void 이메일_중복이_있으면_회원가입이_실패한다() {
        // given
        UserSignupRequest request = createSignupRequest("duplicate@test.com", "nickname", "Test School");

        doNothing().when(userValidator).validatePasswordConfirmation(anyString(), anyString());
        doThrow(new BusinessException(EMAIL_DUPLICATED))
                .when(userValidator).validateDuplicateEmail(request.email());

        // when & then
        assertThatThrownBy(() -> userService.signup(request))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", EMAIL_DUPLICATED);

        verify(schoolRepository, times(0)).findByName(anyString());
        verify(userRepository, times(0)).save(any(User.class));
    }

    @Test
    void 비밀번호가_일치하지_않으면_회원가입이_실패한다() {
        // given
        UserSignupRequest request = createSignupRequest("test@test.com", "nickname", "Test School");

        doThrow(new BusinessException(PASSWORD_CONFIRMATION_MISMATCH))
                .when(userValidator).validatePasswordConfirmation(request.password(), request.passwordConfirm());

        // when & then
        assertThatThrownBy(() -> userService.signup(request))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", PASSWORD_CONFIRMATION_MISMATCH);

        verify(userValidator, times(0)).validateDuplicateEmail(anyString());
        verify(schoolRepository, times(0)).findByName(anyString());
        verify(userRepository, times(0)).save(any(User.class));
    }

    @Test
    void 내_정보_요약_조회를_성공한다() {
        // given
        String nickname = "테스트유저";
        int accumulatedSsal = 1000;
        School school = new School("Test School", true);

        User user = User.builder()
            .uuid(UUID.randomUUID())
            .email("test@test.com")
            .nickname(nickname)
            .accumulatedSsal(accumulatedSsal)
            .school(school)
            .build();
        CustomUserDetails userDetails = new CustomUserDetails(user);
        UserSummaryResponse expectedResponse = new UserSummaryResponse(nickname, accumulatedSsal);

        given(userMapper.toUserSummaryResponse(user)).willReturn(expectedResponse);

        // when
        UserSummaryResponse actualResponse = userService.getUserSummary(userDetails);

        // then
        assertThat(actualResponse).isNotNull();
        assertThat(actualResponse.nickname()).isEqualTo(nickname);
        assertThat(actualResponse.accumulatedSsal()).isEqualTo(accumulatedSsal);
        verify(userMapper, times(1)).toUserSummaryResponse(user);
        verify(userRepository, times(0)).findByEmail(anyString()); // DB 조회가 없는지 확인
        verify(userRepository, times(0)).findByUuid(any(UUID.class)); // DB 조회가 없는지 확인
    }

    private UserSignupRequest createSignupRequest(String email, String nickname, String schoolName) {
        return new UserSignupRequest(
                "테스트",
                email,
                nickname,
                "password123!",
                "password123!",
                schoolName,
                1,
                "1",
                true,
                true,
                "image_url"
        );
    }
}
