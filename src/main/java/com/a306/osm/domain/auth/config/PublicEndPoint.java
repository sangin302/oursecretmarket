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

    // users
    USERS("/api/users"),
    USERS_SCHOOLS("/api/users/schools/**");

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
