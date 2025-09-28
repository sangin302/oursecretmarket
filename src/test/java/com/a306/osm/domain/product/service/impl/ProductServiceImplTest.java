package com.a306.osm.domain.product.service.impl;

import static com.a306.osm.global.constants.ErrorCode.ADVERTISEMENT_UPDATE_COOLDOWN;
import static com.a306.osm.global.constants.ErrorCode.PRODUCT_ACCESS_DENIED;
import static com.a306.osm.global.constants.ErrorCode.PRODUCT_CANNOT_DELETE;
import static com.a306.osm.global.constants.ErrorCode.PRODUCT_CANNOT_MODIFY;
import static com.a306.osm.global.constants.ErrorCode.PRODUCT_INVALID_LIMIT;
import static com.a306.osm.global.constants.ErrorCode.PRODUCT_NOT_FOUND;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.times;
import static org.mockito.BDDMockito.verify;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;

import com.a306.osm.domain.advertisement.entity.Advertisement;
import com.a306.osm.domain.advertisement.repository.AdvertisementRepository;
import com.a306.osm.domain.deposit.dto.response.DepositListResponse;
import com.a306.osm.domain.deposit.entity.Deposit;
import com.a306.osm.domain.deposit.repository.DepositRepository;
import com.a306.osm.domain.product.dto.request.ProductCreateRequest;
import com.a306.osm.domain.product.dto.request.ProductListRequest;
import com.a306.osm.domain.product.dto.request.ProductSearchRequest;
import com.a306.osm.domain.product.dto.request.ProductUpdateRequest;
import com.a306.osm.domain.product.dto.response.ProductCreateResponse;
import com.a306.osm.domain.product.dto.response.ProductDetailResponse;
import com.a306.osm.domain.product.dto.response.ProductListResponse;
import com.a306.osm.domain.product.dto.response.SimilarProductsResponse;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.product.mapper.ProductMapper;
import com.a306.osm.domain.product.repository.ProductRepository;
import com.a306.osm.domain.product.validator.ProductValidator;
import com.a306.osm.domain.school.entity.School;
import com.a306.osm.domain.trade.service.TradeService;
import com.a306.osm.domain.trade.service.impl.TradeServiceImpl;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.domain.user.repository.UserRepository;
import com.a306.osm.global.constants.AdTier;
import com.a306.osm.global.constants.ProductCategory;
import com.a306.osm.global.constants.TradeType;
import com.a306.osm.global.exception.BusinessException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @InjectMocks
    private ProductServiceImpl productService;

    @Mock
    private TradeService tradeService;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private DepositRepository depositRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private AdvertisementRepository advertisementRepository;
    @Mock
    private ProductValidator productValidator;
    @Mock
    private ProductMapper productMapper;

    // Common mock objects
    private final User user = mock(User.class);
    private final User seller = mock(User.class);
    private final School school = mock(School.class);
    private final Product product = createProduct(seller);

    @Test
    void 상품등록을_성공한다() {
        // given
        ProductCreateRequest request = createProductCreateRequest();
        ProductCreateResponse response = createProductCreateResponse();

        lenient().doNothing().when(productValidator).validatePrice(anyInt());
        lenient().doNothing().when(productValidator).validateProfanity(any(), any());
        lenient().doNothing().when(productValidator).validateImageUrls(any());
        lenient().doNothing().when(productValidator).validateAdTier(any(), anyInt());
        given(user.getId()).willReturn(1);
        given(userRepository.findUserWithSchoolById(1)).willReturn(Optional.of(user));
        given(productRepository.save(any(Product.class))).willReturn(product);
        given(productMapper.toProductCreateResponse(any(Product.class))).willReturn(response);

        // when
        ProductCreateResponse result = productService.createProduct(request, user);

        // then
        assertThat(result).isNotNull();
        verify(productValidator, times(1)).validatePrice(50000);
        verify(productValidator, times(1)).validateProfanity("아이폰 13", "깨끗한 상태의 아이폰입니다");
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Nested
    @DisplayName("상품 목록 조회 테스트")
    class GetProductListTests {

        @Test
        void 카테고리가_null일때_모든_카테고리_상품을_조회한다() {
            // given
            String type = "ITEM";
            ProductListRequest request = new ProductListRequest(1, 20, null, false, "CREATED_AT", "DESC");
            Page<Product> productPage = new PageImpl<>(List.of(product), PageRequest.of(0, 20), 1);
            ProductListResponse expectedResponse = createProductListResponse();

            given(user.getSchool()).willReturn(school);
            given(school.getId()).willReturn(1);
            lenient().doNothing().when(productValidator).validateCategory(null);
            given(productRepository.findProductsWithFilters(
                    eq(1), eq(TradeType.ITEM), eq(null), eq(false), eq("CREATED_AT"), eq("DESC"),
                    any(PageRequest.class)))
                    .willReturn(productPage);
            given(productMapper.toProductListResponse(productPage)).willReturn(expectedResponse);

            // when
            ProductListResponse result = productService.getProductList(type, request, user);

            // then
            assertThat(result).isNotNull();
            verify(productValidator, times(1)).validateCategory(null);
            verify(productRepository, times(1)).findProductsWithFilters(
                    eq(1), eq(TradeType.ITEM), eq(null), eq(false), eq("CREATED_AT"), eq("DESC"),
                    any(PageRequest.class));
        }

        @Test
        void 유효한_카테고리가_있을때_해당_카테고리_상품을_조회한다() {
            // given
            String type = "ITEM";
            ProductListRequest request = new ProductListRequest(1, 20, "OTHERS", false, "CREATED_AT", "DESC");
            Page<Product> productPage = new PageImpl<>(List.of(product), PageRequest.of(0, 20), 1);
            ProductListResponse expectedResponse = createProductListResponse();

            given(user.getSchool()).willReturn(school);
            given(school.getId()).willReturn(1);
            lenient().doNothing().when(productValidator).validateCategory("OTHERS");
            given(productRepository.findProductsWithFilters(
                    eq(1), eq(TradeType.ITEM), eq(ProductCategory.OTHERS), eq(false), eq("CREATED_AT"), eq("DESC"),
                    any(PageRequest.class)))
                    .willReturn(productPage);
            given(productMapper.toProductListResponse(productPage)).willReturn(expectedResponse);

            // when
            ProductListResponse result = productService.getProductList(type, request, user);

            // then
            assertThat(result).isNotNull();
            verify(productValidator, times(1)).validateCategory("OTHERS");
            verify(productRepository, times(1)).findProductsWithFilters(
                    eq(1), eq(TradeType.ITEM), eq(ProductCategory.OTHERS), eq(false), eq("CREATED_AT"), eq("DESC"),
                    any(PageRequest.class));
        }
    }

    @Nested
    @DisplayName("상품 검색 테스트")
    class SearchProductsTests {
        @Test
        void 상품검색을_성공한다() {
            // given
            ProductSearchRequest request = new ProductSearchRequest("아이폰", 1, 20, "OTHERS", "ITEM", 10000, 100000);
            Page<Product> productPage = new PageImpl<>(List.of(product), PageRequest.of(0, 20), 1);
            ProductListResponse expectedResponse = createProductListResponse();

            given(user.getSchool()).willReturn(school);
            given(school.getId()).willReturn(1);
            lenient().doNothing().when(productValidator).validateCategory("OTHERS");
            given(productRepository.searchProducts(
                    eq(1), eq("아이폰"), eq(TradeType.ITEM), eq(ProductCategory.OTHERS), eq(10000), eq(100000),
                    any(PageRequest.class)))
                    .willReturn(productPage);
            given(productMapper.toProductListResponse(productPage)).willReturn(expectedResponse);

            // when
            ProductListResponse result = productService.searchProducts(request, user);

            // then
            assertThat(result).isNotNull();
            verify(productValidator, times(1)).validateCategory("OTHERS");
            verify(productRepository, times(1)).searchProducts(
                    eq(1), eq("아이폰"), eq(TradeType.ITEM), eq(ProductCategory.OTHERS), eq(10000), eq(100000),
                    any(PageRequest.class));
        }
    }

    @Nested
    @DisplayName("상품 상세 조회 테스트")
    class GetProductDetailTests {
        @Test
        void 상품상세조회를_성공한다() {
            // given
            Integer productId = 1;
            ProductDetailResponse response = createProductDetailResponse();

            given(productRepository.findByIdAndBoolActiveTrue(productId)).willReturn(Optional.of(product));
            given(user.getSchool()).willReturn(school);
            lenient().doNothing().when(productValidator)
                    .validateSellerAndBuyerSchool(any(User.class), any(School.class));
            given(productMapper.toProductDetailResponse(product, seller)).willReturn(response);

            // when
            ProductDetailResponse result = productService.getProductDetail(productId, user);

            // then
            assertThat(result).isNotNull();
            verify(productRepository, times(1)).findByIdAndBoolActiveTrue(productId);
            verify(productValidator, times(1)).validateSellerAndBuyerSchool(seller, school);
        }

        @Test
        void 존재하지않는_상품조회시_예외발생() {
            // given
            Integer productId = 999;
            given(productRepository.findByIdAndBoolActiveTrue(productId)).willReturn(Optional.empty());

            // when & then
            assertThatThrownBy(() -> productService.getProductDetail(productId, user))
                    .isInstanceOf(BusinessException.class)
                    .hasFieldOrPropertyWithValue("errorCode", PRODUCT_NOT_FOUND);
        }
    }

    @Nested
    @DisplayName("상품 수정/삭제 권한 테스트")
    class ProductPermissionTests {
        @Test
        void 다른사용자의_상품수정시_예외발생() {
            // given
            Integer productId = 1;
            ProductUpdateRequest request = createProductUpdateRequest();

            given(seller.getId()).willReturn(1);
            given(user.getId()).willReturn(2);
            given(userRepository.findUserWithSchoolById(2)).willReturn(Optional.of(user));
            given(productRepository.findByIdAndBoolActiveTrue(productId)).willReturn(Optional.of(product));
            doThrow(new BusinessException(PRODUCT_ACCESS_DENIED)).when(productValidator)
                    .validateProductUpdate(any(), any(), any(), any(), any(), any(), any());

            // when & then
            assertThatThrownBy(() -> productService.updateProduct(productId, request, user))
                    .isInstanceOf(BusinessException.class)
                    .hasFieldOrPropertyWithValue("errorCode", PRODUCT_ACCESS_DENIED);
        }

        @Test
        void 판매완료된_상품수정시_예외발생() {
            // given
            Integer productId = 1;
            ProductUpdateRequest request = createProductUpdateRequest();

            given(seller.getId()).willReturn(1);
            given(userRepository.findUserWithSchoolById(1)).willReturn(Optional.of(seller));
            given(productRepository.findByIdAndBoolActiveTrue(productId)).willReturn(Optional.of(product));
            doThrow(new BusinessException(PRODUCT_CANNOT_MODIFY)).when(productValidator)
                    .validateProductUpdate(any(), any(), any(), any(), any(), any(), any());

            // when & then
            assertThatThrownBy(() -> productService.updateProduct(productId, request, seller))
                    .isInstanceOf(BusinessException.class)
                    .hasFieldOrPropertyWithValue("errorCode", PRODUCT_CANNOT_MODIFY);
        }

        @Test
        void 예치금이_있는_상품삭제시_예외발생() {
            // given
            Integer productId = 1;
            given(productRepository.findByIdAndBoolActiveTrue(productId)).willReturn(Optional.of(product));
            given(depositRepository.existsActiveDepositsByProductId(productId)).willReturn(true);

            // when & then
            assertThatThrownBy(() -> productService.deleteProduct(productId, seller))
                    .isInstanceOf(BusinessException.class)
                    .hasFieldOrPropertyWithValue("errorCode", PRODUCT_CANNOT_DELETE);
        }

        @Test
        void 상품삭제를_성공한다() {
            // given
            Integer productId = 1;
            given(productRepository.findByIdAndBoolActiveTrue(productId)).willReturn(Optional.of(product));
            given(depositRepository.existsActiveDepositsByProductId(productId)).willReturn(false);
            given(productRepository.save(any(Product.class))).willReturn(product);

            // when
            productService.deleteProduct(productId, seller);

            // then
            verify(productRepository, times(1)).save(product);
            assertThat(product.isBoolActive()).isFalse();
            assertThat(product.getDeletedAt()).isNotNull();
        }
    }

    @Nested
    @DisplayName("예치금 조회 테스트")
    class GetDepositsTests {
        @Test
        void 예치금조회를_성공한다() {
            // given
            Integer productId = 1;
            int page = 1;
            int size = 20;

            given(productRepository.findByIdAndBoolActiveTrue(productId)).willReturn(Optional.of(product));
            lenient().doNothing().when(productValidator).validateSellerAndUserSchool(any(User.class), any(User.class));
            Page<Deposit> emptyPage = Page.empty();
            given(depositRepository.findActiveDepositsByProductId(eq(productId), any(PageRequest.class))).willReturn(
                    emptyPage);
            given(depositRepository.getTotalPriceByProductId(productId)).willReturn(0);
            given(productMapper.toDepositListResponse(eq(emptyPage), eq(0))).willReturn(
                    createDepositListResponse());

            // when
            DepositListResponse result = productService.getDeposits(productId, page, size, seller);

            // then
            assertThat(result).isNotNull();
            verify(productRepository, times(1)).findByIdAndBoolActiveTrue(productId);
            verify(productValidator, times(1)).validateSellerAndUserSchool(seller, seller);
            verify(depositRepository, times(1)).findActiveDepositsByProductId(eq(productId), any(PageRequest.class));
            verify(depositRepository, times(1)).getTotalPriceByProductId(productId);
        }
    }

    // Helper methods to create test data
    private ProductCreateRequest createProductCreateRequest() {
        return new ProductCreateRequest("아이폰 13", "깨끗한 상태의 아이폰입니다", List.of("url"), "ITEM", "OTHERS", 50000, 1);
    }

    private ProductUpdateRequest createProductUpdateRequest() {
        return new ProductUpdateRequest("아이폰 13 Pro", "매우 깨끗한 상태", List.of("url2"), "OTHERS", 60000, 2);
    }

    private Product createProduct(User owner) {
        return Product.builder().user(owner).build();
    }

    private ProductCreateResponse createProductCreateResponse() {
        return new ProductCreateResponse(1, "name", "text", List.of(), "ITEM", "OTHERS", 1, 1, LocalDateTime.now());
    }

    private ProductDetailResponse createProductDetailResponse() {
        ProductDetailResponse.SellerInfo sellerInfo = new ProductDetailResponse.SellerInfo(
                1, "닉네임", 3, "1반", "profileImage.jpg"
        );
        return new ProductDetailResponse(1, "name", "text", List.of(), "ITEM", "OTHERS", 1, false, 1, LocalDate.now(),
                LocalDate.now().plusDays(1), sellerInfo,
                LocalDateTime.now(), LocalDateTime.now());
    }

    private DepositListResponse createDepositListResponse() {
        return new DepositListResponse(Collections.emptyList(), 0,
                new ProductListResponse.PaginationInfo(1, 20, 0, 0, false, false));
    }

    private ProductListResponse createProductListResponse() {
        return new ProductListResponse(List.of(), new ProductListResponse.PaginationInfo(1, 20, 0, 0, false, false));
    }

    @Nested
    @DisplayName("광고 처리 테스트")
    class AdvertisementProcessingTests {

        @Test
        void 기존_광고_없으면_새_광고_생성() {
            // given
            User testUser = mock(User.class);
            Product testProduct = createProduct(testUser);
            int adTierId = 1;

            given(testUser.getId()).willReturn(1);
            given(testUser.getSsal()).willReturn(200);
            given(userRepository.findUserWithSchoolById(1)).willReturn(Optional.of(testUser));
            lenient().doNothing().when(productValidator).validatePrice(anyInt());
            lenient().doNothing().when(productValidator).validateProfanity(any(), any());
            lenient().doNothing().when(productValidator).validateImageUrls(any());
            lenient().doNothing().when(productValidator).validateAdTier(eq(adTierId), eq(200));
            given(productRepository.save(any(Product.class))).willReturn(testProduct);
            given(advertisementRepository.findByProduct(any(Product.class))).willReturn(Optional.empty());
            given(productMapper.toProductCreateResponse(any(Product.class))).willReturn(createProductCreateResponse());

            // when
            productService.createProduct(createProductCreateRequestWithAd(adTierId), testUser);

            // then
            verify(advertisementRepository).findByProduct(any(Product.class));
            verify(advertisementRepository).save(any(Advertisement.class));
        }

        @Test
        void 기존_광고_있고_7일_후면_업데이트_허용() {
            // given
            User testUser = mock(User.class);
            Product testProduct = createProduct(testUser);
            Advertisement existingAd = createMockAdvertisement(LocalDateTime.now().minusDays(8));
            int adTierId = 1;

            given(testUser.getId()).willReturn(1);
            // given(testUser.getSsal()).willReturn(300);
            given(userRepository.findUserWithSchoolById(1)).willReturn(Optional.of(testUser));
            given(productRepository.findByIdAndBoolActiveTrue(1)).willReturn(Optional.of(testProduct));
            given(productRepository.save(any(Product.class))).willReturn(testProduct);
            given(advertisementRepository.findByProduct(testProduct)).willReturn(Optional.of(existingAd));
            lenient().doNothing().when(existingAd).updateAd(any(AdTier.class));
            given(productMapper.toProductDetailResponse(any(Product.class), any(User.class))).willReturn(
                    mock(ProductDetailResponse.class));

            // when
            productService.updateProduct(1, createProductUpdateRequestWithAd(adTierId), testUser);

            // then
            verify(advertisementRepository).findByProduct(testProduct);
            verify(existingAd).updateAd(any(AdTier.class));
            verify(advertisementRepository).save(existingAd);
        }

        @Test
        void 기존_광고_있고_7일_이내면_쿨다운_예외() {
            // given
            User testUser = mock(User.class);
            Product testProduct = createProduct(testUser);
            Advertisement existingAd = createMockAdvertisement(LocalDateTime.now().minusDays(3));
            int adTierId = 2;

            given(testUser.getId()).willReturn(1);
            given(userRepository.findUserWithSchoolById(1)).willReturn(Optional.of(testUser));
            given(productRepository.findByIdAndBoolActiveTrue(1)).willReturn(Optional.of(testProduct));
            given(advertisementRepository.findByProduct(testProduct)).willReturn(Optional.of(existingAd));
            // when & then
            assertThatThrownBy(
                    () -> productService.updateProduct(1, createProductUpdateRequestWithAd(adTierId), testUser))
                    .isInstanceOf(BusinessException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ADVERTISEMENT_UPDATE_COOLDOWN);
        }

        @Test
        void 기존_광고_있고_6일이면_쿨다운_예외() {
            // given
            User testUser = mock(User.class);
            Product testProduct = createProduct(testUser);
            Advertisement existingAd = createMockAdvertisement(LocalDateTime.now().minusDays(6));
            int adTierId = 2;

            given(testUser.getId()).willReturn(1);
            given(userRepository.findUserWithSchoolById(1)).willReturn(Optional.of(testUser));
            given(productRepository.findByIdAndBoolActiveTrue(1)).willReturn(Optional.of(testProduct));
            given(advertisementRepository.findByProduct(testProduct)).willReturn(Optional.of(existingAd));

            // when & then
            assertThatThrownBy(
                    () -> productService.updateProduct(1, createProductUpdateRequestWithAd(adTierId), testUser))
                    .isInstanceOf(BusinessException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ADVERTISEMENT_UPDATE_COOLDOWN);
        }

        private Advertisement createMockAdvertisement(LocalDateTime updatedAt) {
            Advertisement ad = mock(Advertisement.class);
            lenient().when(ad.getId()).thenReturn(1);
            lenient().when(ad.getUpdatedAt()).thenReturn(updatedAt);
            return ad;
        }

        private ProductCreateRequest createProductCreateRequestWithAd(int adTierId) {
            return new ProductCreateRequest(
                    "테스트상품", "테스트설명", List.of("image.jpg"),
                    "ITEM", "OTHERS", 10000, adTierId
            );
        }

        private ProductUpdateRequest createProductUpdateRequestWithAd(int adTierId) {
            return new ProductUpdateRequest(
                    "수정된상품", "수정된설명", List.of("image.jpg"),
                    "OTHERS", 15000, adTierId
            );
        }
    }

    @Nested
    @DisplayName("getSimilarProducts 테스트")
    class GetSimilarProductsTests {

        @Test
        void 유사상품조회를_성공한다() {
            // given
            Integer productId = 1;
            Integer limit = 5;
            Product baseProduct = createDetailedProduct(1, "아이폰 13", ProductCategory.OTHERS, TradeType.ITEM);
            List<Product> candidateProducts = List.of(
                    createDetailedProduct(2, "아이폰 14", ProductCategory.OTHERS, TradeType.ITEM),
                    createDetailedProduct(3, "갤럭시 S23", ProductCategory.OTHERS, TradeType.ITEM)
            );
            SimilarProductsResponse expectedResponse = createSimilarProductsResponse();

            given(user.getSchool()).willReturn(school);
            given(school.getId()).willReturn(1);
            given(productRepository.findActiveProductById(productId)).willReturn(Optional.of(baseProduct));
            given(baseProduct.getUser()).willReturn(seller);
            lenient().doNothing().when(productValidator)
                    .validateSellerAndBuyerSchool(any(User.class), any(School.class));
            given(productRepository.findSimilarProductsBySchool(eq(productId), eq(1), eq(TradeType.ITEM),
                    any(PageRequest.class)))
                    .willReturn(candidateProducts);
            given(productMapper.toSimilarProductsResponse(any(Product.class), any(List.class), any(School.class)))
                    .willReturn(expectedResponse);

            // when
            SimilarProductsResponse result = productService.getSimilarProducts(productId, limit, user);

            // then
            assertThat(result).isNotNull();
            verify(productRepository, times(1)).findActiveProductById(productId);
            verify(productValidator, times(1)).validateSellerAndBuyerSchool(seller, school);
            verify(productRepository, times(1)).findSimilarProductsBySchool(eq(productId), eq(1), eq(TradeType.ITEM),
                    any(PageRequest.class));
        }

        @ParameterizedTest
        @ValueSource(ints = {1, 3, 5, 10, 20})
        void 다양한_limit으로_유사상품을_조회한다(int limit) {
            // given
            Integer productId = 1;
            Product baseProduct = createMinimalProductWithSeller(1, "테스트 상품", ProductCategory.OTHERS, TradeType.ITEM);
            List<Product> candidateProducts = Collections.emptyList();

            given(user.getSchool()).willReturn(school);
            given(school.getId()).willReturn(1);
            given(productRepository.findActiveProductById(productId)).willReturn(Optional.of(baseProduct));
            lenient().doNothing().when(productValidator)
                    .validateSellerAndBuyerSchool(any(User.class), any(School.class));
            given(productRepository.findSimilarProductsBySchool(eq(productId), eq(1), eq(TradeType.ITEM),
                    any(PageRequest.class)))
                    .willReturn(candidateProducts);
            given(productMapper.toSimilarProductsResponse(any(Product.class), any(List.class), any(School.class)))
                    .willReturn(createSimilarProductsResponse());

            // when
            SimilarProductsResponse result = productService.getSimilarProducts(productId, limit, user);

            // then
            assertThat(result).isNotNull();
            verify(productRepository, times(1)).findSimilarProductsBySchool(
                    eq(productId), eq(1), eq(TradeType.ITEM), eq(PageRequest.of(0, limit * 3))
            );
        }

        @ParameterizedTest
        @MethodSource("provideInvalidLimits")
        void 잘못된_limit으로_요청시_예외발생(int limit) {
            // given
            Integer productId = 1;
            // limit 검증에서 바로 예외가 발생하므로 mock 설정 불필요

            // when & then
            assertThatThrownBy(() -> productService.getSimilarProducts(productId, limit, user))
                    .isInstanceOf(BusinessException.class)
                    .hasFieldOrPropertyWithValue("errorCode", PRODUCT_INVALID_LIMIT);
        }

        @Test
        void 존재하지않는_상품조회시_예외발생() {
            // given
            Integer productId = 999;
            Integer limit = 5;

            given(productRepository.findActiveProductById(productId)).willReturn(Optional.empty());

            // when & then
            assertThatThrownBy(() -> productService.getSimilarProducts(productId, limit, user))
                    .isInstanceOf(BusinessException.class)
                    .hasFieldOrPropertyWithValue("errorCode", PRODUCT_NOT_FOUND);
        }

        @Test
        void 다른학교_사용자_조회시_예외발생() {
            // given
            Integer productId = 1;
            Integer limit = 5;
            Product baseProduct = createMinimalProduct(1, "테스트 상품", ProductCategory.OTHERS, TradeType.ITEM);

            given(user.getSchool()).willReturn(school);
            given(productRepository.findActiveProductById(productId)).willReturn(Optional.of(baseProduct));
            given(baseProduct.getUser()).willReturn(seller);
            doThrow(new BusinessException(PRODUCT_ACCESS_DENIED))
                    .when(productValidator).validateSellerAndBuyerSchool(any(User.class), any(School.class));

            // when & then
            assertThatThrownBy(() -> productService.getSimilarProducts(productId, limit, user))
                    .isInstanceOf(BusinessException.class)
                    .hasFieldOrPropertyWithValue("errorCode", PRODUCT_ACCESS_DENIED);
        }

        @ParameterizedTest
        @MethodSource("provideSimilarityTestCases")
        void 유사도계산이_올바르게_동작한다(String baseName, String candidateName,
                              ProductCategory baseCategory, ProductCategory candidateCategory,
                              TradeType baseType, TradeType candidateType,
                              double expectedMinScore) {
            // given - mock 대신 실제 Product 객체 생성
            Product baseProduct = Product.builder()
                    .name(baseName)
                    .text("테스트 설명")
                    .imageUrls(List.of("image.jpg"))
                    .type(baseType)
                    .category(baseCategory)
                    .price(10000)
                    .user(createTestUser(1, "baseUser"))
                    .build();

            Product candidateProduct = Product.builder()
                    .name(candidateName)
                    .text("테스트 설명")
                    .imageUrls(List.of("image.jpg"))
                    .type(candidateType)
                    .category(candidateCategory)
                    .price(10000)
                    .user(createTestUser(2, "candidateUser"))
                    .build();

            // when
            SimilarProductsResponse.SimilarProductInfo result = productService.calculateSimilarity(baseProduct,
                    candidateProduct);

            // then
            assertThat(result).isNotNull();
            assertThat(result.similarityScore()).isGreaterThanOrEqualTo(expectedMinScore);
        }

        // Helper methods for ParameterizedTest
        static Stream<Arguments> provideInvalidLimits() {
            return Stream.of(
                    Arguments.of(0),
                    Arguments.of(-1),
                    Arguments.of(21),
                    Arguments.of(100)
            );
        }

        static Stream<Arguments> provideSimilarityTestCases() {
            return Stream.of(
                    // 완전 일치 (카테고리, 이름 모두 일치)
                    Arguments.of("아이폰 13", "아이폰 13", ProductCategory.OTHERS, ProductCategory.OTHERS,
                            TradeType.ITEM, TradeType.ITEM, 1.0),
                    // 카테고리만 일치 (이름 불일치)
                    Arguments.of("아이폰 13", "갤럭시 S23", ProductCategory.OTHERS, ProductCategory.OTHERS,
                            TradeType.ITEM, TradeType.ITEM, 0.6),
                    // 이름 유사 (카테고리 일치)
                    Arguments.of("아이폰 13", "아이폰 14", ProductCategory.OTHERS, ProductCategory.OTHERS,
                            TradeType.ITEM, TradeType.ITEM, 0.8),
                    // 아무것도 일치하지 않음
                    Arguments.of("아이폰 13", "연필", ProductCategory.OTHERS, ProductCategory.STATIONERY,
                            TradeType.ITEM, TradeType.ITEM, 0.0)
            );
        }

        private Product createMinimalProduct(Integer id, String name, ProductCategory category, TradeType type) {
            Product product = mock(Product.class);
            User productUser = mock(User.class);

            // productMapper가 mock이므로 실제로는 getUser()만 사용됨
            given(product.getUser()).willReturn(productUser);
            lenient().when(product.getType()).thenReturn(type);

            return product;
        }

        private Product createMinimalProductWithSeller(Integer id, String name, ProductCategory category,
                                                       TradeType type) {
            Product product = mock(Product.class);

            // seller를 직접 설정하여 중복 stubbing 방지
            given(product.getUser()).willReturn(seller);
            given(product.getType()).willReturn(type);

            return product;
        }

        private Product createDetailedProduct(Integer id, String name, ProductCategory category, TradeType type) {
            Product product = mock(Product.class);
            User productUser = mock(User.class);

            lenient().when(product.getId()).thenReturn(id);
            lenient().when(product.getName()).thenReturn(name);
            lenient().when(product.getCategory()).thenReturn(category);
            lenient().when(product.getType()).thenReturn(type);
            lenient().when(product.getPrice()).thenReturn(10000);
            lenient().when(product.getImageUrls()).thenReturn(List.of("image.jpg"));
            lenient().when(product.getUser()).thenReturn(productUser);
            lenient().when(product.getCreatedAt()).thenReturn(LocalDateTime.now());

            lenient().when(productUser.getId()).thenReturn(1);
            lenient().when(productUser.getNickname()).thenReturn("테스트유저");
            lenient().when(productUser.getGrade()).thenReturn(3);
            lenient().when(productUser.getClassName()).thenReturn("1반");

            return product;
        }

        private SimilarProductsResponse createSimilarProductsResponse() {
            SimilarProductsResponse.BaseProductInfo baseProduct = new SimilarProductsResponse.BaseProductInfo(
                    1, "테스트 상품", "OTHERS", "ITEM"
            );
            List<SimilarProductsResponse.SimilarProductInfo> similarProducts = List.of();
            SimilarProductsResponse.SearchCriteria criteria = new SimilarProductsResponse.SearchCriteria(
                    true, true, List.of("테스트", "상품")
            );
            return new SimilarProductsResponse(baseProduct, similarProducts, 0, criteria);
        }

        private User createTestUser(Integer id, String nickname) {
            User testUser = mock(User.class);
            lenient().when(testUser.getId()).thenReturn(id);
            lenient().when(testUser.getNickname()).thenReturn(nickname);
            lenient().when(testUser.getGrade()).thenReturn(3);
            lenient().when(testUser.getClassName()).thenReturn("1반");
            return testUser;
        }
    }
}
