package com.a306.osm.global.dto.response;


import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.constants.SuccessCode;
import org.springframework.http.ResponseEntity;

public class ApiResponseFactory {

    public static <T> ResponseEntity<SuccessResponse<T>> success(final SuccessCode successCode,
                                                                 T data) {
        return ResponseEntity.status(successCode.getStatus()).body(
                SuccessResponse.of(successCode, data));
    }

    public static ResponseEntity<?> success(final SuccessCode successCode) {
        return ResponseEntity.status(successCode.getStatus())
                .body(SuccessResponse.of(successCode));
    }

    public static <T> ResponseEntity<ErrorResponse<T>> fail(final ErrorCode errorCode,
                                                            T data) {
        return ResponseEntity.status(errorCode.getStatus()).body(
                ErrorResponse.of(errorCode, data));
    }

    public static ResponseEntity<?> fail(final ErrorCode errorCode) {
        return ResponseEntity.status(errorCode.getStatus())
                .body(ErrorResponse.of(errorCode));
    }
}
