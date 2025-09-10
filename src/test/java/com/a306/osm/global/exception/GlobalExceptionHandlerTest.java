package com.a306.osm.global.exception;

import static org.assertj.core.api.Assertions.assertThat;

import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.dto.response.BaseResponse;
import com.a306.osm.global.dto.response.ErrorResponse;
import com.a306.osm.global.dto.response.ValidationErrorDetail;
import com.a306.osm.global.dto.response.ValidationErrorResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private MockHttpServletRequest request;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
        request = new MockHttpServletRequest();
        request.setRequestURI("/test-path");
    }

    @Test
    void 유효성_에러_메시지가_ErrorCode에_존재하면_매핑되어야_한다() {
        // given
        BindingResult bindingResult = new BeanPropertyBindingResult(new Dummy(null), "dummy");
        bindingResult.rejectValue("email", "EMAIL_REQUIRED", "EMAIL_REQUIRED");

        MethodArgumentNotValidException exception = new MethodArgumentNotValidException(null, bindingResult);

        // when
        ResponseEntity<BaseResponse> response = handler.handleMethodArgumentNotValidException(exception, request);

        // then
        assertThat(response.getStatusCode().value()).isEqualTo(400);

        ErrorResponse<?> body = (ErrorResponse<?>) response.getBody();
        assertThat(body).isNotNull();
        assertThat(body.code()).isEqualTo(ErrorCode.VALIDATION_ERROR.getCode());

        assertThat(body.data()).isInstanceOf(ValidationErrorResponse.class);
        ValidationErrorResponse validationData = (ValidationErrorResponse) body.data();

        assertThat(validationData.path()).isEqualTo("/test-path");
        assertThat(validationData.errors()).hasSize(1);

        ValidationErrorDetail detail = validationData.errors().get(0);
        assertThat(detail.field()).isEqualTo("email");
        assertThat(detail.code()).isEqualTo(ErrorCode.EMAIL_REQUIRED.getCode());
        assertThat(detail.reason()).isEqualTo(ErrorCode.EMAIL_REQUIRED.getMessage());
        assertThat(detail.rejectedValue()).isEqualTo("null");
    }

    @Test
    void 유효성_에러_메시지가_ErrorCode에_존재하지_않는다면_매핑되지_않는다() {
        // given
        BindingResult bindingResult = new BeanPropertyBindingResult(new Dummy("test"), "dummy");
        String customErrorMessage = "이메일은 입력해야 하는데요.";
        bindingResult.rejectValue("email", "some.code", customErrorMessage);

        MethodArgumentNotValidException exception = new MethodArgumentNotValidException(null, bindingResult);

        // when
        ResponseEntity<BaseResponse> response = handler.handleMethodArgumentNotValidException(exception, request);

        // then
        assertThat(response.getStatusCode().value()).isEqualTo(400);

        ErrorResponse<?> body = (ErrorResponse<?>) response.getBody();
        assertThat(body).isNotNull();
        assertThat(body.code()).isEqualTo(ErrorCode.VALIDATION_ERROR.getCode());

        assertThat(body.data()).isInstanceOf(ValidationErrorResponse.class);
        ValidationErrorResponse validationData = (ValidationErrorResponse) body.data();

        assertThat(validationData.errors()).hasSize(1);

        ValidationErrorDetail detail = validationData.errors().get(0);
        assertThat(detail.field()).isEqualTo("email");
        assertThat(detail.code()).isEqualTo(ErrorCode.VALIDATION_ERROR.getCode());
        assertThat(detail.reason()).isEqualTo(ErrorCode.VALIDATION_ERROR.getMessage());
        assertThat(detail.rejectedValue()).isEqualTo("test");
    }

    record Dummy(String email) {
    }
}
