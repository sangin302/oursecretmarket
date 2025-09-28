package com.a306.osm.global.dto.response;


import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.constants.SuccessCode;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;

public class ApiResponseFactory {

    public static <T> ResponseEntity<SuccessResponse<T>> success(final SuccessCode successCode,
                                                                 T data) {
        return ResponseEntity.status(successCode.getStatus()).body(
                SuccessResponse.of(successCode, data));
    }

    // @formatter:off
    /**
     * SuccessResponse를 반환하고, 제네릭 타입으로 Void를 사용합니다.
     * 이는 데이터를 전달하지 않을 때 사용하는 것을 의미합니다.
     *
     * @param successCode 성공 코드
     * @return SuccessResponse 객체
     */
    // @formatter:on
    public static ResponseEntity<SuccessResponse<Void>> success(final SuccessCode successCode) {
        return ResponseEntity.status(successCode.getStatus())
                .body(SuccessResponse.of(successCode));
    }

    public static <T> ResponseEntity<SuccessResponse<T>> success(final SuccessCode successCode, T data, final ResponseCookie cookie) {
        return ResponseEntity.status(successCode.getStatus())
            .header(HttpHeaders.SET_COOKIE, cookie.toString())
            .body(SuccessResponse.of(successCode, data));
    }

    public static ResponseEntity<SuccessResponse<Void>> success(final SuccessCode successCode, final ResponseCookie cookie) {
        return ResponseEntity.status(successCode.getStatus())
            .header(HttpHeaders.SET_COOKIE, cookie.toString())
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
