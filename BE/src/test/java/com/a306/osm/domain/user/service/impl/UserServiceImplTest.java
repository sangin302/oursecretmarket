package com.a306.osm.domain.user.service.impl;

import static com.a306.osm.global.constants.ErrorCode.EMAIL_DUPLICATED;
import static com.a306.osm.global.constants.ErrorCode.PASSWORD_CONFIRMATION_MISMATCH;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;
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
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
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
        UserSignupRequest request = createSignupRequest("test@test.com", "nickname", 1);
        School school = School.builder().name("Test School").city("Test City").boolMiddle(true).build();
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
        given(schoolRepository.findById(anyInt())).willReturn(Optional.of(school));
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
        UserSignupRequest request = createSignupRequest("test@test.com", "nickname", 999);

        doNothing().when(userValidator).validatePasswordConfirmation(anyString(), anyString());
        doNothing().when(userValidator).validateDuplicateEmail(anyString());
        doNothing().when(userValidator).validateDuplicateNickname(anyString());
        given(schoolRepository.findById(request.schoolId())).willReturn(Optional.empty());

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
        UserSignupRequest request = createSignupRequest("duplicate@test.com", "nickname", 1);

        doNothing().when(userValidator).validatePasswordConfirmation(anyString(), anyString());
        doThrow(new BusinessException(EMAIL_DUPLICATED))
                .when(userValidator).validateDuplicateEmail(request.email());

        // when & then
        assertThatThrownBy(() -> userService.signup(request))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", EMAIL_DUPLICATED);

        verify(schoolRepository, times(0)).findById(anyInt());
        verify(userRepository, times(0)).save(any(User.class));
    }

    @Test
    void 비밀번호가_일치하지_않으면_회원가입이_실패한다() {
        // given
        UserSignupRequest request = createSignupRequest("test@test.com", "nickname", 1);

        doThrow(new BusinessException(PASSWORD_CONFIRMATION_MISMATCH))
                .when(userValidator).validatePasswordConfirmation(request.password(), request.passwordConfirm());

        // when & then
        assertThatThrownBy(() -> userService.signup(request))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", PASSWORD_CONFIRMATION_MISMATCH);

        verify(userValidator, times(0)).validateDuplicateEmail(anyString());
        verify(schoolRepository, times(0)).findById(anyInt());
        verify(userRepository, times(0)).save(any(User.class));
    }

    @Test
    void 내_정보_요약_조회를_성공한다() {
        // given
        User user = mock(User.class);

        // Service 로직에서 실제로 호출되는 부분만 Mocking
        given(user.getUuid()).willReturn(UUID.randomUUID());
        given(user.getId()).willReturn(1);

        CustomUserDetails userDetails = new CustomUserDetails(user);

        given(userRepository.findUserWithSchoolById(1)).willReturn(Optional.of(user));

        // Mapper가 반환할 객체를 직접 생성
        Integer userId = 1;
        UserSummaryResponse expectedResponse = new UserSummaryResponse(
                userId, "김싸피", "ssafy@ssafy.com", "우갸갹", 3, "1반", "url", 5000, 10000, 500, 5, "소득세구간1",
                "싸피중학교", "서울", 300, 1000000L
        );
        given(userMapper.toUserSummaryResponse(user)).willReturn(expectedResponse);

        // when
        UserSummaryResponse actualResponse = userService.getUserSummary(userDetails);

        // then
        assertThat(actualResponse).isEqualTo(expectedResponse);
        verify(userRepository, times(1)).findUserWithSchoolById(1);
        verify(userMapper, times(1)).toUserSummaryResponse(user);
    }

    @Test
    @DisplayName("getUserSummary - userId가 올바르게 반환된다")
    void getUserSummary_userId가_올바르게_반환된다() {
        // given
        Integer expectedUserId = 123;
        UUID userUuid = UUID.randomUUID();
        User user = mock(User.class);
        given(user.getId()).willReturn(expectedUserId);
        given(user.getUuid()).willReturn(userUuid);

        CustomUserDetails userDetails = new CustomUserDetails(user);
        given(userRepository.findUserWithSchoolById(expectedUserId))
                .willReturn(Optional.of(user));

        UserSummaryResponse expectedResponse = new UserSummaryResponse(
                expectedUserId, // userId는 user.getId()와 동일해야 함
                "김싸피", "ssafy@ssafy.com", "우갸갹", 3, "1반",
                "profile.jpg", 5000, 10000, 500, 5, "소득세구간1",
                "싸피중학교", "서울", 300, 1000000L
        );
        given(userMapper.toUserSummaryResponse(user))
                .willReturn(expectedResponse);

        // when
        UserSummaryResponse actualResponse = userService.getUserSummary(userDetails);

        // then
        assertThat(actualResponse.userId()).isNotNull();
        assertThat(actualResponse.userId()).isEqualTo(expectedUserId);
        assertThat(actualResponse.userId()).isInstanceOf(Integer.class);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 100, 999, Integer.MAX_VALUE})
    @DisplayName("getUserSummary - 다양한 userId 값 처리")
    void getUserSummary_다양한_userId값_처리(Integer userId) {
        // given
        UUID userUuid = UUID.randomUUID();
        User user = mock(User.class);
        given(user.getId()).willReturn(userId);
        given(user.getUuid()).willReturn(userUuid);

        CustomUserDetails userDetails = new CustomUserDetails(user);
        given(userRepository.findUserWithSchoolById(userId))
                .willReturn(Optional.of(user));

        UserSummaryResponse expectedResponse = new UserSummaryResponse(
                userId, "김싸피", "ssafy@ssafy.com", "우갸갹",
                3, "1반", null, 5000, 10000, 500, 5, "소득세구간1",
                "싸피중학교", "서울", 300, 1000000L
        );
        given(userMapper.toUserSummaryResponse(user))
                .willReturn(expectedResponse);

        // when
        UserSummaryResponse actualResponse = userService.getUserSummary(userDetails);

        // then
        assertThat(actualResponse.userId()).isEqualTo(userId);
    }

    @Test
    @DisplayName("getUserSummary - userId는 Integer 타입이다")
    void getUserSummary_userId는_Integer타입이다() {
        // given
        Integer expectedUserId = 42;
        UUID userUuid = UUID.randomUUID();

        User user = mock(User.class);
        given(user.getId()).willReturn(expectedUserId);
        given(user.getUuid()).willReturn(userUuid);

        CustomUserDetails userDetails = new CustomUserDetails(user);
        given(userRepository.findUserWithSchoolById(expectedUserId))
                .willReturn(Optional.of(user));

        UserSummaryResponse expectedResponse = new UserSummaryResponse(
                expectedUserId, // Integer 타입 userId
                "김싸피", "ssafy@ssafy.com", "우갸갹",
                3, "1반", null, 5000, 10000, 500, 5, "소득세구간1",
                "싸피중학교", "서울", 300, 1000000L
        );
        given(userMapper.toUserSummaryResponse(user))
                .willReturn(expectedResponse);

        // when
        UserSummaryResponse actualResponse = userService.getUserSummary(userDetails);

        // then
        // userId는 Integer 타입이어야 하고, UUID와 달라야 함
        assertThat(actualResponse.userId()).isInstanceOf(Integer.class);
        assertThat(actualResponse.userId()).isEqualTo(expectedUserId);
        assertThat(actualResponse.userId().toString()).isNotEqualTo(userUuid.toString());
    }

    @Test
    @DisplayName("getUserSummary - 사용자를 찾을 수 없으면 예외 발생")
    void getUserSummary_사용자를_찾을수없으면_예외발생() {
        // given
        Integer userId = 999;
        UUID userUuid = UUID.randomUUID();
        User user = mock(User.class);
        given(user.getId()).willReturn(userId);
        given(user.getUuid()).willReturn(userUuid);

        CustomUserDetails userDetails = new CustomUserDetails(user);
        given(userRepository.findUserWithSchoolById(userId))
                .willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> userService.getUserSummary(userDetails))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.USER_NOT_FOUND);

        // mapper는 호출되지 않아야 함
        verify(userMapper, times(0)).toUserSummaryResponse(any());
    }

    @Test
    @DisplayName("getUserSummary - 모든 필드가 정확하게 매핑된다")
    void getUserSummary_모든필드가_정확하게_매핑된다() {
        // given
        Integer expectedUserId = 5;
        UUID userUuid = UUID.randomUUID();
        User user = mock(User.class);
        given(user.getId()).willReturn(expectedUserId);
        given(user.getUuid()).willReturn(userUuid);

        CustomUserDetails userDetails = new CustomUserDetails(user);
        given(userRepository.findUserWithSchoolById(expectedUserId))
                .willReturn(Optional.of(user));

        String expectedName = "김싸피";
        String expectedEmail = "ssafy@ssafy.com";
        String expectedNickname = "우갸갹";

        UserSummaryResponse expectedResponse = new UserSummaryResponse(
                expectedUserId, expectedName, expectedEmail, expectedNickname,
                3, "1반", "profile.jpg", 5000, 10000, 500, 5, "소득세구간1",
                "싸피중학교", "서울", 300, 1000000L
        );
        given(userMapper.toUserSummaryResponse(user))
                .willReturn(expectedResponse);

        // when
        UserSummaryResponse actualResponse = userService.getUserSummary(userDetails);

        // then
        assertAll("UserSummaryResponse 모든 필드 검증",
                () -> assertThat(actualResponse.userId()).isEqualTo(expectedUserId),
                () -> assertThat(actualResponse.name()).isEqualTo(expectedName),
                () -> assertThat(actualResponse.email()).isEqualTo(expectedEmail),
                () -> assertThat(actualResponse.nickname()).isEqualTo(expectedNickname)
        );

        // 메서드 호출 검증
        verify(userRepository, times(1)).findUserWithSchoolById(expectedUserId);
        verify(userMapper, times(1)).toUserSummaryResponse(user);
    }

    private UserSignupRequest createSignupRequest(String email, String nickname, Integer schoolId) {
        return new UserSignupRequest(
                "테스트",
                email,
                nickname,
                "password123!",
                "password123!",
                schoolId,
                1,
                "1",
                true,
                true,
                "image_url"
        );
    }
}
