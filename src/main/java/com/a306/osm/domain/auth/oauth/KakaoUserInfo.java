package com.a306.osm.domain.auth.oauth;

import com.a306.osm.domain.user.entity.Provider;
import java.util.Map;
import java.util.Objects;

public class KakaoUserInfo extends OAuth2UserInfo {

    public KakaoUserInfo(Map<String, Object> attributes) {
        super(attributes);
    }

    @Override
    public String getProviderId() {
        return attributes.get("id").toString();
    }

    @Override
    public Provider getProvider() {
        return Provider.KAKAO;
    }

    @Override
    public String getEmail() {
        return (String) getKakaoAccount().get("email");
    }

    @Override
    public String getName() {
        Object name = getKakaoAccount().get("name");
        return name.toString();
    }

    @Override
    public String getImageUrl() {
        return getFromMap(getProfile(), "profile_image_url");
    }

    private Map<String, Object> getKakaoAccount() {
        return (Map<String, Object>) attributes.get("kakao_account");
    }

    private Map<String, Object> getProfile() {
        Map<String, Object> kakaoAccount = getKakaoAccount();
        return getFromMap(kakaoAccount, "profile");
    }

    private <T> T getFromMap(Map<String, Object> map, String key) {
        if (Objects.isNull(map)) {
            return null;
        }
        return (T) map.get(key);
    }
}
