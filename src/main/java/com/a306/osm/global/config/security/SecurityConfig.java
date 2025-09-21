package com.a306.osm.global.config.security;

import com.a306.osm.domain.auth.config.PublicEndPoint;
import com.a306.osm.domain.auth.jwt.JwtAuthenticationFilter;
import com.a306.osm.domain.auth.jwt.JwtTokenProvider;
import com.a306.osm.domain.auth.oauth.handler.OAuth2AuthenticationFailureHandler;
import com.a306.osm.domain.auth.oauth.handler.OAuth2AuthenticationSuccessHandler;
import com.a306.osm.domain.auth.oauth.service.CustomOAuth2UserService;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;


@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private static final List<String> ALLOWED_ORIGIN_PATTERNS = List.of(
            "https://fintech-osm.store",
            "https://api.fintech-osm.store",
            "http://localhost:3000",
            "http://127.0.0.1:3000",
            "http://localhost:5173",
            "http://127.0.0.1:5173"
    );

    private final JwtTokenProvider jwtTokenProvider;
    private final CustomAuthenticationEntryPoint customAuthenticationEntryPoint;
    private final CustomAccessDeniedHandler customAccessDeniedHandler;
    private final CustomOAuth2UserService customOAuth2UserService;
    private final OAuth2AuthenticationSuccessHandler oAuth2AuthenticationSuccessHandler;
    private final OAuth2AuthenticationFailureHandler oAuth2AuthenticationFailureHandler;

    // PasswordEncoder Bean 등록
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // AuthenticationManager Bean 등록
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration)
            throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    // CORS 설정 Bean 등록
    // sse 통신을 위해 SSE 지원 헤더
    // /api/notifications/stream 엔드포인트에서 CORS 문제 해결을 위한 설정 추가
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // 허용할 도메인(서브도메인 포함) 및 로컬 개발 도메인 패턴
        configuration.setAllowedOriginPatterns(ALLOWED_ORIGIN_PATTERNS);
        // 허용할 메서드
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        // 허용/노출 헤더 (SSE 지원 헤더 포함)
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setExposedHeaders(List.of(
                "Authorization", "Location", "Content-Disposition",
                "Cache-Control", "Connection", "Content-Type", "Date",
                "Expires", "Pragma", "Server", "Set-Cookie"));
        // 자격 증명 허용 및 캐시 시간
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(Duration.ofHours(1));

        // Notification 도메인의 SSE(Server-Sent Events) 실시간 알림 기능 지원을 위한 CORS 설정 추가
        // /api/notifications/stream 엔드포인트에서 CORS 문제 해결을 위해 추가
        CorsConfiguration sseConfiguration = new CorsConfiguration();
        sseConfiguration.setAllowedOriginPatterns(ALLOWED_ORIGIN_PATTERNS);
        sseConfiguration.setAllowedMethods(Arrays.asList("GET", "OPTIONS"));
        sseConfiguration.setAllowedHeaders(List.of("*"));
        sseConfiguration.setExposedHeaders(List.of(
                "Authorization", "Content-Type", "Cache-Control", "Connection"));
        sseConfiguration.setAllowCredentials(true);
        sseConfiguration.setMaxAge(Duration.ofHours(1));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration); // 일반 API 경로 설정
        source.registerCorsConfiguration("/api/notifications/stream", sseConfiguration); // SSE 전용 설정
        return source;
    }

    // SecurityFilterChain Bean 등록
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.cors(cors -> cors.configurationSource(corsConfigurationSource())) // CORS 설정
                .csrf(AbstractHttpConfigurer::disable) // CSRF 비활성화
                .formLogin(AbstractHttpConfigurer::disable) // Form 로그인 비활성화
                .httpBasic(AbstractHttpConfigurer::disable) // HTTP Basic 인증 비활성화
                .sessionManagement(
                        session ->
                                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // 세션 사용 안함 (JWT 사용)
                .exceptionHandling(handler -> handler
                        .authenticationEntryPoint(customAuthenticationEntryPoint)
                        .accessDeniedHandler(customAccessDeniedHandler))
                .authorizeHttpRequests(authorize -> authorize
                        // 인증 없이 접근 허용하는 경로
                        .requestMatchers(PublicEndPoint.getPublicEndpoints()).permitAll()
                        // 그 외 모든 요청은 인증 필요
                        .anyRequest().authenticated())
                .oauth2Login(oauth2 -> oauth2
                        .redirectionEndpoint(redir -> redir.baseUri("/api/auth/sign-in/*"))
                        .userInfoEndpoint(userInfo -> userInfo.userService(customOAuth2UserService))
                        .successHandler(oAuth2AuthenticationSuccessHandler)
                        .failureHandler(oAuth2AuthenticationFailureHandler))
                // JWT 필터 추가
                .addFilterBefore(new JwtAuthenticationFilter(jwtTokenProvider),
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
