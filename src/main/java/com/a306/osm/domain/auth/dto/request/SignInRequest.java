package com.a306.osm.domain.auth.dto.request;

import com.a306.osm.global.annotation.Sensitive;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record SignInRequest(

        @Schema(description = "로그인 이메일", example = "osm@example.com")
        @NotBlank(message = "이메일은 필수 입력입니다.")
        @Email(message = "이메일 형식이 올바르지 않습니다.")
        String email,

        @Schema(description = "로그인 비밀번호", example = "Abcdefg1!")
        @Sensitive
        @NotBlank(message = "비밀번호는 필수 입력입니다.")
        String password
) {
}
