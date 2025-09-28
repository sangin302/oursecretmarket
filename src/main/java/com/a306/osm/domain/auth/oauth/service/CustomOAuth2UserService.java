package com.a306.osm.domain.auth.oauth.service;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.auth.oauth.KakaoUserInfo;
import com.a306.osm.domain.auth.oauth.OAuth2UserInfo;
import com.a306.osm.domain.user.entity.Provider;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.domain.user.repository.UserRepository;
import com.a306.osm.global.exception.NewUserAuthenticationException;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private static final String PREFIX = "[CustomOAuth2UserService]";

    private final UserRepository userRepository;

    @Override
    public OAuth2User loadUser(final OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        log.info("{} Start. provider: {}", PREFIX, userRequest.getClientRegistration().getRegistrationId());

        OAuth2User oAuth2User = super.loadUser(userRequest);

        Provider provider = Provider.valueOf(userRequest.getClientRegistration().getRegistrationId().toUpperCase());
        final OAuth2UserInfo oAuth2UserInfo;

        if (provider == Provider.KAKAO) {
            oAuth2UserInfo = new KakaoUserInfo(oAuth2User.getAttributes());
            log.info("{} Kakao User Info: {}", PREFIX, oAuth2UserInfo);
        } else {
            log.error("{} Unsupported provider: {}", PREFIX, provider);
            throw new OAuth2AuthenticationException("Unsupported provider: " + provider);
        }

        // 1. Provider와 ProviderId로 사용자 조회
        Optional<User> userOptional = userRepository.findByProviderAndProviderId(provider,
                oAuth2UserInfo.getProviderId());

        User user;
        if (userOptional.isPresent()) {
            // 2. 이미 소셜 계정으로 가입된 경우
            user = userOptional.get();
            log.info("{} Existing social user found: {}", PREFIX, user.getEmail());
        } else {
            // 3. 소셜 계정 정보가 없는 경우, 이메일로 기존 계정 확인 (계정 연동)
            userOptional = userRepository.findByEmail(oAuth2UserInfo.getEmail());
            if (userOptional.isPresent()) {
                // 4. 이메일이 일치하는 기존 계정이 있는 경우 -> 계정 연동
                user = userOptional.get();
                user.updateOAuthInfo(provider, oAuth2UserInfo.getProviderId());
                log.info("{} Existing email user found. Linking account: {}", PREFIX, user.getEmail());
            } else {
                // 5. 진짜 신규 사용자인 경우
                log.info("{} New user detected. Throwing NewUserAuthenticationException.", PREFIX);
                throw new NewUserAuthenticationException("New user", oAuth2UserInfo);
            }
        }

        return new CustomUserDetails(user, oAuth2User.getAttributes());
    }
}
