package com.a306.osm.global.exception;

import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.dto.response.BaseResponse;
import com.a306.osm.global.dto.response.ErrorResponse;
import com.a306.osm.global.dto.response.ValidationErrorDetail;
import com.a306.osm.global.dto.response.ValidationErrorResponse;
import com.a306.osm.global.utils.PathUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.util.StringUtils;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 전역 예외 핸들러 - 서비스 전체에서 발생하는 예외를 일관된 형식으로 처리한다.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final String LOG_PREFIX = "[Prometheus(GlobalExceptionHandler)]";

    /**
     * 전역 비즈니스 예외 처리
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<BaseResponse> handleBusinessException(final BusinessException e) {
        return buildErrorResponse(e.getErrorCode(), e.getDetails());
    }

    /**
     * @Valid, @Validated 유효성 검증 실패 처리
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<BaseResponse> handleMethodArgumentNotValidException(
            final MethodArgumentNotValidException e, final HttpServletRequest request) {

        List<FieldError> fieldErrors = e.getBindingResult().getFieldErrors();
        List<ValidationErrorDetail> validationErrorDetails = getValidationErrorDetails(fieldErrors);

        return buildErrorResponse(ErrorCode.VALIDATION_ERROR,
                new ValidationErrorResponse(request.getRequestURI(), validationErrorDetails));
    }

    /**
     * URI 파라미터 등의 제약조건 검증 실패 처리
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<BaseResponse> handleConstraintViolationException(
            final ConstraintViolationException e) {
        var details = extractConstraintViolations(e);
        return buildErrorResponse(ErrorCode.VALIDATION_ERROR, details);
    }

    /**
     * 잘못된 JSON 형식 등 본문 파싱 실패
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<BaseResponse> handleInvalidFormat(final HttpMessageNotReadableException e) {
        return buildErrorResponse(ErrorCode.INVALID_FORMAT);
    }

    /**
     * 허용되지 않은 HTTP 메서드 요청 처리
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<BaseResponse> handleMethodNotAllowed(
            final HttpRequestMethodNotSupportedException e) {
        return buildErrorResponse(ErrorCode.METHOD_NOT_ALLOWED);
    }

    /**
     * NoResourceFoundException 처리 - 정적 리소스를 찾을 수 없을 때
     */
    @ExceptionHandler(org.springframework.web.servlet.resource.NoResourceFoundException.class)
    public ResponseEntity<BaseResponse> handleNoResourceFoundException(
            final org.springframework.web.servlet.resource.NoResourceFoundException e,
            final HttpServletRequest request) {

        String errorMessage = String.format("리소스를 찾을 수 없습니다: %s", request.getRequestURI());
        log.error("{} NoResourceFoundException 발생:", LOG_PREFIX);
        log.error("  - 요청 URI: {}", request.getRequestURI());
        log.error("  - 리소스 경로: {}", e.getResourcePath());
        log.error("  - HTTP 메서드: {}", e.getHttpMethod());

        // Actuator 경로인 경우 더 상세한 정보 제공
        if (request.getRequestURI().contains("/actuator/")) {
            errorMessage = String.format(
                "Actuator 엔드포인트 오류: %s - Management 포트가 분리되어 있거나 엔드포인트가 비활성화되었을 수 있습니다.",
                request.getRequestURI()
            );
            log.error("  - 가능한 원인: MANAGEMENT_SERVER_PORT 환경변수로 인한 포트 분리");
            log.error("  - 해결방법: MANAGEMENT_SERVER_PORT 환경변수 제거 또는 management.server.port 설정 확인");
        }

        return buildErrorResponse(ErrorCode.RESOURCE_NOT_FOUND, errorMessage);
    }

    /**
     * 정의되지 않은 모든 예외 처리
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<BaseResponse> handleUncaughtException(final Exception e, final HttpServletRequest request) {
        // 상세한 오류 정보 로깅
        Throwable rootCause = getRootCause(e);
        String detailMessage = String.format(
            "예외 타입: %s, 원인: %s",
            e.getClass().getSimpleName(),
            rootCause.getMessage() != null ? rootCause.getMessage() : "알 수 없음"
        );

        log.error("{} 처리되지 않은 예외 발생:", LOG_PREFIX);
        log.error("  - URI: {}", request.getRequestURI());
        log.error("  - Method: {}", request.getMethod());
        log.error("  - Exception Type: {}", e.getClass().getName());
        log.error("  - Exception Message: {}", e.getMessage());
        log.error("  - Root Cause Type: {}", rootCause.getClass().getName());
        log.error("  - Root Cause Message: {}", rootCause.getMessage());

        // Actuator 엔드포인트인 경우 추가 정보
        if (isActuatorEndpoint(request.getRequestURI())) {
            log.error("  - Actuator 엔드포인트 오류입니다.");
            log.error("  - 환경변수 MANAGEMENT_SERVER_PORT 확인이 필요합니다.");
            detailMessage = "Actuator 엔드포인트 접근 오류: " + detailMessage;
        }

        // 디버그 모드에서는 스택 트레이스 출력
        if (log.isDebugEnabled()) {
            log.error("  - Full Stack Trace:", e);
        } else {
            // 프로덕션에서도 중요한 스택 트레이스 일부 출력
            StackTraceElement[] stackTrace = e.getStackTrace();
            if (stackTrace.length > 0) {
                log.error("  - 오류 발생 위치: {}", stackTrace[0]);
            }
        }

        // 프로덕션 환경에서도 더 상세한 오류 메시지 제공
        return buildErrorResponse(ErrorCode.INTERNAL_SERVER_ERROR, detailMessage);
    }

    /**
     * Actuator 엔드포인트 여부 확인
     */
    private boolean isActuatorEndpoint(String requestUri) {
        return StringUtils.hasText(requestUri) && requestUri.startsWith("/actuator/");
    }

    /**
     * 예외의 근본 원인을 찾는다
     */
    private Throwable getRootCause(Throwable throwable) {
        Throwable rootCause = throwable;
        while (rootCause.getCause() != null && rootCause.getCause() != rootCause) {
            rootCause = rootCause.getCause();
        }
        return rootCause;
    }

    /**
     * 필드 오류를 ValidationErrorDetail 목록으로 변환한다.
     */
    private List<ValidationErrorDetail> getValidationErrorDetails(final List<FieldError> fieldErrors) {
        return fieldErrors.stream()
                .map(error -> {
                    String errorCodeString = error.getDefaultMessage();
                    ErrorCode errorCode = ErrorCode.safeValueOf(errorCodeString)
                            .orElse(ErrorCode.VALIDATION_ERROR);

                    return new ValidationErrorDetail(
                            error.getField(),
                            String.valueOf(error.getRejectedValue()),
                            errorCode.getCode(),
                            errorCode.getMessage()
                    );
                })
                .toList();
    }

    /**
     * 에러 응답 공통 생성 로직 - details 포함
     */
    private ResponseEntity<BaseResponse> buildErrorResponse(final ErrorCode code, final Object details) {
        var body = ErrorResponse.of(code.getCode(), code.getMessage(), code.getStatus(), details);
        return ResponseEntity.status(code.getStatus()).body(body);
    }

    /**
     * 에러 응답 공통 생성 로직 - details 없음
     */
    private ResponseEntity<BaseResponse> buildErrorResponse(final ErrorCode code) {
        var body = ErrorResponse.of(code.getCode(), code.getMessage(), code.getStatus());
        return ResponseEntity.status(code.getStatus()).body(body);
    }

    /**
     * 제약조건 위반 오류 메시지 추출
     */
    private Map<String, String> extractConstraintViolations(final ConstraintViolationException e) {
        return e.getConstraintViolations()
                .stream()
                .collect(Collectors.toMap(
                        violation -> PathUtils.extractLeafProperty(violation.getPropertyPath().toString()),
                        ConstraintViolation::getMessage,
                        (first, second) -> first
                ));
    }
}
