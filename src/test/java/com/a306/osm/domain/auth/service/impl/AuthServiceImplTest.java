package com.a306.osm.domain.auth.service.impl;

import static com.a306.osm.global.constants.ErrorCode.REFRESH_TOKEN_INVALID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.never;
import static org.mockito.BDDMockito.times;
import static org.mockito.BDDMockito.verify;

import com.a306.osm.domain.auth.dto.request.SignInRequest;
import com.a306.osm.domain.auth.jwt.Jwt;
import com.a306.osm.domain.auth.jwt.JwtTokenProvider;
import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.auth.repository.AuthRepository;
import com.a306.osm.domain.auth.service.CustomUserDetailsService;
import com.a306.osm.domain.auth.validator.AuthValidator;
import com.a306.osm.domain.school.entity.School;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import java.util.Collections;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @InjectMocks
    private AuthServiceImpl authService;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private AuthRepository authRepository;

    @Mock
    private CustomUserDetailsService customUserDetailsService;

    @Mock
    private AuthValidator authValidator;

    @Nested
    @DisplayName("로그인")
    class SignIn {

        @Test
        @DisplayName("성공")
        void 로그인_성공() {
            // given
            SignInRequest request = new SignInRequest("test@test.com", "password");
            Authentication mockAuthentication = new UsernamePasswordAuthenticationToken(
                    "a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11", null,
                    Collections.singleton(new SimpleGrantedAuthority("ROLE_USER")));
            Jwt mockJwt = Jwt.builder().accessToken("acc").refreshToken("ref").build();

            given(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).willReturn(
                    mockAuthentication);
            given(jwtTokenProvider.generateJwt(mockAuthentication)).willReturn(mockJwt);

            // when
            Jwt result = authService.signIn(request);

            // then
            assertThat(result).isNotNull();
            assertThat(result.getAccessToken()).isEqualTo("acc");
            verify(authRepository, times(1)).saveRefreshToken(eq("a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11"), eq("ref"));
        }

        @Test
        @DisplayName("실패 - 잘못된 인증 정보")
        void 로그인_실패_잘못된_인증_정보() {
            // given
            SignInRequest request = new SignInRequest("test@test.com", "wrong-password");
            given(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .willThrow(new BadCredentialsException("Bad credentials"));

            // when & then
            assertThatThrownBy(() -> authService.signIn(request))
                    .isInstanceOf(BusinessException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.INVALID_CREDENTIALS);

            verify(jwtTokenProvider, never()).generateJwt(any());
            verify(authRepository, never()).saveRefreshToken(anyString(), anyString());
        }
    }

    @Nested
    @DisplayName("토큰 재발급")
    class ReissueToken {

        @Test
        @DisplayName("성공")
        void 토큰_재발급_성공() {
            // given
            String accessToken = "expired-access-token";
            String refreshToken = "valid-refresh-token";
            String userUuid = "a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11";

            School school = School.builder().name("test").city("Test City").boolMiddle(true).build();
            User mockUser = User.builder().uuid(UUID.fromString(userUuid)).school(school).build();
            CustomUserDetails mockUserDetails = new CustomUserDetails(mockUser);

            Jwt newMockJwt = Jwt.builder()
                    .accessToken("new-acc")
                    .refreshToken("new-ref")
                    .build();

            // 1. Validator가 검증에 성공하고 사용자 UUID를 반환하는 상황을 가정
            given(authValidator.validateRefreshToken(accessToken, refreshToken)).willReturn(userUuid);
            // 2. 사용자 정보 로딩 및 새 토큰 생성이 정상적으로 동작하는 상황을 가정
            given(customUserDetailsService.loadUserByUsername(userUuid)).willReturn(mockUserDetails);
            given(jwtTokenProvider.generateJwt(any(Authentication.class))).willReturn(newMockJwt);

            // when
            Jwt result = authService.reissueToken(accessToken, refreshToken);

            // then
            assertThat(result).isNotNull();
            assertThat(result.getAccessToken()).isEqualTo("new-acc");
            // 새로운 리프레시 토큰이 저장소에 저장되었는지 확인
            verify(authRepository, times(1)).saveRefreshToken(eq(userUuid), eq("new-ref"));
        }

        @Test
        @DisplayName("실패 - 토큰 검증 실패")
        void 토큰_재발급_실패_토큰_검증_실패() {
            // given
            String accessToken = "invalid-access-token";
            String refreshToken = "invalid-refresh-token";

            // Validator가 검증에 실패하여 예외를 던지는 상황을 가정
            given(authValidator.validateRefreshToken(accessToken, refreshToken))
                    .willThrow(new BusinessException(REFRESH_TOKEN_INVALID));

            // when & then
            assertThatThrownBy(() -> authService.reissueToken(accessToken, refreshToken))
                    .isInstanceOf(BusinessException.class)
                    .hasFieldOrPropertyWithValue("errorCode", REFRESH_TOKEN_INVALID);

            // 검증 실패 시, 이후 로직(사용자 정보 로드, 토큰 생성 등)이 호출되지 않았는지 확인
            verify(customUserDetailsService, never()).loadUserByUsername(anyString());
            verify(jwtTokenProvider, never()).generateJwt(any(Authentication.class));
            verify(authRepository, never()).saveRefreshToken(anyString(), anyString());
        }
    }

    @Nested
    @DisplayName("로그아웃")
    class SignOut {

        @Test
        @DisplayName("성공")
        void 로그아웃_성공() {
            // given
            String userUuid = "a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11";
            Authentication mockAuthentication = new UsernamePasswordAuthenticationToken(userUuid, null);

            // when
            authService.signOut(mockAuthentication);

            // then
            verify(authRepository, times(1)).deleteRefreshTokenByUserUuid(eq(userUuid));
        }
    }
}
