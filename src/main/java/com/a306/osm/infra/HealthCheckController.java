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
                "message", "Welcome to fintech-osm APIs",
                "timestamp", LocalDateTime.now(),
                "version", getClass().getPackage().getImplementationVersion(),
                "java", System.getProperty("java.version")
        );
    }

    @GetMapping("/health-check")
    public Map<String, String> healthCheck() {
        return Map.of("status", "healthy");
    }
}
