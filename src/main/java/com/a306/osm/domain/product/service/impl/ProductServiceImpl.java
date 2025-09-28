package com.a306.osm.domain.product.service.impl;

import static java.time.temporal.ChronoUnit.DAYS;

import com.a306.osm.domain.advertisement.entity.Advertisement;
import com.a306.osm.domain.advertisement.repository.AdvertisementRepository;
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
import com.a306.osm.domain.product.dto.response.SimilarProductsResponse;
import com.a306.osm.domain.product.dto.response.SimilarProductsResponse.SellerInfo;
import com.a306.osm.domain.product.dto.response.SimilarProductsResponse.SimilarProductInfo;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.product.mapper.ProductMapper;
import com.a306.osm.domain.product.repository.ProductRepository;
import com.a306.osm.domain.product.service.ProductService;
import com.a306.osm.domain.product.validator.ProductValidator;
import com.a306.osm.domain.trade.service.TradeService;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.domain.user.repository.UserRepository;
import com.a306.osm.global.constants.AdTier;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.constants.ProductCategory;
import com.a306.osm.global.constants.TradeType;
import com.a306.osm.global.exception.BusinessException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class ProductServiceImpl implements ProductService {

    private static final String LOG_PREFIX = "[ProductService] ";
    private static final int SEVEN_DAYS = 7;

    private final ProductRepository productRepository;
    private final DepositRepository depositRepository;
    private final UserRepository userRepository;
    private final ProductValidator productValidator;
    private final ProductMapper productMapper;
    private final AdvertisementRepository advertisementRepository;
    private final TradeService tradeService;

    @Override
    @Transactional
    public ProductCreateResponse createProduct(final ProductCreateRequest request, final User user) {
        User managedUser = userRepository.findUserWithSchoolById(user.getId())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        log.info(LOG_PREFIX + "상품 생성 시도: userId={}, name={}", managedUser.getId(), request.name());

        // 유효성 검증
        productValidator.validatePrice(request.price());
        productValidator.validateProfanity(request.name(), request.text());
        productValidator.validateImageUrls(request.images());
        productValidator.validateAdTier(request.adTierId(), managedUser.getSsal());
        log.debug(LOG_PREFIX + "상품 생성 유효성 검증 통과: name={}", request.name());

        // 상품 생성
        final Product product = Product.builder()
                .name(request.name())
                .text(request.text())
                .imageUrls(request.images())
                .type(TradeType.valueOf(request.type()))
                .category(ProductCategory.valueOf(request.category()))
                .price(request.price())
                .user(managedUser)
                .adTierId(request.adTierId())
                .build();

        final Product savedProduct = productRepository.save(product);
        log.info(LOG_PREFIX + "상품 생성 성공: productId={}", savedProduct.getId());

        // 광고 티어 설정 시 쌀 차감 및 광고 생성
        if (!Objects.isNull(request.adTierId())) {
            log.info(LOG_PREFIX + "광고 티어 설정 감지: adTierId={}", request.adTierId());
            processAdvertisement(managedUser, request.adTierId(), savedProduct);
        }

        return productMapper.toProductCreateResponse(savedProduct);
    }

    @Override
    public ProductListResponse getProductList(final String type, final ProductListRequest request, final User user) {
        // 카테고리 유효성 검증
        productValidator.validateCategory(request.category());

        final TradeType tradeType = type != null ? TradeType.valueOf(type) : null;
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
                user.getSchool().getId(), tradeType, category, request.boolSold(), sortBy, order, pageRequest);
        log.info(LOG_PREFIX + "상품 목록 조회 완료: totalElements={}", productPage.getTotalElements());

        return productMapper.toProductListResponse(productPage);
    }

    @Override
    public ProductListResponse getMyProductList(final String type, final ProductListRequest request, final User user) {
        productValidator.validateCategory(request.category());

        final TradeType tradeType = type != null ? TradeType.valueOf(type) : null;
        final ProductCategory category = request.category() != null && !request.category().trim().isEmpty() ?
                ProductCategory.valueOf(request.category().trim()) : null;

        final String sortBy = request.sortBy() != null ? request.sortBy() : "CREATED_AT";
        final String order = request.order() != null ? request.order() : "DESC";
        final int page = request.page() != null ? request.page() : 1;
        final int size = request.size() != null ? request.size() : 20;
        log.info(LOG_PREFIX + "상품 목록 조회: type={}, category={}, boolSold={}, sortBy={}, order={}, page={}, size={}",
                type, request.category(), request.boolSold(), sortBy, order, page, size);

        final PageRequest pageRequest = PageRequest.of(page - 1, size);

        final Page<Product> productPage = productRepository.findMyProductsWithFilters(
                user.getId(), tradeType, category, request.boolSold(), sortBy, order, pageRequest);
        log.info(LOG_PREFIX + "내 상품 목록 조회 완료: totalElements={}", productPage.getTotalElements());

        return productMapper.toProductListResponse(productPage);
    }

    @Override
    public ProductListResponse searchProducts(final ProductSearchRequest request, final User user) {
        // 카테고리 유효성 검증
        productValidator.validateCategory(request.category());

        final TradeType type = request.type() != null ?
                TradeType.valueOf(request.type()) : null;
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
        User managedUser = userRepository.findUserWithSchoolById(user.getId())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        log.info(LOG_PREFIX + "상품 수정 시도: productId={}, userId={}", productId, managedUser.getId());
        final Product product = getProductById(productId);

        productValidator.validateProductUpdate(product, managedUser, request.name(), request.text(), request.images(),
                request.price(), request.adTierId());

        // 광고 티어 변경 시 쌀 차감 (기존 티어와 다를 때만)
        if (request.adTierId() != null && !request.adTierId().equals(product.getAdTierId())) {
            log.info(LOG_PREFIX + "광고 티어 변경 감지: productId={}, from={}, to={}", productId, product.getAdTierId(),
                    request.adTierId());
            processAdvertisement(user, request.adTierId(), product);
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

        return productMapper.toDepositListResponse(depositPage, totalAmount);
    }

    @Override
    public SimilarProductsResponse getSimilarProducts(final Integer productId, final Integer limit, final User user) {
        log.info(LOG_PREFIX + "유사 상품 조회 시도: productId={}, limit={}, userId={}", productId, limit, user.getId());

        // limit 검증
        if (limit < 1 || limit > 20) {
            log.warn(LOG_PREFIX + "유효하지 않은 limit 값: limit={}", limit);
            throw new BusinessException(ErrorCode.PRODUCT_INVALID_LIMIT);
        }

        Product baseProduct = productRepository.findActiveProductById(productId)
                .orElseThrow(() -> {
                    log.warn(LOG_PREFIX + "기준 상품을 찾을 수 없음: productId={}", productId);
                    return new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
                });

        productValidator.validateSellerAndBuyerSchool(baseProduct.getUser(), user.getSchool());

        List<Product> candidateProducts = productRepository.findSimilarProductsBySchool(
                productId, user.getSchool().getId(), baseProduct.getType(), PageRequest.of(0, limit * 3));

        List<SimilarProductInfo> similarProducts = candidateProducts.stream()
                .map(product -> calculateSimilarity(baseProduct, product))
                .filter(similarProduct -> similarProduct.similarityScore() >= 0.7) // 0.7점 이상만 필터링
                .sorted(Comparator.comparingDouble(SimilarProductInfo::similarityScore).reversed())
                .limit(limit)
                .toList();

        log.info(LOG_PREFIX + "유사 상품 조회 완료: productId={}, foundSimilar={}", productId, similarProducts.size());

        return productMapper.toSimilarProductsResponse(baseProduct, similarProducts, user.getSchool());
    }

    SimilarProductInfo calculateSimilarity(Product baseProduct, Product candidateProduct) {
        double categoryScore = calculateCategoryScore(baseProduct, candidateProduct);
        double nameScore = calculateNameScore(baseProduct, candidateProduct);

        double totalScore = (categoryScore * 0.6) + (nameScore * 0.4);

        return new SimilarProductInfo(
                candidateProduct.getId(),
                candidateProduct.getName(),
                candidateProduct.getPrice(),
                candidateProduct.getCategory().getDescription(),
                candidateProduct.getType().getName(),
                CollectionUtils.isEmpty(candidateProduct.getImageUrls()) ? null
                        : candidateProduct.getImageUrls().get(0),
                new SellerInfo(
                        candidateProduct.getUser().getId(),
                        candidateProduct.getUser().getNickname(),
                        candidateProduct.getUser().getGrade(),
                        candidateProduct.getUser().getClassName()
                ),
                totalScore,
                candidateProduct.getFromDate(),
                candidateProduct.getToDate(),
                candidateProduct.getCreatedAt()
        );
    }

    double calculateCategoryScore(Product baseProduct, Product candidateProduct) {
        return baseProduct.getCategory().equals(candidateProduct.getCategory()) ? 1.0 : 0.0;
    }


    double calculateNameScore(Product baseProduct, Product candidateProduct) {
        List<String> baseKeywords = extractKeywords(baseProduct.getName());
        List<String> candidateKeywords = extractKeywords(candidateProduct.getName());

        if (baseKeywords.isEmpty() || candidateKeywords.isEmpty()) {
            return 0.0;
        }

        long matchingKeywords = baseKeywords.stream()
                .mapToLong(keyword -> candidateKeywords.stream()
                        .mapToLong(candidateKeyword ->
                                candidateKeyword.toLowerCase().contains(keyword.toLowerCase()) ||
                                        keyword.toLowerCase().contains(candidateKeyword.toLowerCase()) ? 1 : 0)
                        .sum())
                .sum();

        return (double) matchingKeywords / Math.max(baseKeywords.size(), candidateKeywords.size());
    }

    List<String> extractKeywords(String name) {
        return Arrays.stream(name.trim().split("\\s+"))
                .filter(keyword -> keyword.length() > 1)
                .map(String::toLowerCase)
                .distinct()
                .toList();
    }

    private Product getProductById(final Integer productId) {
        return productRepository.findByIdAndBoolActiveTrue(productId)
                .orElseThrow(() -> {
                    log.warn(LOG_PREFIX + "상품을 찾을 수 없음: productId={}", productId);
                    return new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
                });
    }

    private void processAdvertisement(final User user, final int adTierId, final Product product) {
        final AdTier adTier = AdTier.fromId(adTierId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_AD_TIER_INVALID));

        Optional<Advertisement> existingAdOpt = advertisementRepository.findByProduct(product);
        if (existingAdOpt.isPresent()) {
            Advertisement advertisement = existingAdOpt.get();
            // 7일 쿨다운 체크
            if (DAYS.between(advertisement.getUpdatedAt(), LocalDateTime.now()) <= SEVEN_DAYS) {
                throw new BusinessException(ErrorCode.ADVERTISEMENT_UPDATE_COOLDOWN);
            }
        }

        final int requiredSsal = adTier.getRequiredSsal();
        if (requiredSsal > 0) {
            log.info(LOG_PREFIX + "사용자 {}의 쌀 {}개 차감 (광고 티어 {})", user.getId(), requiredSsal, adTierId);
            user.deductSsal(requiredSsal);
            userRepository.save(user);
            tradeService.createTradeHistory(user.getId(), TradeType.ADVERTISEMENT.getDescription(), -requiredSsal,
                    TradeType.ADVERTISEMENT);
        }

        // --- Ad Creation/Update ---
        if (existingAdOpt.isPresent()) {
            // Update existing ad
            Advertisement advertisement = existingAdOpt.get();
            log.info(LOG_PREFIX + "기존 광고 업데이트 시도: adId={}", advertisement.getId());
            advertisement.updateAd(adTier);
            advertisementRepository.save(advertisement);
            log.info(LOG_PREFIX + "기존 광고 업데이트 완료: adId={}, newTier={}", advertisement.getId(), adTier);
        } else {
            // Create new ad
            log.info(LOG_PREFIX + "기존 광고 없음. 새로 생성: productId={}", product.getId());
            Advertisement advertisement = Advertisement.builder()
                    .product(product)
                    .adTier(adTier)
                    .build();
            advertisementRepository.save(advertisement);
        }

        log.info(LOG_PREFIX + "광고 생성/수정 성공: productId={}, adTierId={}", product.getId(), adTierId);
    }
}
