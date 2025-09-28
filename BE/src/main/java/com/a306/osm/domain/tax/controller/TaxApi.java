package com.a306.osm.domain.tax.controller;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.tax.dto.request.TaxHistoryRequest;
import com.a306.osm.domain.tax.dto.response.TaxHistoryResponse;
import com.a306.osm.global.dto.response.BaseResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ModelAttribute;

@Tag(name = "Tax", description = "세금 관련 API")
public interface TaxApi {

    @Operation(summary = "내 세금 납부 내역 조회", description = "사용자 본인의 세금 납부 내역을 기간별로 조회합니다.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "세금 내역 조회 성공",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = TaxHistorySuccessResponse.class))
            )
    })
    ResponseEntity<? extends BaseResponse> getTaxHistory(
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails userDetails,
            @ModelAttribute TaxHistoryRequest request
    );

    @Schema(name = "TaxHistorySuccessResponse", description = "세금 내역 조회 성공 응답")
    record TaxHistorySuccessResponse(
            @Schema(description = "응답 코드", example = "TAX_HISTORY_SUCCESS") String code,
            @Schema(description = "응답 메시지", example = "세금 내역 조회를 성공했습니다.") String message,
            @Schema(description = "HTTP 상태 코드", example = "200") int status,
            TaxHistoryResponse data,
            @Schema(description = "타임스탬프", example = "2025-09-25T16:09:17.561Z") String timestamp
    ) {
    }
}
