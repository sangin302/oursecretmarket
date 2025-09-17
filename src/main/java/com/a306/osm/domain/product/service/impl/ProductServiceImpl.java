package com.a306.osm.domain.product.service.impl;

import com.a306.osm.domain.product.dto.request.ProductCreateRequest;
import com.a306.osm.domain.product.dto.request.ProductListRequest;
import com.a306.osm.domain.product.dto.request.ProductSearchRequest;
import com.a306.osm.domain.product.dto.request.ProductUpdateRequest;
import com.a306.osm.domain.product.dto.response.CategoryListResponse;
import com.a306.osm.domain.deposit.dto.response.DepositListResponse;
import com.a306.osm.domain.product.dto.response.ProductCreateResponse;
import com.a306.osm.domain.product.dto.response.ProductDetailResponse;
import com.a306.osm.domain.product.dto.response.ProductListResponse;
import com.a306.osm.domain.deposit.entity.Deposit;
import com.a306.osm.domain.deposit.repository.DepositRepository;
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

    private final ProductRepository productRepository;
    private final DepositRepository depositRepository;
    private final UserRepository userRepository;
    private final ProductValidator productValidator;
    private final ProductMapper productMapper;

    @Override
    @Transactional
    public ProductCreateResponse createProduct(final ProductCreateRequest request, final Integer userId) {
        // 사용자 조회
        final User user = getUserById(userId);
        
        // 유효성 검증
        productValidator.validatePrice(request.price());
        productValidator.validateProfanity(request.name(), request.text());
        productValidator.validateImageUrls(request.images());
        productValidator.validateAdTier(request.adTierId(), user.getSsal());

        // 광고 티어 설정 시 쌀 차감
        if (request.adTierId() != null) {
            deductSsalForAdTier(user, request.adTierId());
        }

        // 상품 생성
        final Product product = Product.builder()
                .name(request.name())
                .text(request.text())
                .imageUrls(request.images())
                .type(ProductType.valueOf(convertTypeToEnum(request.type())))
                .category(ProductCategory.valueOf(convertCategoryToEnum(request.category())))
                .price(request.price())
                .userId(userId)
                .adTierId(request.adTierId())
                .build();

        final Product savedProduct = productRepository.save(product);

        return productMapper.toProductCreateResponse(savedProduct);
    }

    @Override
    public ProductListResponse getProductList(final String type, final ProductListRequest request) {
        final ProductType productType = type != null ? ProductType.valueOf(convertTypeToEnum(type)) : null;
        final ProductCategory category = request.category() != null ? 
                ProductCategory.valueOf(convertCategoryToEnum(request.category())) : null;
        
        final String sortBy = request.sortBy() != null ? request.sortBy() : "CREATED_AT";
        final String order = request.order() != null ? request.order() : "DESC";
        final int page = request.page() != null ? request.page() : 1;
        final int size = request.size() != null ? request.size() : 20;

        final PageRequest pageRequest = PageRequest.of(page - 1, size); // 1-based를 0-based로 변환
        
        final Page<Product> productPage = productRepository.findProductsWithFilters(
                productType, category, request.boolSold(), sortBy, order, pageRequest);

        return productMapper.toProductListResponse(productPage);
    }

    @Override
    public ProductListResponse searchProducts(final ProductSearchRequest request) {
        final ProductType type = request.type() != null ? 
                ProductType.valueOf(convertTypeToEnum(request.type())) : null;
        final ProductCategory category = request.category() != null ? 
                ProductCategory.valueOf(convertCategoryToEnum(request.category())) : null;
        
        final int page = request.page() != null ? request.page() : 1;
        final int size = request.size() != null ? request.size() : 20;
        final PageRequest pageRequest = PageRequest.of(page - 1, size); // 1-based를 0-based로 변환

        final Page<Product> productPage = productRepository.searchProducts(
                request.keyword(), type, category, request.priceMin(), request.priceMax(), pageRequest);

        return productMapper.toProductListResponse(productPage);
    }

    @Override
    public ProductDetailResponse getProductDetail(final Integer productId) {
        final Product product = getProductById(productId);
        final User seller = getUserById(product.getUserId());
        
        return productMapper.toProductDetailResponse(product, seller);
    }

    @Override
    @Transactional
    public ProductDetailResponse updateProduct(final Integer productId, final ProductUpdateRequest request,
                                               final Integer userId) {
        final Product product = getProductById(productId);
        
        // 권한 검증
        if (!product.isOwner(userId)) {
            throw new BusinessException(ErrorCode.PRODUCT_ACCESS_DENIED);
        }
        
        // 수정 가능 여부 검증
        if (!product.canBeModified()) {
            throw new BusinessException(ErrorCode.PRODUCT_CANNOT_MODIFY);
        }

        // 사용자 조회 (광고 티어 변경 시 쌀 검증용)
        final User user = getUserById(userId);
        
        // 유효성 검증
        productValidator.validatePrice(request.price());
        productValidator.validateProfanity(request.name(), request.text());
        productValidator.validateImageUrls(request.images());
        productValidator.validateAdTier(request.adTierId(), user.getSsal());

        // 광고 티어 변경 시 쌀 차감 (기존 티어와 다를 때만)
        if (request.adTierId() != null && !request.adTierId().equals(product.getAdTierId())) {
            deductSsalForAdTier(user, request.adTierId());
        }

        // 상품 수정
        product.updateProduct(
                request.name(), 
                request.text(), 
                request.images(),
                ProductCategory.valueOf(convertCategoryToEnum(request.category())),
                request.price(),
                request.adTierId()
        );

        final Product updatedProduct = productRepository.save(product);
        
        return productMapper.toProductDetailResponse(updatedProduct, user);
    }

    @Override
    @Transactional
    public void deleteProduct(final Integer productId, final Integer userId) {
        final Product product = getProductById(productId);
        
        // 권한 검증
        if (!product.isOwner(userId)) {
            throw new BusinessException(ErrorCode.PRODUCT_ACCESS_DENIED);
        }
        
        // 삭제 가능 여부 검증 (예치금 확인)
        if (depositRepository.existsActiveDepositsByProductId(productId.intValue())) {
            throw new BusinessException(ErrorCode.PRODUCT_CANNOT_DELETE);
        }
        
        if (!product.canBeDeleted()) {
            throw new BusinessException(ErrorCode.PRODUCT_CANNOT_DELETE);
        }

        // 소프트 삭제
        product.softDelete();
        productRepository.save(product);
    }

    @Override
    public CategoryListResponse getCategories() {
        return productMapper.toCategoryListResponse();
    }

    @Override
    public DepositListResponse getDeposits(final Integer productId, final int page, final int size, final Integer userId) {
        final Product product = getProductById(productId);
        
        // 상품 소유자만 예치금 목록을 조회할 수 있음
        if (!product.isOwner(userId)) {
            throw new BusinessException(ErrorCode.PRODUCT_ACCESS_DENIED);
        }
        
        final PageRequest pageRequest = PageRequest.of(page - 1, size); // 1-based를 0-based로 변환
        final Page<Deposit> depositPage = depositRepository.findActiveDepositsByProductId(productId, pageRequest);
        final int totalAmount = depositRepository.getTotalPriceByProductId(productId.intValue());

        return productMapper.toDepositListResponse(depositPage, totalAmount, userRepository);
    }

    private Product getProductById(final Integer productId) {
        return productRepository.findByIdAndBoolActiveTrue(productId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));
    }

    private User getUserById(final int userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
    }

    private void deductSsalForAdTier(final User user, final int adTierId) {
        final int requiredSsal = switch (adTierId) {
            case 1 -> 100000; // PREMIUM
            case 2 -> 70000;  // BASIC
            case 3 -> 50000;  // LITE
            default -> 0;
        };
        
        // 실제 쌀 차감 로직은 User 서비스에서 처리하거나 별도 구현 필요
        log.info("사용자 {}의 쌀 {}개 차감 (광고 티어 {})", user.getId(), requiredSsal, adTierId);
    }

    private String convertTypeToEnum(final String type) {
        return switch (type) {
            case "MANITO" -> "MANITO";
            case "ITEM" -> "ITEM";
            default -> type;
        };
    }

    private String convertCategoryToEnum(final String category) {
        return switch (category) {
            case "학용품" -> "STATIONERY";
            case "의류" -> "CLOTHING";
            case "취미" -> "HOBBIES";
            case "미용" -> "BEAUTY";
            case "도서" -> "BOOKS";
            case "기타" -> "OTHERS";
            default -> category;
        };
    }
}
