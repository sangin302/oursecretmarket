package com.a306.osm.domain.auth.oauth;

import com.a306.osm.domain.user.entity.Provider;
import java.util.Map;
import lombok.Getter;

@Getter
public abstract class OAuth2UserInfo {
    protected Map<String, Object> attributes;

    public OAuth2UserInfo(Map<String, Object> attributes) {
        this.attributes = attributes;
    }

    public abstract String getProviderId();

    public abstract Provider getProvider();

    public abstract String getEmail();

    public abstract String getName();

    public abstract String getImageUrl();
}
