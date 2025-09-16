package com.a306.osm.domain.auth.oauth.service;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.auth.oauth.KakaoUserInfo;
import com.a306.osm.domain.auth.oauth.OAuth2UserInfo;
import com.a306.osm.domain.user.entity.Provider;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.domain.user.repository.UserRepository;
import java.util.UUID;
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

        User user = userRepository.findByProviderAndProviderId(provider, oAuth2UserInfo.getProviderId())
                .orElseGet(() -> createUser(oAuth2UserInfo, provider));

        log.info("{} User Created: {}", PREFIX, user);

        return new CustomUserDetails(user, oAuth2User.getAttributes());
    }

    private User createUser(final OAuth2UserInfo oAuth2UserInfo, final Provider provider) {
        String uniqueName = "user_" + UUID.randomUUID().toString().substring(0, 8);
        User user = User.builder()
                .uuid(UUID.randomUUID())
                .name(oAuth2UserInfo.getName())
                .email(oAuth2UserInfo.getEmail())
                .nickname(uniqueName)
                .provider(provider)
                .providerId(oAuth2UserInfo.getProviderId())
                .imageUrl(oAuth2UserInfo.getImageUrl())
                .grade(0)
                .className("")
                .ssal(0)
                .accumulatedSsal(0)
                .boolBlocked(false)
                .quizStreak(0)
                .boolActive(true)
                .schoolId(0)
                .build();
        return userRepository.save(user);
    }
}
