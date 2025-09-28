package com.a306.osm.domain.auth.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import com.a306.osm.domain.user.entity.User;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("CustomUserDetails 단위 테스트")
class CustomUserDetailsTest {

    private final UUID testUuid = UUID.randomUUID();
    private final String testPassword = "password123!";
    @Mock
    private User user;
    private CustomUserDetails customUserDetails;

    @BeforeEach
    void setUp() {
        // given
        given(user.getUuid()).willReturn(testUuid);
        given(user.getPassword()).willReturn(testPassword);
        customUserDetails = new CustomUserDetails(user);
    }

    @Test
    void getUuid는_사용자의_UUID를_문자열로_반환한다() {
        // when
        String username = customUserDetails.getUsername();

        // then
        assertThat(username).isEqualTo(testUuid.toString());
    }

    @Test
    void getPassword_는_사용자의_비밀번호를_반환한다() {
        // when
        String password = customUserDetails.getPassword();

        // then
        assertThat(password).isEqualTo(testPassword);
    }

    @Test
    void getAuthorities는_비어_있는_컬렉션을_반환한다() {
        // when & then
        assertThat(customUserDetails.getAuthorities()).isNotNull().isEmpty();
    }

    @Test
    void isAccountNonLocked는_사용자가_차단되지_않았을_때_true를_반환한다() {
        // given
        given(user.isBoolBlocked()).willReturn(false);

        // when & then
        assertThat(customUserDetails.isAccountNonLocked()).isTrue();
    }

    @Test
    void isAccountNonLocked는_사용자가_차단되었을_때_false를_반환한다() {
        // given
        given(user.isBoolBlocked()).willReturn(true);

        // when & then
        assertThat(customUserDetails.isAccountNonLocked()).isFalse();
    }

    @Test
    void 사용자가_활성_상태일때_isEnabled는_true를_반환한다() {
        // given
        given(user.isBoolActive()).willReturn(true);

        // when & then
        assertThat(customUserDetails.isEnabled()).isTrue();
    }

    @Test
    void 사용자가_비활성_상태일_때_isEnabled는_false를_반환한다() {
        // given
        given(user.isBoolActive()).willReturn(false);

        // when & then
        assertThat(customUserDetails.isEnabled()).isFalse();
    }

    @Test
    void 계정과_자격증명은_항상_만료되지_않음_true_상태를_반환한다() {
        // when & then
        assertThat(customUserDetails.isAccountNonExpired()).isTrue();
        assertThat(customUserDetails.isCredentialsNonExpired()).isTrue();
    }
}
