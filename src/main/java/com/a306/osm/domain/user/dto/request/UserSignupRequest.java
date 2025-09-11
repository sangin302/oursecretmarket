package com.a306.osm.domain.user.dto.request;

import com.a306.osm.global.annotation.ExcludeFromLogging;
import com.a306.osm.global.annotation.Sensitive;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserSignupRequest(

        @NotBlank(message = "NAME_REQUIRED")
        @Pattern(regexp = "^[가-힣]{2,30}$", message = "NAME_INVALID_FORMAT")
        @Schema(description = "사용자 이름", example = "최상인")
        String name,

        @NotBlank(message = "EMAIL_REQUIRED")
        @Email(message = "EMAIL_INVALID_FORMAT")
        @Schema(description = "사용자 이메일", example = "osm@example.com")
        String email,

        @NotBlank(message = "NICKNAME_REQUIRED")
        @Pattern(regexp = "^(?=[가-힣a-zA-Z]*[가-힣a-zA-Z])[가-힣a-zA-Z0-9]{1,30}$", message = "NICKNAME_INVALID_FORMAT")
        @Schema(description = "사용자 닉네임", example = "우갸갹")
        String nickname,

        @Sensitive
        @NotBlank(message = "PASSWORD_REQUIRED")
        @Size(min = 8, message = "PASSWORD_TOO_SHORT")
        @Schema(description = "로그인용 비밀번호", example = "Abcdefg1!")
        String password,

        @Sensitive
        @NotBlank(message = "PASSWORD_CONFIRMED_REQUIRED")
        @Schema(description = "비밀번호 확인", example = "Abcdefg1!")
        String passwordConfirm,

        @NotBlank(message = "SCHOOL_NAME_REQUIRED")
        @Schema(description = "학교 이름", example = "영일고등학교")
        String schoolName,

        @NotNull(message = "GRADE_REQUIRED")
        @Min(value = 1, message = "GRADE_OUT_OF_RANGE")
        @Max(value = 3, message = "GRADE_OUT_OF_RANGE")
        @Schema(description = "학년", example = "3")
        Integer grade,

        @NotBlank(message = "CLASS_REQUIRED")
        @Schema(description = "반", example = "10")
        String className,

        @AssertTrue(message = "AGREE_PRIVACY_REQUIRED")
        @Schema(description = "개인정보 수집·이용 동의 여부", example = "true")
        boolean agreePrivacy,

        @AssertTrue(message = "AGREE_TERMS_REQUIRED")
        @Schema(description = "서비스 이용약관 동의 여부", example = "true")
        boolean agreeTerms,

        // Todo: CDN 적용 후 정규표현식 업데이트
        // @Pattern(regexp = "^https://cdn/yourdomain\.com/.*$", message = "IMAGE_URL_INVALID")
        @ExcludeFromLogging
        @Schema(description = "프로필 이미지 URL", example = "https://cdn.yourdomain.com/profile.jpg")
        String imageUrl
) {
}
