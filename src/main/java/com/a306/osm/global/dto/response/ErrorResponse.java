package com.a306.osm.global.dto.response;

import static com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL;

import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.utils.TimestampUtils;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE) // 생성 일관성 유지 및 필드 검증을 위해 builder 접근 제한
public record ErrorResponse<T>(
        @NotNull String code,
        @NotNull String message,
        @NotNull int status,
        @JsonInclude(NON_NULL) T data, // 추가 에러 상세 정보 (null인 경우 JSON에서 제외)
        @NotNull String timestamp
) implements BaseResponse {

    public static <T> ErrorResponse<T> of(final String code, final String message, final int status, final T details) {
        return ErrorResponse.<T>builder()
                .code(code)
                .message(message)
                .status(status)
                .data(details)
                .timestamp(TimestampUtils.now())
                .build();
    }

    public static ErrorResponse<?> of(final String code, final String message, final int status) {
        return ErrorResponse.builder()
                .code(code)
                .message(message)
                .status(status)
                .timestamp(TimestampUtils.now())
                .build();
    }

    public static <T> ErrorResponse<T> of(final ErrorCode errorCode, final T data) {
        return ErrorResponse.<T>builder()
                .code(errorCode.getCode())
                .message(errorCode.getMessage())
                .status(errorCode.getStatus())
                .data(data)
                .timestamp(TimestampUtils.now())
                .build();
    }

    public static <T> ErrorResponse<T> of(final ErrorCode errorCode) {
        return ErrorResponse.<T>builder()
                .code(errorCode.getCode())
                .message(errorCode.getMessage())
                .status(errorCode.getStatus())
                .timestamp(TimestampUtils.now())
                .build();
    }
}
