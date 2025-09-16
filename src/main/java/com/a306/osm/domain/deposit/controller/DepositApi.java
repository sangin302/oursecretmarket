package com.a306.osm.domain.deposit.controller;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.deposit.dto.request.DepositCompleteRequest;
import com.a306.osm.domain.deposit.dto.request.DepositCreateRequest;
import com.a306.osm.domain.deposit.dto.response.DepositCompleteResponse;
import com.a306.osm.domain.deposit.dto.response.DepositCreateResponse;
import com.a306.osm.global.config.swagger.annotation.ApiInternalServerError;
import com.a306.osm.global.config.swagger.annotation.ApiUnauthorizedError;
import com.a306.osm.global.dto.response.BaseResponse;
import com.a306.osm.global.dto.response.ErrorResponse;
import com.a306.osm.global.dto.response.SuccessResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

@Tag(name = "Deposits API", description = "예치금 관련 API")
public interface DepositApi {

    @Operation(
            summary = "예치금 등록",
            description = "상품에 대한 예치금을 등록합니다.",
            security = @SecurityRequirement(name = "BearerAuthentication"),
            responses = {
                    @ApiResponse(responseCode = "201", description = "예치금 등록 성공", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = DepositCreateResponse.class),
                            examples = @ExampleObject(name = "DepositCreateSuccess", summary = "예치금 등록 성공 예시", value = """
                                    {
                                      "code": "DEPOSIT_CREATE_SUCCESS",
                                      "message": "예치금이 등록되었습니다.",
                                      "status": 201,
                                      "data": {
                                        "deposit": {
                                          "id": 9876,
                                          "productId": 1,
                                          "price": 5000,
                                          "boolProcessed": false,
                                          "createdAt": "2025-09-07T13:45:00Z"
                                        },
                                        "walletSnapshot": {
                                          "ssalTotal": 30000,
                                          "ssalReserved": 5000,
                                          "ssalAvailable": 25000
                                        }
                                      },
                                      "timestamp": "2025-09-07T13:45:00Z"
                                    }
                                    """
                            ))),
                    @ApiResponse(responseCode = "400", description = "잘못된 요청", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "DuplicateDeposit", summary = "중복 예치금 등록 시도", value = """
                                    {
                                      "code": "DEPOSIT_ALREADY_EXISTS",
                                      "message": "이미 해당 상품에 예치금을 등록하셨습니다.",
                                      "status": 400,
                                      "timestamp": "2025-09-07T13:45:00Z"
                                    }
                                    """))),
                    @ApiResponse(responseCode = "404", description = "상품을 찾을 수 없음", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)))
            }
    )
    @ApiUnauthorizedError
    @ApiInternalServerError
    ResponseEntity<? extends BaseResponse> createDeposit(
            @Valid @RequestBody DepositCreateRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails);

    @Operation(
            summary = "예치금 취소",
            description = "등록한 예치금을 취소하고 쌀을 반환합니다.",
            security = @SecurityRequirement(name = "BearerAuthentication"),
            responses = {
                    @ApiResponse(responseCode = "200", description = "예치금 취소 성공", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = SuccessResponse.class))),
                    @ApiResponse(responseCode = "403", description = "권한 없음", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))),
                    @ApiResponse(responseCode = "404", description = "예치금을 찾을 수 없음", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)))
            }
    )
    @ApiUnauthorizedError
    @ApiInternalServerError
    ResponseEntity<? extends BaseResponse> cancelDeposit(
            @Parameter(description = "예치금 ID", example = "9876")
            @PathVariable Integer depositId,
            @AuthenticationPrincipal CustomUserDetails userDetails);

    @Operation(
            summary = "거래 체결",
            description = "예치금을 바탕으로 거래를 체결합니다.",
            security = @SecurityRequirement(name = "BearerAuthentication"),
            responses = {
                    @ApiResponse(responseCode = "200", description = "거래 체결 성공", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = DepositCompleteResponse.class))),
                    @ApiResponse(responseCode = "403", description = "권한 없음 (상품 소유자가 아님)", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))),
                    @ApiResponse(responseCode = "404", description = "예치금을 찾을 수 없음", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))),
                    @ApiResponse(responseCode = "409", description = "이미 처리된 예치금", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)))
            }
    )
    @ApiUnauthorizedError
    @ApiInternalServerError
    ResponseEntity<? extends BaseResponse> completeDeposit(
            @Valid @RequestBody DepositCompleteRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails);
}
