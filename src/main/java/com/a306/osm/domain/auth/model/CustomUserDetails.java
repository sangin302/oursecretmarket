package com.a306.osm.domain.auth.model;

import com.a306.osm.domain.user.entity.User;
import java.util.Collection;
import java.util.Collections;
import java.util.UUID;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

@Getter
public class CustomUserDetails implements UserDetails {

    private final User user; // 실제 User 엔티티
    private final UUID uuid; // Spring Security에서 사용할 사용자 식별자 (UUID)
    private final String password; // Spring Security에서 사용할 비밀번호

    public CustomUserDetails(final User user) {
        this.user = user;
        this.uuid = user.getUuid();
        this.password = user.getPassword();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // 현재는 권한이 없으므로 빈 컬렉션 반환
        return Collections.emptyList();
    }

    @Override
    public String getPassword() {
        return this.password;
    }

    @Override
    public String getUsername() {
        return this.uuid.toString(); // Spring Security의 username으로 uuid를 사용
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // 계정 만료 여부 (true: 만료되지 않음)
    }

    @Override
    public boolean isAccountNonLocked() {
        return !user.isBoolBlocked();
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // 자격 증명(비밀번호) 만료 여부 (true: 만료되지 않음)
    }

    @Override
    public boolean isEnabled() {
        return user.isBoolActive(); // 계정 활성화 여부 (true: 활성화)
    }

    public Integer getUserId() {
        return user.getId();
    }
}
