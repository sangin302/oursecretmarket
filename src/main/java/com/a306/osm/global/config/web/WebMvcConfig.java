package com.a306.osm.global.config.web;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 설정 클래스
 * 정적 리소스 핸들러 및 웹 관련 설정을 담당한다.
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /**
     * 정적 리소스 핸들러 설정
     * Actuator 엔드포인트가 정적 리소스로 처리되지 않도록 명시적으로 정적 리소스 경로를 제한한다.
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 정적 리소스를 /static/** 경로로만 제한
        // 이렇게 하면 /actuator/** 경로가 정적 리소스 핸들러에 의해 처리되지 않음
        registry.addResourceHandler("/static/**")
                .addResourceLocations("classpath:/static/")
                .setCachePeriod(3600);  // 1시간 캐시

        // 추가적인 정적 리소스 경로가 필요한 경우 아래에 추가
        registry.addResourceHandler("/public/**")
                .addResourceLocations("classpath:/public/")
                .setCachePeriod(3600);
    }
}