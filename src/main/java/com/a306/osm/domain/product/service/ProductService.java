package com.a306.osm.domain.product.service;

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
import com.a306.osm.domain.user.entity.User;

public interface ProductService {

    /**
     * 상품을 등록합니다.
     *
     * @param request 상품 등록 요청 DTO
     * @param user    등록하는 사용자
     * @return 등록된 상품 정보가 담긴 응답 DTO
     */
    ProductCreateResponse createProduct(ProductCreateRequest request, User user);

    /**
     * 상품 목록을 조회합니다.
     *
     * @param type    상품 타입
     * @param request 상품 목록 조회 요청 DTO
     * @return 조회된 상품 목록 응답 DTO
     */
    ProductListResponse getProductList(String type, ProductListRequest request, User user);

    ProductListResponse getMyProductList(String type, ProductListRequest request, User user);

    /**
     * 상품을 검색합니다.
     *
     * @param request 상품 검색 요청 DTO
     * @return 검색된 상품 목록 응답 DTO
     */
    ProductListResponse searchProducts(ProductSearchRequest request, User user);

    /**
     * 상품 상세 정보를 조회합니다.
     *
     * @param productId 조회할 상품 ID
     * @return 상품 상세 정보 응답 DTO
     */
    ProductDetailResponse getProductDetail(Integer productId, User user);

    /**
     * 상품을 수정합니다.
     *
     * @param productId 수정할 상품 ID
     * @param request   상품 수정 요청 DTO
     * @param user      수정하는 사용자
     * @return 수정된 상품 정보가 담긴 응답 DTO
     */
    ProductDetailResponse updateProduct(Integer productId, ProductUpdateRequest request, User user);

    /**
     * 상품을 삭제합니다.
     *
     * @param productId 삭제할 상품 ID
     * @param user      삭제하는 사용자 ID
     */
    void deleteProduct(Integer productId, User user);

    /**
     * 카테고리 목록을 조회합니다.
     *
     * @return 카테고리 목록 응답 DTO
     */
    CategoryListResponse getCategories();

    /**
     * 상품의 예치금 목록을 조회합니다.
     *
     * @param productId 조회할 상품 ID
     * @param page      페이지 번호 (1부터 시작)
     * @param size      페이지당 항목 수
     * @param user      요청하는 사용자
     * @return 예치금 목록 응답 DTO
     */
    DepositListResponse getDeposits(Integer productId, int page, int size, User user);

    /**
     * 기준 상품과 유사한 상품들을 조회합니다.
     *
     * @param productId 기준 상품 ID
     * @param limit     반환할 최대 상품 수
     * @param user      요청하는 사용자
     * @return 유사 상품 목록과 검색 조건이 담긴 응답 DTO
     */
    SimilarProductsResponse getSimilarProducts(Integer productId, Integer limit, User user);
}
