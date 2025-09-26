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
import com.a306.osm.domain.product.dto.response.SimilarProductsResponse;
import com.a306.osm.domain.product.service.ProductService;
import com.a306.osm.global.constants.SuccessCode;
import com.a306.osm.global.dto.response.ApiResponseFactory;
import com.a306.osm.global.dto.response.BaseResponse;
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
                userDetails.getUser());
        return ApiResponseFactory.success(SuccessCode.PRODUCT_CREATE_SUCCESS, response);
    }

    @Override
    @GetMapping("/my-list")
    public ResponseEntity<? extends BaseResponse> getMyProductList(
            @RequestParam(value = "type", required = false) final String type,
            @Valid final ProductListRequest request,
            @AuthenticationPrincipal final CustomUserDetails userDetails) {

        final ProductListResponse response =
                productService.getMyProductList(type, request, userDetails.getUser());

        return ApiResponseFactory.success(SuccessCode.PRODUCT_LIST_SUCCESS, response);
    }

    @Override
    @GetMapping("/list/{type}")
    public ResponseEntity<? extends BaseResponse> getProductList(
            @PathVariable final String type,
            @Valid final ProductListRequest request,
            @AuthenticationPrincipal final CustomUserDetails userDetails) {
        final ProductListResponse response = productService.getProductList(type, request, userDetails.getUser());
        return ApiResponseFactory.success(SuccessCode.PRODUCT_LIST_SUCCESS, response);
    }

    @Override
    @GetMapping("/search")
    @SecurityRequirement(name = "BearerAuthentication")
    public ResponseEntity<? extends BaseResponse> searchProducts(@Valid final ProductSearchRequest request,
                                                                 @AuthenticationPrincipal final CustomUserDetails userDetails) {
        final ProductListResponse response = productService.searchProducts(request, userDetails.getUser());
        return ApiResponseFactory.success(SuccessCode.PRODUCT_SEARCH_SUCCESS, response);
    }

    @Override
    @GetMapping("/{productId}")
    @SecurityRequirement(name = "BearerAuthentication")
    public ResponseEntity<? extends BaseResponse> getProductDetail(@PathVariable final Integer productId,
                                                                   @AuthenticationPrincipal final CustomUserDetails userDetails) {
        final ProductDetailResponse response = productService.getProductDetail(productId, userDetails.getUser());
        return ApiResponseFactory.success(SuccessCode.PRODUCT_DETAIL_SUCCESS, response);
    }

    @Override
    @PutMapping("/{productId}")
    public ResponseEntity<? extends BaseResponse> updateProduct(
            @PathVariable final Integer productId,
            @Valid @RequestBody final ProductUpdateRequest request,
            @AuthenticationPrincipal final CustomUserDetails userDetails) {
        final ProductDetailResponse response = productService.updateProduct(productId, request,
                userDetails.getUser());
        return ApiResponseFactory.success(SuccessCode.PRODUCT_UPDATE_SUCCESS, response);
    }

    @Override
    @DeleteMapping("/{productId}")
    public ResponseEntity<? extends BaseResponse> deleteProduct(
            @PathVariable final Integer productId,
            @AuthenticationPrincipal final CustomUserDetails userDetails) {
        productService.deleteProduct(productId, userDetails.getUser());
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
                userDetails.getUser());
        return ApiResponseFactory.success(SuccessCode.DEPOSIT_LIST_SUCCESS, response);
    }

    @Override
    @GetMapping("/{productId}/similar")
    public ResponseEntity<? extends BaseResponse> getSimilarProducts(
            @PathVariable final Integer productId,
            @RequestParam(defaultValue = "5") final Integer limit,
            @AuthenticationPrincipal final CustomUserDetails userDetails) {
        final SimilarProductsResponse response = productService.getSimilarProducts(productId, limit,
                userDetails.getUser());
        return ApiResponseFactory.success(SuccessCode.SIMILAR_PRODUCTS_SUCCESS, response);
    }
}
