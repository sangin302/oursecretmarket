package com.a306.osm.global.exception;

import com.a306.osm.domain.auth.oauth.OAuth2UserInfo;
import lombok.Getter;
import org.springframework.security.core.AuthenticationException;

/**
 * OAuth2 신규 회원일 경우, 추가 정보 입력을 위해 던지는 예외
 */
@Getter
public class NewUserAuthenticationException extends AuthenticationException {

    private final OAuth2UserInfo oAuth2UserInfo;

    public NewUserAuthenticationException(String msg, OAuth2UserInfo oAuth2UserInfo) {
        super(msg);
        this.oAuth2UserInfo = oAuth2UserInfo;
    }
}
