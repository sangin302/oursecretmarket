package com.a306.osm.domain.user.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SchoolSearchRequest(

        @NotBlank(message = "SCHOOL_NAME_REQUIRED")
        @Size(min = 2, message = "SCHOOL_NAME_INVALID_FORMAT")
        @Pattern(regexp = "^[가-힣a-zA-Z]*$", message = "SCHOOL_NAME_INVALID_FORMAT")
        @Schema(description = "학교 이름 검색어", example = "영일")
        String schoolName
) {
}
