package com.a306.osm.domain.auth.config;

import java.util.Arrays;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum PublicEndPoint {
    // h2
    H2_CONSOLE("/h2-console/**"),

    // swagger
    SWAGGER_UI("/swagger-ui/**"),
    SWAGGER_DOCS("/v3/api-docs/**"),
    SWAGGER_RESOURCES("/swagger-resources/**"),
    SWAGGER_WEBJARS("/webjars/**"),

    // health-check
    HEALTH_CHECK("/health-check"),

    // actuator
    ACTUATOR_HEALTH("/actuator/prometheus"),

    // auth
    AUTH_SIGN_IN("/api/auth/sign-in"),
    AUTH_TOKEN("/api/auth/token"),

    // kakao
    KAKAO_LOGIN("/api/auth/sigin-in/kakao"),
    KAKAO_CALLBACK("/api/auth/kakao/callback"),

    // users
    USERS_SIGNUP("/api/users"),
    USERS_EMAIL_CHECK("/api/users/emails"),
    USERS_NICKNAME_CHECK("/api/users/nicknames"),
    USERS_SCHOOLS("/api/users/schools/**"),
    // Todo: 추후 CDN 변경
    // USERS_PROFILE_IMAGE_UPLOAD_URL("/api/users/profile-image/upload-url"),

    // products (public endpoints)
    PRODUCTS_LIST("/api/products/**"),
    PRODUCTS_SEARCH("/api/products/search"),
    PRODUCTS_DETAIL("/api/products/{productId}"),
    PRODUCTS_CATEGORIES("/api/products/categories");

    private final String path;

    public static boolean isPublicEndpoint(String path) {
        return Arrays.stream(values()).anyMatch(endpoint -> endpoint.path.equals(path));
    }

    public static String[] getPublicEndpoints() {
        return Arrays.stream(values())
                .map(endpoint -> endpoint.path)
                .toArray(String[]::new);
    }
}
