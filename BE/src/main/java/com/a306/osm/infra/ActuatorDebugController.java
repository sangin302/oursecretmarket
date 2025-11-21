package com.a306.osm.infra;

import jakarta.servlet.http.HttpServletRequest;
import java.lang.management.ManagementFactory;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.actuate.autoconfigure.endpoint.web.WebEndpointProperties;
import org.springframework.boot.actuate.endpoint.web.PathMappedEndpoints;
import org.springframework.boot.actuate.endpoint.web.servlet.WebMvcEndpointHandlerMapping;
import org.springframework.boot.autoconfigure.web.ServerProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

/**
 * Actuator 및 시스템 설정 디버깅을 위한 컨트롤러
 * 프로덕션에서 문제 해결을 위한 상세 정보 제공
 */
@Slf4j
@RestController
@RequestMapping("/debug")
@RequiredArgsConstructor
public class ActuatorDebugController {

    private final ApplicationContext applicationContext;
    private final Environment environment;
    private final ServerProperties serverProperties;

    /**
     * 시스템 전체 디버깅 정보 제공
     */
    @GetMapping("/system")
    public Map<String, Object> getSystemDebugInfo(HttpServletRequest request) {
        Map<String, Object> debugInfo = new HashMap<>();

        // 1. 서버 포트 정보
        Map<String, Object> portInfo = new HashMap<>();
        portInfo.put("server.port", environment.getProperty("server.port", "8080"));
        portInfo.put("management.server.port", environment.getProperty("management.server.port", "same as server.port"));
        portInfo.put("actual_server_port", request.getLocalPort());
        portInfo.put("SERVER_PORT_env", System.getenv("SERVER_PORT"));
        portInfo.put("MANAGEMENT_SERVER_PORT_env", System.getenv("MANAGEMENT_SERVER_PORT"));
        debugInfo.put("ports", portInfo);

        // 2. Actuator 설정 정보
        Map<String, Object> actuatorConfig = new HashMap<>();
        actuatorConfig.put("base-path", environment.getProperty("management.endpoints.web.base-path", "/actuator"));
        actuatorConfig.put("exposure.include", environment.getProperty("management.endpoints.web.exposure.include", ""));
        actuatorConfig.put("exposure.exclude", environment.getProperty("management.endpoints.web.exposure.exclude", ""));
        actuatorConfig.put("prometheus.enabled", environment.getProperty("management.endpoint.prometheus.enabled", "true"));
        actuatorConfig.put("health.enabled", environment.getProperty("management.endpoint.health.enabled", "true"));
        actuatorConfig.put("metrics.enabled", environment.getProperty("management.endpoint.metrics.enabled", "true"));
        debugInfo.put("actuator_config", actuatorConfig);

        // 3. Handler Mapping 정보
        Map<String, Object> handlerMappings = new HashMap<>();
        applicationContext.getBeansOfType(HandlerMapping.class).forEach((name, mapping) -> {
            Map<String, Object> mappingInfo = new HashMap<>();
            mappingInfo.put("class", mapping.getClass().getSimpleName());
            mappingInfo.put("order", mapping instanceof org.springframework.core.Ordered ?
                ((org.springframework.core.Ordered) mapping).getOrder() : "N/A");

            // RequestMappingHandlerMapping의 경우 매핑된 엔드포인트 수 표시
            if (mapping instanceof RequestMappingHandlerMapping) {
                RequestMappingHandlerMapping rmhm = (RequestMappingHandlerMapping) mapping;
                mappingInfo.put("mapped_methods", rmhm.getHandlerMethods().size());

                // Actuator 관련 매핑만 필터링
                Map<String, String> actuatorMappings = rmhm.getHandlerMethods().entrySet().stream()
                    .filter(entry -> entry.getKey().toString().contains("actuator"))
                    .collect(Collectors.toMap(
                        entry -> entry.getKey().toString(),
                        entry -> entry.getValue().toString(),
                        (v1, v2) -> v1,
                        TreeMap::new
                    ));
                if (!actuatorMappings.isEmpty()) {
                    mappingInfo.put("actuator_endpoints", actuatorMappings);
                }
            }

            // WebMvcEndpointHandlerMapping 확인 (Actuator 전용)
            if (mapping instanceof WebMvcEndpointHandlerMapping) {
                WebMvcEndpointHandlerMapping wehm = (WebMvcEndpointHandlerMapping) mapping;
                mappingInfo.put("actuator_handler", true);
                mappingInfo.put("endpoint_count", wehm.getHandlerMethods().size());

                // 실제 매핑된 Actuator 엔드포인트 목록
                Map<String, String> endpoints = wehm.getHandlerMethods().entrySet().stream()
                    .collect(Collectors.toMap(
                        entry -> entry.getKey().toString(),
                        entry -> entry.getValue().getMethod().getName(),
                        (v1, v2) -> v1,
                        TreeMap::new
                    ));
                mappingInfo.put("endpoints", endpoints);
            }

            handlerMappings.put(name, mappingInfo);
        });
        debugInfo.put("handler_mappings", handlerMappings);

        // 4. Actuator Beans 존재 여부
        Map<String, Boolean> actuatorBeans = new HashMap<>();
        actuatorBeans.put("webMvcEndpointHandlerMapping",
            applicationContext.containsBean("webMvcEndpointHandlerMapping"));
        actuatorBeans.put("pathMappedEndpoints",
            applicationContext.containsBean("pathMappedEndpoints"));
        actuatorBeans.put("webEndpointProperties",
            applicationContext.containsBean("webEndpointProperties"));
        actuatorBeans.put("prometheusEndpoint",
            applicationContext.containsBean("prometheusEndpoint"));
        actuatorBeans.put("healthEndpoint",
            applicationContext.containsBean("healthEndpoint"));
        debugInfo.put("actuator_beans", actuatorBeans);

        // 5. 프로파일 정보
        debugInfo.put("active_profiles", environment.getActiveProfiles());

        // 6. JVM 정보
        Map<String, Object> jvmInfo = new HashMap<>();
        jvmInfo.put("java_version", System.getProperty("java.version"));
        jvmInfo.put("jvm_name", System.getProperty("java.vm.name"));
        jvmInfo.put("heap_size_mb", ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed() / 1024 / 1024);
        debugInfo.put("jvm", jvmInfo);

        return debugInfo;
    }

    /**
     * Actuator 엔드포인트 접근 테스트
     */
    @GetMapping("/actuator-test")
    public Map<String, Object> testActuatorAccess() {
        Map<String, Object> result = new HashMap<>();

        // Management 포트 확인
        String managementPort = environment.getProperty("management.server.port");
        String serverPort = environment.getProperty("server.port", "8080");

        result.put("management_port_configured", managementPort != null);
        result.put("management_port", managementPort != null ? managementPort : serverPort);
        result.put("server_port", serverPort);
        result.put("ports_separated", managementPort != null && !managementPort.equals(serverPort));

        // Actuator base path
        String basePath = environment.getProperty("management.endpoints.web.base-path", "/actuator");
        result.put("actuator_base_path", basePath);

        // 실제 엔드포인트 URL
        String actualPort = managementPort != null ? managementPort : serverPort;
        result.put("expected_urls", Map.of(
            "health", "http://localhost:" + actualPort + basePath + "/health",
            "prometheus", "http://localhost:" + actualPort + basePath + "/prometheus",
            "metrics", "http://localhost:" + actualPort + basePath + "/metrics"
        ));

        // PathMappedEndpoints 정보 (실제 등록된 Actuator 엔드포인트)
        try {
            PathMappedEndpoints pathMappedEndpoints = applicationContext.getBean(PathMappedEndpoints.class);
            result.put("registered_endpoints", pathMappedEndpoints.getAllPaths());
        } catch (Exception e) {
            result.put("registered_endpoints", "PathMappedEndpoints bean not found: " + e.getMessage());
        }

        // WebEndpointProperties 정보
        try {
            WebEndpointProperties props = applicationContext.getBean(WebEndpointProperties.class);
            result.put("web_endpoint_properties", Map.of(
                "basePath", props.getBasePath(),
                "exposure", props.getExposure()
            ));
        } catch (Exception e) {
            result.put("web_endpoint_properties", "Not found: " + e.getMessage());
        }

        return result;
    }

    /**
     * 현재 요청이 어떻게 라우팅되는지 확인
     */
    @GetMapping("/routing-test")
    public Map<String, Object> testRouting(HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();

        result.put("request_uri", request.getRequestURI());
        result.put("context_path", request.getContextPath());
        result.put("servlet_path", request.getServletPath());
        result.put("path_info", request.getPathInfo());
        result.put("local_port", request.getLocalPort());
        result.put("server_name", request.getServerName());

        // 현재 활성화된 HandlerMapping 순서
        Map<String, Integer> handlerOrder = new TreeMap<>();
        applicationContext.getBeansOfType(HandlerMapping.class).forEach((name, mapping) -> {
            if (mapping instanceof org.springframework.core.Ordered) {
                handlerOrder.put(name, ((org.springframework.core.Ordered) mapping).getOrder());
            }
        });
        result.put("handler_mapping_order", handlerOrder);

        return result;
    }

    /**
     * 환경변수 전체 덤프 (민감정보 마스킹)
     */
    @GetMapping("/env")
    public Map<String, String> getEnvironmentVariables() {
        return System.getenv().entrySet().stream()
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> {
                    String key = entry.getKey().toLowerCase();
                    if (key.contains("password") || key.contains("secret") || key.contains("key")) {
                        return "***MASKED***";
                    }
                    return entry.getValue();
                },
                (v1, v2) -> v1,
                TreeMap::new
            ));
    }
}