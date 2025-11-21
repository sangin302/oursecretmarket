package com.a306.osm.domain.auth.model;

import com.a306.osm.domain.user.entity.User;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.UUID;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;

@Getter
public class CustomUserDetails implements UserDetails, OAuth2User {

    private final User user; // 실제 User 엔티티
    private final UUID uuid; // Spring Security에서 사용할 사용자 식별자 (UUID)
    private final String password; // Spring Security에서 사용할 비밀번호
    private Map<String, Object> attributes;    // 추가 정보들을 담는 map (예: OAuth2.0 인증 정보, 카카오톡 사용자 정보 등)

    public CustomUserDetails(final User user) {
        this.user = user;
        this.uuid = user.getUuid();
        this.password = user.getPassword();
    }

    public CustomUserDetails(final User user, final Map<String, Object> attributes) {
        this.user = user;
        this.uuid = user.getUuid();
        this.password = user.getPassword();
        this.attributes = attributes;
    }

    @Override
    public Map<String, Object> getAttributes() {
        return attributes;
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

    @Override
    public String getName() {
        return user.getName();
    }

    public Integer getUserId() {
        return user.getId();
    }
}
