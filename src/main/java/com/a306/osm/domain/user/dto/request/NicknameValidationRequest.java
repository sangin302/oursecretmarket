package com.a306.osm.domain.user.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record NicknameValidationRequest(

        @NotBlank(message = "NICKNAME_REQUIRED")
        @Pattern(
                regexp = "^(?=[가-힣a-zA-Z]*[가-힣a-zA-Z])[가-힣a-zA-Z0-9]{1,30}$",
                message = "NICKNAME_INVALID_FORMAT"
        )
        @Schema(description = "사용자 닉네임", example = "우갸갹")
        String nickname
) {
}
