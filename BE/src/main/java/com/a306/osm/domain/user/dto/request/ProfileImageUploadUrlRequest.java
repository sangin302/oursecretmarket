package com.a306.osm.domain.user.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record ProfileImageUploadUrlRequest(
        
        @NotBlank(message = "FILE_NAME_REQUIRED")
        @Schema(description = "업로드할 파일 이름", example = "profile.jpg")
        String fileName,

        @NotBlank(message = "CONTENT_TYPE_REQUIRED")
        @Schema(description = "파일 타입", example = "image/jpeg")
        String contentType
) {
}
