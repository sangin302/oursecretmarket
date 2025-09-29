package com.a306.osm.global.config.web;

import org.springframework.boot.autoconfigure.web.servlet.WebMvcProperties;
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
        // Spring Boot 기본 정적 리소스 핸들러 비활성화하고 명시적으로 경로 지정
        // 이렇게 하면 /actuator/** 경로가 정적 리소스 핸들러에 의해 처리되지 않음

        // 정적 리소스를 명시적인 경로로만 제한
        registry.addResourceHandler("/static/**")
                .addResourceLocations("classpath:/static/")
                .setCachePeriod(3600);  // 1시간 캐시

        registry.addResourceHandler("/public/**")
                .addResourceLocations("classpath:/public/")
                .setCachePeriod(3600);

        registry.addResourceHandler("/css/**")
                .addResourceLocations("classpath:/static/css/")
                .setCachePeriod(3600);

        registry.addResourceHandler("/js/**")
                .addResourceLocations("classpath:/static/js/")
                .setCachePeriod(3600);

        registry.addResourceHandler("/images/**")
                .addResourceLocations("classpath:/static/images/")
                .setCachePeriod(3600);

        // Spring Boot 기본 정적 리소스 핸들러 비활성화
        // super.addResourceHandlers(registry)를 호출하지 않음으로써
        // 기본 /** 매핑이 생성되지 않아 /actuator/** 와 충돌하지 않음
    }
}