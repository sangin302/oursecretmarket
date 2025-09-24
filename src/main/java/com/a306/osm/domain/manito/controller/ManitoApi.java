package com.a306.osm.domain.manito.controller;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.manito.dto.request.ManitoCreateRequest;
import com.a306.osm.domain.manito.dto.response.ManitoCreateResponse;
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
}
