package com.a306.osm.domain.auth.service;

import static com.a306.osm.global.constants.ErrorCode.USER_NOT_FOUND;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

import com.a306.osm.domain.school.entity.School;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.domain.user.repository.UserRepository;
import com.a306.osm.global.exception.BusinessException;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;

@ExtendWith(MockitoExtension.class)
@DisplayName("CustomUserDetailsService 단위 테스트")
class CustomUserDetailsServiceTest {

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;

    @Mock
    private UserRepository userRepository;

    @Nested
    @DisplayName("사용자 정보 로드 (loadUserByUsername)")
    class LoadUserByUsername {

        @Test
        void 사용자_조회_성공() {
            // given
            String email = "test@test.com";
            UUID uuid = UUID.randomUUID();
            School school = School.builder().name("test").city("Test City").boolMiddle(true).build();
            User mockUser = User.builder()
                    .email(email)
                    .uuid(uuid)
                    .password("encoded_password")
                    .school(school)
                    .build();

            given(userRepository.findByEmail(email)).willReturn(Optional.of(mockUser));

            // when
            UserDetails userDetails = customUserDetailsService.loadUserByUsername(email);

            // then
            assertThat(userDetails).isNotNull();
            assertThat(userDetails.getUsername()).isEqualTo(uuid.toString());
            assertThat(userDetails.getPassword()).isEqualTo("encoded_password");
        }

        @Test
        void 사용자_조회_실패_존재하지_않는_이메일() {
            // given
            String email = "notfound@test.com";
            given(userRepository.findByEmail(email)).willReturn(Optional.empty());

            // when & then
            // UserDetailsService의 명세는 UsernameNotFoundException을 던지는 것이지만,
            // 현재 코드는 BusinessException을 던지므로, 그에 맞게 테스트합니다.
            assertThatThrownBy(() -> customUserDetailsService.loadUserByUsername(email))
                    .isInstanceOf(BusinessException.class)
                    .hasFieldOrPropertyWithValue("errorCode", USER_NOT_FOUND);
        }
    }
}
