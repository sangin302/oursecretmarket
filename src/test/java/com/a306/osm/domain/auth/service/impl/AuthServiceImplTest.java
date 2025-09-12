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
import static org.mockito.Mockito.doReturn;

import com.a306.osm.domain.auth.dto.request.SignInRequest;
import com.a306.osm.domain.auth.jwt.Jwt;
import com.a306.osm.domain.auth.jwt.JwtTokenProvider;
import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.auth.repository.AuthRepository;
import com.a306.osm.domain.auth.service.CustomUserDetailsService;
import com.a306.osm.domain.user.entity.Provider;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import java.util.Collections;
import java.util.Optional;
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

    @Nested
    @DisplayName("로그인")
    class SignIn {

        @Test
        @DisplayName("성공")
        void 로그인_성공() {
            // given
            SignInRequest request = new SignInRequest("test@test.com", "password");
            Authentication mockAuthentication = new UsernamePasswordAuthenticationToken(
                    "a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11", null, Collections.singleton(new SimpleGrantedAuthority("ROLE_USER")));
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
            String refreshToken = "valid-refresh-token";
            String userUuid = "a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11";
            // Create a mock User and CustomUserDetails
            User mockUser = User.builder()
                    .uuid(UUID.fromString(userUuid))
                    .name("Test User")
                    .email("test@example.com")
                    .nickname("testuser")
                    .password("encodedPassword")
                    .grade(1)
                    .className("1")
                    .imageUrl(null)
                    .ssal(0)
                    .accumulatedSsal(0)
                    .provider(Provider.LOCAL)
                    .boolBlocked(false)
                    .quizStreak(0)
                    .boolActive(true)
                    .schoolId(1)
                    .build();
            CustomUserDetails mockUserDetails = new CustomUserDetails(mockUser);
            Authentication mockAuthentication = new UsernamePasswordAuthenticationToken(mockUserDetails, null,
                    Collections.emptyList());
            Jwt newMockJwt = Jwt.builder()
                    .accessToken("new-acc")
                    .refreshToken("new-ref")
                    .build();

            given(jwtTokenProvider.validateToken(refreshToken)).willReturn(true);
            given(jwtTokenProvider.getSubject(refreshToken)).willReturn(userUuid);
            given(customUserDetailsService.loadUserByUsername(userUuid)).willReturn(mockUserDetails);
            given(authRepository.findRefreshTokenByUserUuid(userUuid)).willReturn(Optional.of(refreshToken));
            doReturn(newMockJwt).when(jwtTokenProvider).generateJwt(any(Authentication.class));

            // when
            Jwt result = authService.reissueToken(refreshToken);

            // then
            assertThat(result).isNotNull();
            assertThat(result.getAccessToken()).isEqualTo("new-acc");
            verify(authRepository, times(1)).saveRefreshToken(eq(userUuid), eq("new-ref"));
        }

        @Test
        @DisplayName("실패 - 유효하지 않은 토큰")
        void 토큰_재발급_실패_유효하지_않은_토큰() {
            // given
            String invalidToken = "invalid-token";
            given(jwtTokenProvider.validateToken(invalidToken)).willReturn(false);

            // when & then
            assertThatThrownBy(() -> authService.reissueToken(invalidToken))
                    .isInstanceOf(BusinessException.class)
                    .hasFieldOrPropertyWithValue("errorCode", REFRESH_TOKEN_INVALID);
        }

        @Test
        @DisplayName("실패 - 저장소에 없는 토큰")
        void 토큰_재발급_실패_저장소에_없는_토큰() {
            // given
            String unseenToken = "unseen-token";
            String userUuid = "a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11";
            // Create a mock User and CustomUserDetails
            User mockUser = User.builder()
                    .uuid(UUID.fromString(userUuid))
                    .name("Test User")
                    .email("test@example.com")
                    .nickname("testuser")
                    .password("encodedPassword")
                    .grade(1)
                    .className("1")
                    .imageUrl(null)
                    .ssal(0)
                    .accumulatedSsal(0)
                    .provider(Provider.LOCAL)
                    .boolBlocked(false)
                    .quizStreak(0)
                    .boolActive(true)
                    .schoolId(1)
                    .build();
            CustomUserDetails mockUserDetails = new CustomUserDetails(mockUser);

            given(jwtTokenProvider.validateToken(unseenToken)).willReturn(true);
            given(jwtTokenProvider.getSubject(unseenToken)).willReturn(userUuid);
            given(customUserDetailsService.loadUserByUsername(userUuid)).willReturn(mockUserDetails);
            given(authRepository.findRefreshTokenByUserUuid(userUuid)).willReturn(Optional.empty());

            // when & then
            assertThatThrownBy(() -> authService.reissueToken(unseenToken))
                    .isInstanceOf(BusinessException.class)
                    .hasFieldOrPropertyWithValue("errorCode", REFRESH_TOKEN_INVALID);
        }

        @Test
        @DisplayName("실패 - 저장된 토큰과 불일치")
        void 토큰_재발급_실패_저장된_토큰과_불일치() {
            // given
            String requestToken = "request-token";
            String storedToken = "stored-token";
            String userUuid = "a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11";
            // Create a mock User and CustomUserDetails
            User mockUser = User.builder()
                    .uuid(UUID.fromString(userUuid))
                    .name("Test User")
                    .email("test@example.com")
                    .nickname("testuser")
                    .password("encodedPassword")
                    .grade(1)
                    .className("1")
                    .imageUrl(null)
                    .ssal(0)
                    .accumulatedSsal(0)
                    .provider(Provider.LOCAL)
                    .boolBlocked(false)
                    .quizStreak(0)
                    .boolActive(true)
                    .schoolId(1)
                    .build();
            CustomUserDetails mockUserDetails = new CustomUserDetails(mockUser);

            given(jwtTokenProvider.validateToken(requestToken)).willReturn(true);
            given(jwtTokenProvider.getSubject(requestToken)).willReturn(userUuid);
            given(customUserDetailsService.loadUserByUsername(userUuid)).willReturn(mockUserDetails);
            given(authRepository.findRefreshTokenByUserUuid(userUuid)).willReturn(Optional.of(storedToken));

            // when & then
            assertThatThrownBy(() -> authService.reissueToken(requestToken))
                    .isInstanceOf(BusinessException.class)
                    .hasFieldOrPropertyWithValue("errorCode", REFRESH_TOKEN_INVALID);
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
