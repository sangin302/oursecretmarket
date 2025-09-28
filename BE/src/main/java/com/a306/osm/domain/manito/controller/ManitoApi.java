package com.a306.osm.domain.manito.controller;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.manito.dto.request.ManitoCreateRequest;
import com.a306.osm.domain.manito.dto.request.ManitoUpdateRequest;
import com.a306.osm.domain.manito.dto.response.ManitoCreateResponse;
import com.a306.osm.domain.product.dto.response.ProductDetailResponse;
import com.a306.osm.global.config.swagger.annotation.ApiInternalServerError;
import com.a306.osm.global.config.swagger.annotation.ApiUnauthorizedError;
import com.a306.osm.global.dto.response.BaseResponse;
import com.a306.osm.global.dto.response.ErrorResponse;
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

@ApiUnauthorizedError
@ApiInternalServerError
@Tag(name = "Manito (마니또) API", description = "마니또 관련 API 입니다.")
public interface ManitoApi {

    @Operation(
            summary = "마니또 생성",
            description = "새로운 마니또를 생성합니다.",
            security = @SecurityRequirement(name = "BearerAuthentication"),
            responses = {
                    @ApiResponse(responseCode = "201", description = "마니또 생성 성공",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = ManitoCreateResponse.class),
                                    examples = @ExampleObject(name = "ManitoCreateSuccess", summary = "마니또 생성 성공 예시", value = """
                                            {
                                              "code": "MANITO_CREATE_SUCCESS",
                                              "message": "마니또가 성공적으로 등록되었습니다.",
                                              "status": 201,
                                              "data": {
                                                "manitoId": 1,
                                                "name": "개발 1팀 마니또",
                                                "text": "팀워크 증진을 위한 마니또 이벤트",
                                                "images": [
                                                  "https://cdn.example.com/products/image1.jpg"
                                                ],
                                                "type": "MANITO",
                                                "category": "OTHERS",
                                                "price": 10000,
                                                "fromDate": "2025-09-25",
                                                "toDate": "2025-10-01",
                                                "adTierId": 1,
                                                "createdAt": "2025-09-24T10:00:00"
                                              },
                                              "timestamp": "2025-09-24T10:00:00Z"
                                            }
                                            """
                                    ))),
                    @ApiResponse(responseCode = "400", description = "입력값 유효성 검증 실패",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = ErrorResponse.class),
                                    examples = @ExampleObject(name = "ManitoCreateValidationFail", summary = "마니또 생성 유효성 검증 실패 예시", value = """
                                            {
                                              "code": "VALIDATION_FAILED",
                                              "message": "입력값이 유효하지 않습니다.",
                                              "status": 400,
                                              "timestamp": "2025-09-24T10:00:00Z",
                                              "data": {
                                                "path": "/api/manitos",
                                                "errors": [
                                                  {
                                                    "field": "name",
                                                    "code": "PRODUCT_NAME_INVALID_LENGTH",
                                                    "reason": "이름은 1자 이상 100자 이하이어야 합니다.",
                                                    "rejectedValue": ""
                                                  },
                                                  {
                                                    "field": "fromDate",
                                                    "code": "MANITO_FROMDATE_IN_PAST",
                                                    "reason": "시작일은 오늘 또는 미래여야 합니다.",
                                                    "rejectedValue": "2024-01-01"
                                                  },
                                                  {
                                                    "field": "toDate",
                                                    "code": "MANITO_PERIOD_EXCEEDED",
                                                    "reason": "마니또 기간은 최대 7일입니다.",
                                                    "rejectedValue": "2025-10-15"
                                                  }
                                                ]
                                              }
                                            }
                                            """
                                    )))
            }
    )
    ResponseEntity<? extends BaseResponse> createManito(
            @Valid @RequestBody final ManitoCreateRequest request,
            @Parameter(hidden = true) @AuthenticationPrincipal final CustomUserDetails userDetails);

    @Operation(
            summary = "마니또 수정",
            description = "기존 마니또 정보를 수정합니다.",
            security = @SecurityRequirement(name = "BearerAuthentication"),
            responses = {
                    @ApiResponse(responseCode = "200", description = "마니또 수정 성공",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = ProductDetailResponse.class),
                                    examples = @ExampleObject(
                                            name = "ManitoUpdateSuccess",
                                            summary = "마니또 수정 성공 예시",
                                            value = """
                                                    {
                                                      "code": "PRODUCT_UPDATE_SUCCESS",
                                                      "message": "상품이 성공적으로 수정되었습니다.",
                                                      "status": 200,
                                                      "data": {
                                                        "productId": 1,
                                                        "name": "개발 1팀 마니또 (수정됨)",
                                                        "text": "팀워크 증진을 위한 마니또 이벤트 (업데이트)",
                                                        "images": [
                                                          "https://cdn.example.com/products/image1.jpg",
                                                          "https://cdn.example.com/products/image2.jpg"
                                                        ],
                                                        "type": "MANITO",
                                                        "category": "OTHERS",
                                                        "price": 12000,
                                                        "boolSold": false,
                                                        "adTierId": 1,
                                                        "fromDate": "2025-09-25",
                                                        "toDate": "2025-10-01",
                                                        "seller": {
                                                          "userId": 10,
                                                          "nickname": "판매자123",
                                                          "grade": 3,
                                                          "className": "1반",
                                                          "profileImage": "https://cdn.example.com/profiles/profile1.jpg"
                                                        },
                                                        "createdAt": "2025-09-24T10:00:00",
                                                        "updatedAt": "2025-09-26T15:30:00"
                                                      },
                                                      "timestamp": "2025-09-26T15:30:00Z"
                                                    }
                                                    """
                                    )
                            )
                    ),
                    @ApiResponse(responseCode = "400", description = "입력값 유효성 검증 실패",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = ErrorResponse.class),
                                    examples = @ExampleObject(
                                            name = "ManitoUpdateValidationFail",
                                            summary = "마니또 수정 유효성 검증 실패 예시",
                                            value = """
                                                    {
                                                      "code": "VALIDATION_FAILED",
                                                      "message": "입력값이 유효하지 않습니다.",
                                                      "status": 400,
                                                      "timestamp": "2025-09-26T15:30:00Z",
                                                      "data": {
                                                        "path": "/api/manitos/1",
                                                        "errors": [
                                                          {
                                                            "field": "name",
                                                            "code": "PRODUCT_NAME_INVALID_FORMAT",
                                                            "reason": "상품명에 잘못된 문자가 포함되어 있습니다.",
                                                            "rejectedValue": "<script>alert(1)</script>"
                                                          },
                                                          {
                                                            "field": "toDate",
                                                            "code": "MANITO_TODATE_IN_PAST",
                                                            "reason": "종료일은 반드시 미래여야 합니다.",
                                                            "rejectedValue": "2024-12-31"
                                                          }
                                                        ]
                                                      }
                                                    }
                                                    """
                                    )
                            )
                    ),
                    @ApiResponse(responseCode = "403", description = "권한 없음",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = ErrorResponse.class),
                                    examples = @ExampleObject(
                                            name = "ManitoUpdateForbidden",
                                            summary = "권한 없음 예시",
                                            value = """
                                                    {
                                                      "code": "FORBIDDEN",
                                                      "message": "해당 마니또를 수정할 권한이 없습니다.",
                                                      "status": 403,
                                                      "timestamp": "2025-09-26T15:30:00Z"
                                                    }
                                                    """
                                    )
                            )
                    ),
                    @ApiResponse(responseCode = "404", description = "마니또를 찾을 수 없음",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = ErrorResponse.class),
                                    examples = @ExampleObject(
                                            name = "ManitoUpdateNotFound",
                                            summary = "마니또 없음 예시",
                                            value = """
                                                    {
                                                      "code": "NOT_FOUND",
                                                      "message": "해당 마니또를 찾을 수 없습니다.",
                                                      "status": 404,
                                                      "timestamp": "2025-09-26T15:30:00Z"
                                                    }
                                                    """
                                    )
                            )
                    )
            }
    )
    ResponseEntity<? extends BaseResponse> updateManito(
            @Parameter(description = "마니또 상품 ID", example = "1") @PathVariable Integer manitoId,
            @Valid @RequestBody final ManitoUpdateRequest request,
            @Parameter(hidden = true) @AuthenticationPrincipal final CustomUserDetails userDetails
    );
}
