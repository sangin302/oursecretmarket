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

    // auth
    AUTH_SIGN_IN("/api/auth/sign-in"),
    AUTH_TOKEN("/api/auth/token"),

    // kakao
    OAUTH("/oauth2/**"),
    KAKAO_LOGIN("/api/auth/sign-in/kakao"),
    KAKAO_CALLBACK("/api/auth/kakao/callback"),

    // users
    USERS_SIGNUP("/api/users"),
    USERS_EMAIL_CHECK("/api/users/emails"),
    USERS_NICKNAME_CHECK("/api/users/nicknames"),
    USERS_SCHOOLS("/api/users/schools"),
    // Todo: 추후 CDN 변경
    // USERS_PROFILE_IMAGE_UPLOAD_URL("/api/users/profile-image/upload-url")

    // FAQ
    FAQ_CHATBOT("/api/faq/chatbot"),

    // ACUTUATOR
    PROMETHEUS("/actuator/prometheus"),
    ACTUATOR_HEALTH("/actuator/health"),
    ACTUATOR_INFO("/actuator/info"),
    ACTUATOR_METRICS("/actuator/metrics"),
    ACTUATOR_METRICS_ANY("/actuator/metrics/**"),

    // DEBUG (프로덕션 디버깅용 - 배포 후 제거 예정)
    DEBUG_SYSTEM("/debug/system"),
    DEBUG_ACTUATOR("/debug/actuator-test"),
    DEBUG_ROUTING("/debug/routing-test"),
    DEBUG_ENV("/debug/env"),
    DEBUG_ALL("/debug/**"),

    // 루트 경로
    ROOT("/");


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
