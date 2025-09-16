package com.a306.osm.domain.product.controller.impl;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.deposit.dto.response.DepositListResponse;
import com.a306.osm.domain.product.controller.ProductApi;
import com.a306.osm.domain.product.dto.request.ProductCreateRequest;
import com.a306.osm.domain.product.dto.request.ProductListRequest;
import com.a306.osm.domain.product.dto.request.ProductSearchRequest;
import com.a306.osm.domain.product.dto.request.ProductUpdateRequest;
import com.a306.osm.domain.product.dto.response.CategoryListResponse;
import com.a306.osm.domain.product.dto.response.ProductCreateResponse;
import com.a306.osm.domain.product.dto.response.ProductDetailResponse;
import com.a306.osm.domain.product.dto.response.ProductListResponse;
import com.a306.osm.domain.product.service.ProductService;
import com.a306.osm.global.constants.SuccessCode;
import com.a306.osm.global.dto.response.ApiResponseFactory;
import com.a306.osm.global.dto.response.BaseResponse;
import com.a306.osm.global.dto.response.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController implements ProductApi {

    private final ProductService productService;

    @Override
    @PostMapping
    public ResponseEntity<? extends BaseResponse> createProduct(
            @Valid @RequestBody final ProductCreateRequest request,
            @AuthenticationPrincipal final CustomUserDetails userDetails) {
        final ProductCreateResponse response = productService.createProduct(request,
                userDetails.getUserId().intValue());
        return ApiResponseFactory.success(SuccessCode.PRODUCT_CREATE_SUCCESS, response);
    }

    @Operation(summary = "상품 목록 조회", description = "상품 타입별로 상품 목록을 조회합니다.", responses = {
            @ApiResponse(responseCode = "200", description = "상품 목록 조회 성공", content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = ProductListResponse.class),
                    examples = @ExampleObject(name = "ProductListSuccess", summary = "상품 목록 조회 성공 예시", value = """
                            {
                              "code": "PRODUCT_LIST_SUCCESS",
                              "message": "상품 목록을 성공적으로 조회했습니다.",
                              "status": 200,
                              "data": {
                                "products": [
                                  {
                                    "productId": 1,
                                    "name": "아이폰 13",
                                    "thumbnailImage": "https://cdn.example.com/products/image1.jpg",
                                    "type": "ITEM",
                                    "category": "OTHERS",
                                    "price": 50000,
                                    "boolSold": false,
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
                                    "boolSold": false,
                                    "adTierId": null,
                                    "createdAt": "2025-01-01T01:00:00Z"
                                  }
                                ],
                                "pagination": {
                                  "currentPage": 1,
                                  "pageSize": 20,
                                  "totalElements": 100,
                                  "totalPages": 5,
                                  "hasNext": true,
                                  "hasPrevious": false
                                }
                              },
                              "timestamp": "2025-01-01T00:00:00Z"
                            }
                            """))),
            @ApiResponse(responseCode = "400", description = "유효성 검증 실패", content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(name = "ProductListValidationFail", summary = "상품 목록 조회 유효성 검증 실패 예시", value = """
                            {
                              "code": "VALIDATION_FAILED",
                              "message": "입력값이 유효하지 않습니다.",
                              "status": 400,
                              "timestamp": "2025-01-01T00:00:00Z",
                              "data": {
                                "path": "/api/products/list/ITEM",
                                "errors": [
                                  {
                                    "field": "page",
                                    "code": "INVALID_FORMAT",
                                    "reason": "페이지는 1 이상이어야 합니다.",
                                    "rejectedValue": 0
                                  }
                                ]
                              }
                            }
                            """)))
    })
    @Override
    @GetMapping("/list/{type}")
    public ResponseEntity<? extends BaseResponse> getProductList(
            @PathVariable final String type,
            @Valid final ProductListRequest request) {
        final ProductListResponse response = productService.getProductList(type, request);
        return ApiResponseFactory.success(SuccessCode.PRODUCT_LIST_SUCCESS, response);
    }

    @Override
    @GetMapping("/search")
    @SecurityRequirement(name = "")
    public ResponseEntity<? extends BaseResponse> searchProducts(@Valid final ProductSearchRequest request) {
        final ProductListResponse response = productService.searchProducts(request);
        return ApiResponseFactory.success(SuccessCode.PRODUCT_SEARCH_SUCCESS, response);
    }

    @Override
    @GetMapping("/{productId}")
    @SecurityRequirement(name = "")
    public ResponseEntity<? extends BaseResponse> getProductDetail(@PathVariable final Integer productId) {
        final ProductDetailResponse response = productService.getProductDetail(productId);
        return ApiResponseFactory.success(SuccessCode.PRODUCT_DETAIL_SUCCESS, response);
    }

    @Override
    @PutMapping("/{productId}")
    public ResponseEntity<? extends BaseResponse> updateProduct(
            @PathVariable final Integer productId,
            @Valid @RequestBody final ProductUpdateRequest request,
            @AuthenticationPrincipal final CustomUserDetails userDetails) {
        final ProductDetailResponse response = productService.updateProduct(productId, request,
                userDetails.getUserId().intValue());
        return ApiResponseFactory.success(SuccessCode.PRODUCT_UPDATE_SUCCESS, response);
    }

    @Override
    @DeleteMapping("/{productId}")
    public ResponseEntity<? extends BaseResponse> deleteProduct(
            @PathVariable final Integer productId,
            @AuthenticationPrincipal final CustomUserDetails userDetails) {
        productService.deleteProduct(productId, userDetails.getUserId().intValue());
        return ApiResponseFactory.success(SuccessCode.PRODUCT_DELETE_SUCCESS);
    }

    @Override
    @GetMapping("/categories")
    @SecurityRequirement(name = "")
    public ResponseEntity<? extends BaseResponse> getCategories() {
        final CategoryListResponse response = productService.getCategories();
        return ApiResponseFactory.success(SuccessCode.CATEGORY_LIST_SUCCESS, response);
    }

    @Override
    @GetMapping("/{productId}/deposits")
    public ResponseEntity<? extends BaseResponse> getDeposits(
            @PathVariable final Integer productId,
            @RequestParam(defaultValue = "1") final int page,
            @RequestParam(defaultValue = "20") final int size,
            @AuthenticationPrincipal final CustomUserDetails userDetails) {
        final DepositListResponse response = productService.getDeposits(productId, page, size,
                userDetails.getUserId().intValue());
        return ApiResponseFactory.success(SuccessCode.DEPOSIT_LIST_SUCCESS, response);
    }
}
