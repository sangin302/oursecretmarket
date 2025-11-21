package com.a306.osm.domain.auth.jwt;

import com.a306.osm.global.annotation.Sensitive;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class Jwt {

    @Sensitive
    private String accessToken;
    @Sensitive
    private String refreshToken;
}
