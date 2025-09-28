package com.a306.osm.domain.deposit.dto.response;

import com.a306.osm.domain.product.dto.response.ProductListResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;

public record DepositListResponse(

        @Schema(description = "예치금 목록")
        List<DepositInfo> deposits,

        @Schema(description = "총 예치금액", example = "15000")
        int totalAmount,

        @Schema(description = "페이지네이션 정보")
        ProductListResponse.PaginationInfo pagination
) {

    public record DepositInfo(
            @Schema(description = "예치금 ID", example = "1")
            Integer depositId,

            @Schema(description = "예치자 ID", example = "1")
            Integer userId,

            @Schema(description = "예치자 닉네임", example = "구매자123")
            String nickname,

            @Schema(description = "예치자 프로필 이미지 URL", example = "http://example.com/profile.jpg")
            String imageUrl,

            @Schema(description = "예치금액", example = "5000")
            int price,

            @Schema(description = "예치 일시", example = "2025-01-01T00:00:00Z")
            LocalDateTime createdAt
    ) {
    }
}
