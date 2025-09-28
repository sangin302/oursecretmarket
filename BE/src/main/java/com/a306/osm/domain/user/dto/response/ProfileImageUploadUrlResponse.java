package com.a306.osm.domain.user.dto.response;

import com.a306.osm.global.annotation.ExcludeFromLogging;
import io.swagger.v3.oas.annotations.media.Schema;

public record ProfileImageUploadUrlResponse(

        @ExcludeFromLogging
        @Schema(description = "S3에 업로드하기 위한 Presigned URL", example = "https://your-bucket.s3.amazonaws.com/profile.jpg?X-Amz-Signature=...")
        String uploadUrl,

        @ExcludeFromLogging
        @Schema(description = "업로드 완료 후 파일에 접근하기 위한 URL", example = "https://cdn.yourdomain.com/profile.jpg")
        String fileUrl
) {
}
