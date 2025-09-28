package com.a306.osm.domain.product.controller;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.deposit.dto.response.DepositListResponse;
import com.a306.osm.domain.product.dto.request.ProductCreateRequest;
import com.a306.osm.domain.product.dto.request.ProductListRequest;
import com.a306.osm.domain.product.dto.request.ProductSearchRequest;
import com.a306.osm.domain.product.dto.request.ProductUpdateRequest;
import com.a306.osm.domain.product.dto.response.CategoryListResponse;
import com.a306.osm.domain.product.dto.response.ProductCreateResponse;
import com.a306.osm.domain.product.dto.response.ProductDetailResponse;
import com.a306.osm.domain.product.dto.response.ProductListResponse;
import com.a306.osm.domain.product.dto.response.SimilarProductsResponse;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@ApiUnauthorizedError
@ApiInternalServerError
@Tag(name = "Product API", description = "상품 관련 API")
public interface ProductApi {

    @Operation(
            summary = "상품 등록",
            description = "새로운 상품을 등록합니다.",
            security = @SecurityRequirement(name = "BearerAuthentication"),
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
                                        "images": ["https://cdn.example.com/products/image1.jpg", "https://cdn.example.com/products/image2.jpg"],
                                        "type": "ITEM",
                                        "category": "OTHERS",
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
    ResponseEntity<? extends BaseResponse> createProduct(
            @Valid @RequestBody ProductCreateRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails);

    @Operation(
            summary = "상품 목록 조회",
            description = "상품 타입별로 상품 목록을 조회합니다.",
            security = @SecurityRequirement(name = "BearerAuthentication"),
            responses = {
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
            }
    )
    ResponseEntity<? extends BaseResponse> getProductList(
            @Parameter(description = "상품 타입", example = "ITEM", schema = @Schema(allowableValues = {"MANITO", "ITEM"}))
            @PathVariable String type,
            @Parameter(description = "상품 목록 조회 조건")
            @Valid ProductListRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    );

    @Operation(
            summary = "내 상품 목록 조회",
            description = "내가 작성한 상품 목록을 조회합니다.",
            security = @SecurityRequirement(name = "BearerAuthentication"),
            responses = {
                    @ApiResponse(responseCode = "200", description = "내 상품 목록 조회 성공",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = ProductListResponse.class)))
            }
    )
    @GetMapping("/my-list")
    ResponseEntity<? extends BaseResponse> getMyProductList(
            @RequestParam(value = "type", required = false) final String type, // ✅ optional
            @Parameter(description = "상품 목록 조회 조건")
            @Valid ProductListRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    );


    @Operation(
            summary = "상품 검색",
            description = "키워드로 상품을 검색합니다.",
            security = @SecurityRequirement(name = "BearerAuthentication"),
            responses = {
                    @ApiResponse(responseCode = "200", description = "상품 검색 성공", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProductListResponse.class),
                            examples = @ExampleObject(name = "ProductSearchSuccess", summary = "상품 검색 성공 예시", value = """
                                    {
                                      "code": "PRODUCT_SEARCH_SUCCESS",
                                      "message": "상품 검색을 성공적으로 완료했습니다.",
                                      "status": 200,
                                      "data": {
                                        "products": [
                                          {
                                            "productId": 1,
                                            "name": "아이폰 13 Pro",
                                            "thumbnailImage": "https://cdn.example.com/products/iphone13.jpg",
                                            "type": "ITEM",
                                            "category": "OTHERS",
                                            "price": 120000,
                                            "boolSold": false,
                                            "adTierId": 1,
                                            "createdAt": "2025-01-01T00:00:00Z"
                                          }
                                        ],
                                        "pagination": {
                                          "currentPage": 1,
                                          "pageSize": 20,
                                          "totalElements": 1,
                                          "totalPages": 1,
                                          "hasNext": false,
                                          "hasPrevious": false
                                        }
                                      },
                                      "timestamp": "2025-01-01T00:00:00Z"
                                    }
                                    """))),
                    @ApiResponse(responseCode = "400", description = "유효성 검증 실패", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "ProductSearchValidationFail", summary = "상품 검색 유효성 검증 실패 예시", value = """
                                    {
                                      "code": "VALIDATION_FAILED",
                                      "message": "입력값이 유효하지 않습니다.",
                                      "status": 400,
                                      "timestamp": "2025-01-01T00:00:00Z",
                                      "data": {
                                        "path": "/api/products/search",
                                        "errors": [
                                          {
                                            "field": "keyword",
                                            "code": "INVALID_FORMAT",
                                            "reason": "검색 키워드를 입력해주세요.",
                                            "rejectedValue": ""
                                          }
                                        ]
                                      }
                                    }
                                    """)))
            }
    )
    ResponseEntity<? extends BaseResponse> searchProducts(@Valid ProductSearchRequest request,
                                                          @AuthenticationPrincipal CustomUserDetails userDetails);

    @Operation(
            summary = "상품 상세 조회",
            description = "상품의 상세 정보를 조회합니다.",
            security = @SecurityRequirement(name = "BearerAuthentication"),
            responses = {
                    @ApiResponse(responseCode = "200", description = "상품 상세 조회 성공", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProductDetailResponse.class),
                            examples = @ExampleObject(name = "ProductDetailSuccess", summary = "상품 상세 조회 성공 예시", value = """
                                    {
                                      "code": "PRODUCT_DETAIL_SUCCESS",
                                      "message": "상품 상세 정보를 성공적으로 조회했습니다.",
                                      "status": 200,
                                      "data": {
                                        "productId": 1,
                                        "name": "아이폰 13 Pro",
                                        "text": "깨끗한 상태의 아이폰입니다. 액정보호필름과 케이스 사용하여 관리했습니다.",
                                        "images": ["https://cdn.example.com/products/iphone13_1.jpg", "https://cdn.example.com/products/iphone13_2.jpg"],
                                        "type": "ITEM",
                                        "category": "OTHERS",
                                        "price": 120000,
                                        "boolSold": false,
                                        "adTierId": 1,
                                        "seller": {
                                          "userId": 123,
                                          "nickname": "판매자닉네임",
                                          "grade": 3,
                                          "className": "1반",
                                          "profileImage": "https://cdn.example.com/profile/seller.jpg"
                                        },
                                        "createdAt": "2025-01-01T00:00:00Z",
                                        "updatedAt": "2025-01-01T00:00:00Z"
                                      },
                                      "timestamp": "2025-01-01T00:00:00Z"
                                    }
                                    """))),
                    @ApiResponse(responseCode = "404", description = "상품을 찾을 수 없음", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "ProductNotFound", summary = "상품을 찾을 수 없음 예시", value = """
                                    {
                                      "code": "PRODUCT_NOT_FOUND",
                                      "message": "요청한 상품을 찾을 수 없습니다.",
                                      "status": 404,
                                      "timestamp": "2025-01-01T00:00:00Z"
                                    }
                                    """)))
            }
    )
    ResponseEntity<? extends BaseResponse> getProductDetail(
            @Parameter(description = "상품 ID", example = "1")
            @PathVariable Integer productId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    );

    @Operation(
            summary = "상품 수정",
            description = "등록한 상품 정보를 수정합니다.",
            security = @SecurityRequirement(name = "BearerAuthentication"),
            responses = {
                    @ApiResponse(responseCode = "200", description = "상품 수정 성공", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProductDetailResponse.class),
                            examples = @ExampleObject(name = "ProductUpdateSuccess", summary = "상품 수정 성공 예시", value = """
                                    {
                                      "code": "PRODUCT_UPDATE_SUCCESS",
                                      "message": "상품이 성공적으로 수정되었습니다.",
                                      "status": 200,
                                      "data": {
                                        "productId": 1,
                                        "name": "아이폰 13 Pro Max (수정됨)",
                                        "text": "매우 깨끗한 상태의 아이폰입니다. 박스와 액세사리 포함입니다.",
                                        "images": ["https://cdn.example.com/products/updated_image1.jpg", "https://cdn.example.com/products/updated_image2.jpg"],
                                        "type": "ITEM",
                                        "category": "OTHERS",
                                        "price": 130000,
                                        "boolSold": false,
                                        "adTierId": 2,
                                        "seller": {
                                          "userId": 123,
                                          "nickname": "판매자닉네임",
                                          "profileImage": "https://cdn.example.com/profile/seller.jpg"
                                        },
                                        "createdAt": "2025-01-01T00:00:00Z",
                                        "updatedAt": "2025-01-01T01:30:00Z"
                                      },
                                      "timestamp": "2025-01-01T01:30:00Z"
                                    }
                                    """))),
                    @ApiResponse(responseCode = "400", description = "입력값 유효성 검증 실패", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "ProductUpdateValidationFail", summary = "상품 수정 유효성 검증 실패 예시", value = """
                                    {
                                      "code": "VALIDATION_FAILED",
                                      "message": "입력값이 유효하지 않습니다.",
                                      "status": 400,
                                      "timestamp": "2025-01-01T00:00:00Z",
                                      "data": {
                                        "path": "/api/products/1",
                                        "errors": [
                                          {
                                            "field": "name",
                                            "code": "PRODUCT_NAME_INVALID_LENGTH",
                                            "reason": "상품명은 1-100자 사이여야 합니다.",
                                            "rejectedValue": ""
                                          }
                                        ]
                                      }
                                    }
                                    """))),
                    @ApiResponse(responseCode = "403", description = "권한 없음", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "ProductAccessDenied", summary = "상품 수정 권한 없음 예시", value = """
                                    {
                                      "code": "PRODUCT_ACCESS_DENIED",
                                      "message": "해당 상품에 대한 권한이 없습니다.",
                                      "status": 403,
                                      "timestamp": "2025-01-01T00:00:00Z"
                                    }
                                    """))),
                    @ApiResponse(responseCode = "404", description = "상품을 찾을 수 없음", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "ProductNotFound", summary = "상품을 찾을 수 없음 예시", value = """
                                    {
                                      "code": "PRODUCT_NOT_FOUND",
                                      "message": "요청한 상품을 찾을 수 없습니다.",
                                      "status": 404,
                                      "timestamp": "2025-01-01T00:00:00Z"
                                    }
                                    """)))
            }
    )
    ResponseEntity<? extends BaseResponse> updateProduct(
            @Parameter(description = "상품 ID", example = "1")
            @PathVariable Integer productId,
            @Valid @RequestBody ProductUpdateRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    );

    @Operation(
            summary = "상품 삭제",
            description = "등록한 상품을 삭제합니다.",
            security = @SecurityRequirement(name = "BearerAuthentication"),
            responses = {
                    @ApiResponse(responseCode = "200", description = "상품 삭제 성공", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = SuccessResponse.class),
                            examples = @ExampleObject(name = "ProductDeleteSuccess", summary = "상품 삭제 성공 예시", value = """
                                    {
                                      "code": "PRODUCT_DELETE_SUCCESS",
                                      "message": "상품이 성공적으로 삭제되었습니다.",
                                      "status": 200,
                                      "timestamp": "2025-01-01T00:00:00Z"
                                    }
                                    """))),
                    @ApiResponse(responseCode = "400", description = "삭제 불가능한 상품", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "ProductCannotDelete", summary = "예치금이 있어 삭제 불가능한 상품 예시", value = """
                                    {
                                      "code": "PRODUCT_CANNOT_DELETE",
                                      "message": "예치금이 있는 상품은 삭제할 수 없습니다.",
                                      "status": 400,
                                      "timestamp": "2025-01-01T00:00:00Z"
                                    }
                                    """))),
                    @ApiResponse(responseCode = "403", description = "권한 없음", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "ProductAccessDenied", summary = "상품 삭제 권한 없음 예시", value = """
                                    {
                                      "code": "PRODUCT_ACCESS_DENIED",
                                      "message": "해당 상품에 대한 권한이 없습니다.",
                                      "status": 403,
                                      "timestamp": "2025-01-01T00:00:00Z"
                                    }
                                    """))),
                    @ApiResponse(responseCode = "404", description = "상품을 찾을 수 없음", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "ProductNotFound", summary = "상품을 찾을 수 없음 예시", value = """
                                    {
                                      "code": "PRODUCT_NOT_FOUND",
                                      "message": "요청한 상품을 찾을 수 없습니다.",
                                      "status": 404,
                                      "timestamp": "2025-01-01T00:00:00Z"
                                    }
                                    """)))
            }
    )
    ResponseEntity<? extends BaseResponse> deleteProduct(
            @Parameter(description = "상품 ID", example = "1")
            @PathVariable Integer productId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    );

    @Operation(
            summary = "유사 품목 조회",
            description = "지정된 상품과 유사한 상품들을 조회합니다. 유사도 점수 0.7점 이상인 상품만 반환됩니다.",
            security = @SecurityRequirement(name = "BearerAuthentication"),
            responses = {
                    @ApiResponse(responseCode = "200", description = "유사 품목 조회 성공", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = SimilarProductsResponse.class),
                            examples = @ExampleObject(name = "SimilarProductsSuccess", summary = "유사 품목 조회 성공 예시", value = """
                                    {
                                      "code": "SIMILAR_PRODUCTS_SUCCESS",
                                      "message": "유사 품목 조회가 완료되었습니다.",
                                      "status": 200,
                                      "data": {
                                        "baseProduct": {
                                          "id": 123,
                                          "name": "아이폰 15 프로",
                                          "category": "기타",
                                          "type": "아이템"
                                        },
                                        "similarProducts": [
                                          {
                                            "id": 124,
                                            "name": "아이폰 15",
                                            "price": 950000,
                                            "category": "기타",
                                            "type": "아이템",
                                            "imageUrl": "https://cdn.example.com/products/iphone15.jpg",
                                            "seller": {
                                              "id": 2,
                                              "nickname": "판매자A",
                                              "grade": 3,
                                              "className": "1반"
                                            },
                                            "similarityScore": 0.95,
                                            "createdAt": "2025-01-01T00:00:00Z"
                                          }
                                        ],
                                        "totalCount": 1,
                                        "searchCriteria": {
                                          "categoryMatch": true,
                                          "typeMatch": true,
                                          "nameKeywords": ["아이폰", "15", "프로"]
                                        }
                                      },
                                      "timestamp": "2025-01-01T00:00:00Z"
                                    }
                                    """))),
                    @ApiResponse(responseCode = "404", description = "상품을 찾을 수 없음", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "ProductNotFound", summary = "상품을 찾을 수 없음 예시", value = """
                                    {
                                      "code": "PRODUCT_NOT_FOUND",
                                      "message": "요청한 상품을 찾을 수 없습니다.",
                                      "status": 404,
                                      "timestamp": "2025-01-01T00:00:00Z"
                                    }
                                    """)))
            }
    )
    ResponseEntity<? extends BaseResponse> getSimilarProducts(
            @Parameter(description = "기준 상품 ID", example = "123")
            @PathVariable Integer productId,
            @Parameter(description = "조회할 유사 상품 개수 (기본값: 5, 최대값: 5)", example = "5")
            @RequestParam(defaultValue = "5") Integer limit,
            @AuthenticationPrincipal CustomUserDetails userDetails
    );

    @Operation(
            summary = "카테고리 목록 조회",
            description = "상품 카테고리 목록을 조회합니다.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "카테고리 목록 조회 성공", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = CategoryListResponse.class),
                            examples = @ExampleObject(name = "CategoryListSuccess", summary = "카테고리 목록 조회 성공 예시", value = """
                                    {
                                      "code": "CATEGORY_LIST_SUCCESS",
                                      "message": "카테고리 목록을 성공적으로 조회했습니다.",
                                      "status": 200,
                                      "data": {
                                        "categories": [
                                          {
                                            "code": "STATIONERY",
                                            "name": "STATIONERY"
                                          },
                                          {
                                            "code": "CLOTHING",
                                            "name": "CLOTHING"
                                          },
                                          {
                                            "code": "HOBBIES",
                                            "name": "HOBBIES"
                                          },
                                          {
                                            "code": "BEAUTY",
                                            "name": "BEAUTY"
                                          },
                                          {
                                            "code": "BOOKS",
                                            "name": "BOOKS"
                                          },
                                          {
                                            "code": "OTHERS",
                                            "name": "OTHERS"
                                          }
                                        ]
                                      },
                                      "timestamp": "2025-01-01T00:00:00Z"
                                    }
                                    """)))
            }
    )
    ResponseEntity<? extends BaseResponse> getCategories();

    @Operation(
            summary = "예치금 조회",
            description = "상품의 예치금 목록을 조회합니다.",
            security = @SecurityRequirement(name = "BearerAuthentication"),
            responses = {
                    @ApiResponse(responseCode = "200", description = "예치금 조회 성공", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = DepositListResponse.class),
                            examples = @ExampleObject(name = "DepositListSuccess", summary = "예치금 조회 성공 예시", value = """
                                    {
                                      "code": "DEPOSIT_LIST_SUCCESS",
                                      "message": "예치금 목록을 성공적으로 조회했습니다.",
                                      "status": 200,
                                      "data": {
                                        "deposits": [
                                          {
                                            "depositId": 1,
                                            "userId": 101,
                                            "nickname": "구매자1",
                                            "price": 30000,
                                            "createdAt": "2025-01-01T10:00:00Z"
                                          },
                                          {
                                            "depositId": 2,
                                            "userId": 102,
                                            "nickname": "구매자2",
                                            "price": 25000,
                                            "createdAt": "2025-01-01T11:30:00Z"
                                          },
                                          {
                                            "depositId": 3,
                                            "userId": 103,
                                            "nickname": "구매자3",
                                            "price": 35000,
                                            "createdAt": "2025-01-01T14:15:00Z"
                                          }
                                        ],
                                        "totalAmount": 90000,
                                        "pagination": {
                                          "currentPage": 1,
                                          "pageSize": 20,
                                          "totalElements": 3,
                                          "totalPages": 1,
                                          "hasNext": false,
                                          "hasPrevious": false
                                        }
                                      },
                                      "timestamp": "2025-01-01T00:00:00Z"
                                    }
                                    """))),
                    @ApiResponse(responseCode = "403", description = "권한 없음", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "DepositAccessDenied", summary = "예치금 조회 권한 없음 예시", value = """
                                    {
                                      "code": "PRODUCT_ACCESS_DENIED",
                                      "message": "해당 상품에 대한 권한이 없습니다.",
                                      "status": 403,
                                      "timestamp": "2025-01-01T00:00:00Z"
                                    }
                                    """))),
                    @ApiResponse(responseCode = "404", description = "상품을 찾을 수 없음", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "ProductNotFound", summary = "상품을 찾을 수 없음 예시", value = """
                                    {
                                      "code": "PRODUCT_NOT_FOUND",
                                      "message": "요청한 상품을 찾을 수 없습니다.",
                                      "status": 404,
                                      "timestamp": "2025-01-01T00:00:00Z"
                                    }
                                    """)))
            }
    )
    ResponseEntity<? extends BaseResponse> getDeposits(
            @Parameter(description = "상품 ID", example = "1")
            @PathVariable Integer productId,
            @Parameter(description = "페이지 번호 (1부터 시작)", example = "1")
            @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "페이지당 항목 수", example = "20")
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal CustomUserDetails userDetails
    );
}
