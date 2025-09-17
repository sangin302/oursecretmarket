package com.a306.osm.domain.auth.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class SignUpRequest {

    @NotBlank(message = "가입 토큰은 필수입니다.")
    private String signupToken;

    @NotBlank(message = "닉네임은 필수입니다.")
    private String nickname;

    @NotNull(message = "학교 ID는 필수입니다.")
    private Integer schoolId;

    @NotNull(message = "학년은 필수입니다.")
    private Integer grade;

    @NotBlank(message = "반은 필수입니다.")
    private String className;
}
