package com.a306.osm.domain.product.service.impl;

import com.a306.osm.domain.deposit.dto.response.DepositListResponse;
import com.a306.osm.domain.deposit.entity.Deposit;
import com.a306.osm.domain.deposit.repository.DepositRepository;
import com.a306.osm.domain.product.dto.request.ProductCreateRequest;
import com.a306.osm.domain.product.dto.request.ProductListRequest;
import com.a306.osm.domain.product.dto.request.ProductSearchRequest;
import com.a306.osm.domain.product.dto.request.ProductUpdateRequest;
import com.a306.osm.domain.product.dto.response.CategoryListResponse;
import com.a306.osm.domain.product.dto.response.ProductCreateResponse;
import com.a306.osm.domain.product.dto.response.ProductDetailResponse;
import com.a306.osm.domain.product.dto.response.ProductListResponse;
import com.a306.osm.domain.product.entity.AdTier;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.product.entity.ProductCategory;
import com.a306.osm.domain.product.entity.ProductType;
import com.a306.osm.domain.product.mapper.ProductMapper;
import com.a306.osm.domain.product.repository.ProductRepository;
import com.a306.osm.domain.product.service.ProductService;
import com.a306.osm.domain.product.validator.ProductValidator;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.domain.user.repository.UserRepository;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class ProductServiceImpl implements ProductService {

    private static final String LOG_PREFIX = "[ProductService] ";

    private final ProductRepository productRepository;
    private final DepositRepository depositRepository;
    private final UserRepository userRepository;
    private final ProductValidator productValidator;
    private final ProductMapper productMapper;

    @Override
    @Transactional
    public ProductCreateResponse createProduct(final ProductCreateRequest request, final User user) {
        log.info(LOG_PREFIX + "상품 생성 시도: userId={}, name={}", user.getId(), request.name());

        // 유효성 검증
        productValidator.validatePrice(request.price());
        productValidator.validateProfanity(request.name(), request.text());
        productValidator.validateImageUrls(request.images());
        productValidator.validateAdTier(request.adTierId(), user.getSsal());
        log.debug(LOG_PREFIX + "상품 생성 유효성 검증 통과: name={}", request.name());

        // 광고 티어 설정 시 쌀 차감
        if (request.adTierId() != null) {
            log.info(LOG_PREFIX + "광고 티어 설정 감지: adTierId={}", request.adTierId());
            deductSsalForAdTier(user, request.adTierId());
        }

        // 상품 생성
        final Product product = Product.builder()
                .name(request.name())
                .text(request.text())
                .imageUrls(request.images())
                .type(ProductType.valueOf(request.type()))
                .category(ProductCategory.valueOf(request.category()))
                .price(request.price())
                .user(user)
                .adTierId(request.adTierId())
                .build();

        final Product savedProduct = productRepository.save(product);
        log.info(LOG_PREFIX + "상품 생성 성공: productId={}", savedProduct.getId());

        return productMapper.toProductCreateResponse(savedProduct);
    }

    @Override
    public ProductListResponse getProductList(final String type, final ProductListRequest request, final User user) {
        // 카테고리 유효성 검증
        productValidator.validateCategory(request.category());

        final ProductType productType = type != null ? ProductType.valueOf(type) : null;
        final ProductCategory category = request.category() != null && !request.category().trim().isEmpty() ?
                ProductCategory.valueOf(request.category().trim()) : null;

        final String sortBy = request.sortBy() != null ? request.sortBy() : "CREATED_AT";
        final String order = request.order() != null ? request.order() : "DESC";
        final int page = request.page() != null ? request.page() : 1;
        final int size = request.size() != null ? request.size() : 20;
        log.info(LOG_PREFIX + "상품 목록 조회: type={}, category={}, boolSold={}, sortBy={}, order={}, page={}, size={}",
                type, request.category(), request.boolSold(), sortBy, order, page, size);

        final PageRequest pageRequest = PageRequest.of(page - 1, size); // 1-based를 0-based로 변환

        final Page<Product> productPage = productRepository.findProductsWithFilters(
                user.getSchool().getId(), productType, category, request.boolSold(), sortBy, order, pageRequest);
        log.info(LOG_PREFIX + "상품 목록 조회 완료: totalElements={}", productPage.getTotalElements());

        return productMapper.toProductListResponse(productPage);
    }

    @Override
    public ProductListResponse searchProducts(final ProductSearchRequest request, final User user) {
        // 카테고리 유효성 검증
        productValidator.validateCategory(request.category());

        final ProductType type = request.type() != null ?
                ProductType.valueOf(request.type()) : null;
        final ProductCategory category = request.category() != null && !request.category().trim().isEmpty() ?
                ProductCategory.valueOf(request.category().trim()) : null;

        final int page = request.page() != null ? request.page() : 1;
        final int size = request.size() != null ? request.size() : 20;
        final PageRequest pageRequest = PageRequest.of(page - 1, size); // 1-based를 0-based로 변환
        log.info(LOG_PREFIX + "상품 검색: keyword='{}', type={}, category={}, priceMin={}, priceMax={}, page={}, size={}",
                request.keyword(), request.type(), request.category(), request.priceMin(), request.priceMax(), page,
                size);

        final Page<Product> productPage = productRepository.searchProducts(
                user.getSchool().getId(), request.keyword(), type, category, request.priceMin(), request.priceMax(),
                pageRequest);
        log.info(LOG_PREFIX + "상품 검색 완료: totalElements={}", productPage.getTotalElements());

        return productMapper.toProductListResponse(productPage);
    }

    @Override
    public ProductDetailResponse getProductDetail(final Integer productId, final User user) {
        log.info(LOG_PREFIX + "상품 상세 조회 시도: productId={}, userId={}", productId, user.getId());
        final Product product = getProductById(productId);
        final User seller = product.getUser();

        productValidator.validateSellerAndBuyerSchool(seller, user.getSchool());
        log.debug(LOG_PREFIX + "상품 상세 조회 완료: productId={}, sellerId={}", product.getId(), seller.getId());

        return productMapper.toProductDetailResponse(product, seller);
    }

    @Override
    @Transactional
    public ProductDetailResponse updateProduct(final Integer productId, final ProductUpdateRequest request,
                                               final User user) {
        log.info(LOG_PREFIX + "상품 수정 시도: productId={}, userId={}", productId, user.getId());
        final Product product = getProductById(productId);

        // 권한 검증
        if (!product.isOwner(user)) {
            log.warn(LOG_PREFIX + "수정 권한 없음: productId={}, userId={}", productId, user.getId());
            throw new BusinessException(ErrorCode.PRODUCT_ACCESS_DENIED);
        }

        // 수정 가능 여부 검증
        if (!product.canBeModified()) {
            log.warn(LOG_PREFIX + "수정 불가 상태: productId={}", productId);
            throw new BusinessException(ErrorCode.PRODUCT_CANNOT_MODIFY);
        }

        // 유효성 검증
        productValidator.validatePrice(request.price());
        productValidator.validateProfanity(request.name(), request.text());
        productValidator.validateImageUrls(request.images());
        productValidator.validateAdTier(request.adTierId(), user.getSsal());
        log.debug(LOG_PREFIX + "상품 수정 유효성 검증 통과: productId={}", productId);

        // 광고 티어 변경 시 쌀 차감 (기존 티어와 다를 때만)
        if (request.adTierId() != null && !request.adTierId().equals(product.getAdTierId())) {
            log.info(LOG_PREFIX + "광고 티어 변경 감지: productId={}, from={}, to={}", productId, product.getAdTierId(),
                    request.adTierId());
            deductSsalForAdTier(user, request.adTierId());
        }

        // 상품 수정
        product.updateProduct(
                request.name(),
                request.text(),
                request.images(),
                ProductCategory.valueOf(request.category()),
                request.price(),
                request.adTierId()
        );

        final Product updatedProduct = productRepository.save(product);
        log.info(LOG_PREFIX + "상품 수정 성공: productId={}", updatedProduct.getId());

        return productMapper.toProductDetailResponse(updatedProduct, user);
    }

    @Override
    @Transactional
    public void deleteProduct(final Integer productId, final User user) {
        log.info(LOG_PREFIX + "상품 삭제 시도: productId={}, userId={}", productId, user.getId());
        final Product product = getProductById(productId);

        // 권한 검증
        if (!product.isOwner(user)) {
            log.warn(LOG_PREFIX + "삭제 권한 없음: productId={}, userId={}", productId, user.getId());
            throw new BusinessException(ErrorCode.PRODUCT_ACCESS_DENIED);
        }

        // 삭제 가능 여부 검증 (예치금 확인)
        if (depositRepository.existsActiveDepositsByProductId(productId)) {
            log.warn(LOG_PREFIX + "예치금 활성화로 삭제 불가: productId={}", productId);
            throw new BusinessException(ErrorCode.PRODUCT_CANNOT_DELETE);
        }

        if (!product.canBeDeleted()) {
            log.warn(LOG_PREFIX + "삭제 불가 상태: productId={}", productId);
            throw new BusinessException(ErrorCode.PRODUCT_CANNOT_DELETE);
        }

        // 소프트 삭제
        product.softDelete();
        productRepository.save(product);
        log.info(LOG_PREFIX + "상품 삭제 처리 완료(soft delete): productId={}", productId);
    }

    @Override
    public CategoryListResponse getCategories() {
        log.info(LOG_PREFIX + "카테고리 목록 조회");
        return productMapper.toCategoryListResponse();
    }

    @Override
    public DepositListResponse getDeposits(final Integer productId, final int page, final int size,
                                           final User user) {

        log.info(LOG_PREFIX + "예치금 목록 조회 시도: productId={}, userId={}, page={}, size={}", productId, user.getId(), page,
                size);
        Product product = getProductById(productId);
        productValidator.validateSellerAndUserSchool(product.getUser(), user);
        final PageRequest pageRequest = PageRequest.of(page - 1, size); // 1-based를 0-based로 변환
        final Page<Deposit> depositPage = depositRepository.findActiveDepositsByProductId(productId, pageRequest);
        final int totalAmount = depositRepository.getTotalPriceByProductId(productId);
        log.info(LOG_PREFIX + "예치금 목록 조회 완료: productId={}, totalElements={}, totalAmount={}",
                productId, depositPage.getTotalElements(), totalAmount);

        return productMapper.toDepositListResponse(depositPage, totalAmount, userRepository);
    }

    private Product getProductById(final Integer productId) {
        return productRepository.findByIdAndBoolActiveTrue(productId)
                .orElseThrow(() -> {
                    log.warn(LOG_PREFIX + "상품을 찾을 수 없음: productId={}", productId);
                    return new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
                });
    }

    private void deductSsalForAdTier(final User user, final int adTierId) {
        final int requiredSsal = AdTier.fromId(adTierId)
                .map(AdTier::getRequiredSsal)
                .orElse(0);

        // 실제 쌀 차감 로직은 User 서비스에서 처리하거나 별도 구현 필요
        if (requiredSsal > 0) {
            log.info(LOG_PREFIX + "사용자 {}의 쌀 {}개 차감 (광고 티어 {})", user.getId(), requiredSsal, adTierId);
        } else {
            log.debug(LOG_PREFIX + "유효하지 않은 광고 티어 또는 미지정: adTierId={}", adTierId);
        }
    }
}
