package com.a306.osm.infra;

import java.time.LocalDateTime;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
public class HealthCheckController {
    @GetMapping("/")
    public Map<String, Object> home() {
        return Map.of(
                "message", "Welcome to fintech-osm API",
                "timestamp", LocalDateTime.now(),
                "version", getClass().getPackage().getImplementationVersion(),
                "java", System.getProperty("java.version")
        );
    }

    @GetMapping("/health-check")
    public Map<String, String> healthCheck() {
        return Map.of("status", "healthy");
    }

    @GetMapping("/test/actuator-debug")
    public Map<String, Object> testActuatorDebug() {
        log.info("ActuatorDebug: 테스트 엔드포인트 호출됨");
        return Map.of(
                "message", "Actuator routing test - 일반 컨트롤러는 정상 작동",
                "timestamp", LocalDateTime.now(),
                "status", "OK",
                "routing", "Spring MVC Controller"
        );
    }

    @GetMapping("/test/routing-debug")
    public Map<String, Object> testRoutingDebug() {
        log.info("RoutingDebug: 라우팅 테스트 엔드포인트 호출됨");
        return Map.of(
                "message", "Spring MVC 라우팅 정상 작동 확인",
                "timestamp", LocalDateTime.now(),
                "handlerType", "RestController",
                "note", "이 엔드포인트가 작동하면 Spring MVC는 정상"
        );
    }
}
