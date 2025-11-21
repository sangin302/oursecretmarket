package com.a306.osm.domain.advertisement.controller;

import com.a306.osm.domain.advertisement.dto.response.AdvertisementListResponse;
import com.a306.osm.domain.auth.model.CustomUserDetails;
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
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;

@ApiUnauthorizedError
@ApiInternalServerError
@Tag(name = "Advertisement API", description = "광고 관련 API")
public interface AdvertisementApi {

    @Operation(
            summary = "광고 상품 목록 조회",
            description = "지정된 상품 타입(ITEM 또는 MANITO)의 광고 상품 목록을 가중치 기반 랜덤으로 최대 4개까지 조회합니다.",
            security = @SecurityRequirement(name = "BearerAuthentication"),
            responses = {
                    @ApiResponse(responseCode = "200", description = "광고 상품 조회 성공", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = AdvertisementListResponse.class),
                            examples = @ExampleObject(name = "AdvertisementListSuccess", summary = "광고 상품 조회 성공 예시", value = """
                                    {
                                      "code": "ADVERTISEMENT_PRODUCT_LIST_SUCCESS",
                                      "message": "광고 상품 조회가 완료되었습니다.",
                                      "status": 200,
                                      "data": {
                                        "advertisements": [
                                          {
                                            "productId": 1,
                                            "name": "아이폰 13",
                                            "thumbnailImage": "https://cdn.example.com/products/image1.jpg",
                                            "type": "ITEM",
                                            "category": "OTHERS",
                                            "price": 50000,
                                            "adTierId": 1,
                                            "createdAt": "2025-01-01T00:00:00Z"
                                          },
                                          {
                                            "productId": 2,
                                            "name": "갤럭시 S24",
                                            "thumbnailImage": "https://cdn.example.com/products/image2.jpg",
                                            "type": "ITEM",
                                            "category": "OTHERS",
                                            "price": 80000,
                                            "adTierId": 2,
                                            "createdAt": "2025-01-01T01:00:00Z"
                                          }
                                        ]
                                      },
                                      "timestamp": "2025-01-01T00:00:00Z"
                                    }
                                    """
                            ))),
                    @ApiResponse(responseCode = "400", description = "유효하지 않은 상품 타입", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "InvalidProductType", summary = "유효하지 않은 상품 타입 예시", value = """
                                    {
                                      "code": "ADVERTISEMENT_TYPE_INVALID",
                                      "message": "유효하지 않은 상품 타입입니다. ITEM 또는 MANITO만 허용됩니다.",
                                      "status": 400,
                                      "timestamp": "2025-01-01T00:00:00Z"
                                    }
                                    """
                            )))
            }
    )
    ResponseEntity<? extends BaseResponse> getAdvertisementList(
            @Parameter(description = "상품 타입", example = "ITEM", schema = @Schema(allowableValues = {"ITEM", "MANITO"}))
            @PathVariable String type,
            @AuthenticationPrincipal CustomUserDetails userDetails
    );
}
