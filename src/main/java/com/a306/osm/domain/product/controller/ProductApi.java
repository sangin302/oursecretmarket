package com.a306.osm.domain.product.controller;

import com.a306.osm.domain.product.dto.request.ProductCreateRequest;
import com.a306.osm.domain.product.dto.request.ProductListRequest;
import com.a306.osm.domain.product.dto.request.ProductSearchRequest;
import com.a306.osm.domain.product.dto.request.ProductUpdateRequest;
import com.a306.osm.domain.product.dto.response.CategoryListResponse;
import com.a306.osm.domain.product.dto.response.DepositListResponse;
import com.a306.osm.domain.product.dto.response.ProductCreateResponse;
import com.a306.osm.domain.product.dto.response.ProductDetailResponse;
import com.a306.osm.domain.product.dto.response.ProductListResponse;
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
import org.springframework.web.bind.annotation.RequestParam;
import com.a306.osm.domain.auth.model.CustomUserDetails;

@Tag(name = "Product API", description = "상품 관련 API")
public interface ProductApi {

    @Operation(
            summary = "상품 등록",
            description = "새로운 상품을 등록합니다.",
            security = @SecurityRequirement(name = "bearerAuth"),
            responses = {
                    @ApiResponse(responseCode = "201", description = "상품 등록 성공", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProductCreateResponse.class),
                            examples = @ExampleObject(name = "ProductCreateSuccess", summary = "상품 등록 성공 예시", value = """
                                    {
                                      "code": "PRODUCT_CREATE_SUCCESS",
                                      "message": "상품이 성공적으로 등록되었습니다.",
                                      "status": 201,
                                      "data": {
                                        "productId": 1,
                                        "name": "아이폰 13",
                                        "text": "깨끗한 상태의 아이폰입니다",
                                        "images": ["https://cdn.example.com/products/image1.jpg"],
                                        "type": "아이템",
                                        "category": "기타",
                                        "price": 50000,
                                        "adTierId": 1,
                                        "createdAt": "2025-01-01T00:00:00Z"
                                      },
                                      "timestamp": "2025-01-01T00:00:00Z"
                                    }
                                    """
                            ))),
                    @ApiResponse(responseCode = "400", description = "입력값 유효성 검증 실패", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "ProductCreateValidationFail", summary = "상품 등록 유효성 검증 실패 예시", value = """
                                    {
                                      "code": "VALIDATION_FAILED",
                                      "message": "입력값이 유효하지 않습니다.",
                                      "status": 400,
                                      "timestamp": "2025-01-01T00:00:00Z",
                                      "data": {
                                        "path": "/api/products",
                                        "errors": [
                                          {
                                            "field": "price",
                                            "code": "PRODUCT_PRICE_INVALID_UNIT",
                                            "reason": "가격은 100원 이상이며 10원 단위여야 합니다.",
                                            "rejectedValue": 145
                                          }
                                        ]
                                      }
                                    }
                                    """
                            )))
            }
    )
    @ApiUnauthorizedError
    @ApiInternalServerError
    ResponseEntity<? extends BaseResponse> createProduct(
            @Valid @RequestBody ProductCreateRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails);

    @Operation(
            summary = "상품 목록 조회",
            description = "상품 타입별로 상품 목록을 조회합니다.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "상품 목록 조회 성공", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProductListResponse.class)))
            }
    )
    @ApiInternalServerError
    ResponseEntity<? extends BaseResponse> getProductList(
            @Parameter(description = "상품 타입", example = "아이템", schema = @Schema(allowableValues = {"마니또", "아이템"}))
            @PathVariable String type,
            @Parameter(description = "상품 목록 조회 조건")
            @Valid ProductListRequest request
    );

    @Operation(
            summary = "상품 검색",
            description = "키워드로 상품을 검색합니다.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "상품 검색 성공", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProductListResponse.class)))
            }
    )
    @ApiInternalServerError
    ResponseEntity<? extends BaseResponse> searchProducts(@Valid ProductSearchRequest request);

    @Operation(
            summary = "상품 상세 조회",
            description = "상품의 상세 정보를 조회합니다.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "상품 상세 조회 성공", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProductDetailResponse.class))),
                    @ApiResponse(responseCode = "404", description = "상품을 찾을 수 없음", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)))
            }
    )
    @ApiInternalServerError
    ResponseEntity<? extends BaseResponse> getProductDetail(
            @Parameter(description = "상품 ID", example = "1")
            @PathVariable Long productId
    );

    @Operation(
            summary = "상품 수정",
            description = "등록한 상품 정보를 수정합니다.",
            security = @SecurityRequirement(name = "bearerAuth"),
            responses = {
                    @ApiResponse(responseCode = "200", description = "상품 수정 성공", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProductDetailResponse.class))),
                    @ApiResponse(responseCode = "403", description = "권한 없음", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))),
                    @ApiResponse(responseCode = "404", description = "상품을 찾을 수 없음", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)))
            }
    )
    @ApiUnauthorizedError
    @ApiInternalServerError
    ResponseEntity<? extends BaseResponse> updateProduct(
            @Parameter(description = "상품 ID", example = "1")
            @PathVariable Long productId,
            @Valid @RequestBody ProductUpdateRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    );

    @Operation(
            summary = "상품 삭제",
            description = "등록한 상품을 삭제합니다.",
            security = @SecurityRequirement(name = "bearerAuth"),
            responses = {
                    @ApiResponse(responseCode = "200", description = "상품 삭제 성공", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = SuccessResponse.class))),
                    @ApiResponse(responseCode = "403", description = "권한 없음", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))),
                    @ApiResponse(responseCode = "404", description = "상품을 찾을 수 없음", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)))
            }
    )
    @ApiUnauthorizedError
    @ApiInternalServerError
    ResponseEntity<? extends BaseResponse> deleteProduct(
            @Parameter(description = "상품 ID", example = "1")
            @PathVariable Long productId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    );


    @Operation(
            summary = "카테고리 목록 조회",
            description = "상품 카테고리 목록을 조회합니다.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "카테고리 목록 조회 성공", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = CategoryListResponse.class)))
            }
    )
    @ApiInternalServerError
    ResponseEntity<? extends BaseResponse> getCategories();

    @Operation(
            summary = "예치금 조회",
            description = "상품의 예치금 목록을 조회합니다.",
            security = @SecurityRequirement(name = "bearerAuth"),
            responses = {
                    @ApiResponse(responseCode = "200", description = "예치금 조회 성공", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = DepositListResponse.class))),
                    @ApiResponse(responseCode = "404", description = "상품을 찾을 수 없음", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)))
            }
    )
    @ApiUnauthorizedError
    @ApiInternalServerError
    ResponseEntity<? extends BaseResponse> getDeposits(
            @Parameter(description = "상품 ID", example = "1")
            @PathVariable Long productId,
            @Parameter(description = "페이지 번호 (1부터 시작)", example = "1")
            @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "페이지당 항목 수", example = "20")
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal CustomUserDetails userDetails
    );
}