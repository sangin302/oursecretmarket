package com.a306.osm.domain.product.service.impl;

import static com.a306.osm.global.constants.ErrorCode.PRODUCT_ACCESS_DENIED;
import static com.a306.osm.global.constants.ErrorCode.PRODUCT_CANNOT_DELETE;
import static com.a306.osm.global.constants.ErrorCode.PRODUCT_CANNOT_MODIFY;
import static com.a306.osm.global.constants.ErrorCode.PRODUCT_NOT_FOUND;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.times;
import static org.mockito.BDDMockito.verify;
import static org.mockito.Mockito.doNothing;

import com.a306.osm.domain.deposit.dto.response.DepositListResponse;
import com.a306.osm.domain.deposit.repository.DepositRepository;
import com.a306.osm.domain.product.dto.request.ProductCreateRequest;
import com.a306.osm.domain.product.dto.request.ProductListRequest;
import com.a306.osm.domain.product.dto.request.ProductUpdateRequest;
import com.a306.osm.domain.product.dto.response.ProductCreateResponse;
import com.a306.osm.domain.product.dto.response.ProductDetailResponse;
import com.a306.osm.domain.product.dto.response.ProductListResponse;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.product.entity.ProductCategory;
import com.a306.osm.domain.product.entity.ProductType;
import com.a306.osm.domain.product.mapper.ProductMapper;
import com.a306.osm.domain.product.repository.ProductRepository;
import com.a306.osm.domain.product.validator.ProductValidator;
import com.a306.osm.domain.school.entity.School;
import com.a306.osm.domain.user.entity.Provider;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.domain.user.repository.UserRepository;
import com.a306.osm.global.exception.BusinessException;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
    private ProductRepository productRepository;
    @Mock
    private DepositRepository depositRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ProductValidator productValidator;
    @Mock
    private ProductMapper productMapper;

    @Test
    void 상품등록을_성공한다() {
        // given
        Integer userId = 1;
        ProductCreateRequest request = createProductCreateRequest();
        User user = createUser(userId);
        Product product = createProduct(user);
        ProductCreateResponse response = createProductCreateResponse();

        doNothing().when(productValidator).validatePrice(anyInt());
        doNothing().when(productValidator).validateProfanity(any(), any());
        doNothing().when(productValidator).validateImageUrls(any());
        doNothing().when(productValidator).validateAdTier(any(), anyInt());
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

    @Test
    void 상품상세조회를_성공한다() {
        // given
        Integer productId = 1;
        Integer userId = 1;
        User seller = createUser(userId);
        Product product = createProduct(seller);
        ProductDetailResponse response = createProductDetailResponse();

        given(productRepository.findByIdAndBoolActiveTrue(productId)).willReturn(Optional.of(product));
        given(productMapper.toProductDetailResponse(any(Product.class), any(User.class))).willReturn(response);

        // when
        ProductDetailResponse result = productService.getProductDetail(productId);

        // then
        assertThat(result).isNotNull();
        verify(productRepository, times(1)).findByIdAndBoolActiveTrue(productId);
    }

    @Test
    void 존재하지않는_상품조회시_예외발생() {
        // given
        Integer productId = 999;
        given(productRepository.findByIdAndBoolActiveTrue(productId)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> productService.getProductDetail(productId))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", PRODUCT_NOT_FOUND);
    }

    @Test
    void 다른사용자의_상품수정시_예외발생() {
        // given
        Integer productId = 1;
        Integer ownerId = 1;
        Integer requesterId = 2;
        User ownerUser = createUser(ownerId);
        User requesterUser = createUser(requesterId);
        Product product = createProduct(ownerUser);
        ProductUpdateRequest request = createProductUpdateRequest();

        given(productRepository.findByIdAndBoolActiveTrue(productId)).willReturn(Optional.of(product));

        // when & then
        assertThatThrownBy(() -> productService.updateProduct(productId, request, requesterUser))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", PRODUCT_ACCESS_DENIED);
    }

    @Test
    void 판매완료된_상품수정시_예외발생() {
        // given
        Integer productId = 1;
        Integer userId = 1;
        User user = createUser(userId);
        Product product = createProduct(user);
        product.markAsSold(); // 판매 완료 상태로 변경
        ProductUpdateRequest request = createProductUpdateRequest();

        given(productRepository.findByIdAndBoolActiveTrue(productId)).willReturn(Optional.of(product));

        // when & then
        assertThatThrownBy(() -> productService.updateProduct(productId, request, user))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", PRODUCT_CANNOT_MODIFY);
    }

    @Test
    void 예치금이_있는_상품삭제시_예외발생() {
        // given
        Integer productId = 1;
        Integer userId = 1;
        User user = createUser(userId);
        Product product = createProduct(user);

        given(productRepository.findByIdAndBoolActiveTrue(productId)).willReturn(Optional.of(product));
        given(depositRepository.existsActiveDepositsByProductId(productId)).willReturn(true);

        // when & then
        assertThatThrownBy(() -> productService.deleteProduct(productId, user))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", PRODUCT_CANNOT_DELETE);
    }

    @Test
    void 상품삭제를_성공한다() {
        // given
        Integer productId = 1;
        Integer userId = 1;
        User user = createUser(userId);
        Product product = createProduct(user);

        given(productRepository.findByIdAndBoolActiveTrue(productId)).willReturn(Optional.of(product));
        given(depositRepository.existsActiveDepositsByProductId(productId)).willReturn(false);
        given(productRepository.save(any(Product.class))).willReturn(product);

        // when
        productService.deleteProduct(productId, user);

        // then
        verify(productRepository, times(1)).save(product);
        assertThat(product.isBoolActive()).isFalse();
        assertThat(product.getDeletedAt()).isNotNull();
    }

    @Test
    void 예치금조회를_성공한다() {
        // given
        Integer productId = 1;
        Integer userId = 1;
        User user = createUser(userId);
        int page = 1;
        int size = 20;
        Product product = createProduct(user);

        given(productRepository.findByIdAndBoolActiveTrue(productId)).willReturn(Optional.of(product));
        given(depositRepository.findActiveDepositsByProductId(eq(productId), any())).willReturn(
                Page.empty());
        given(depositRepository.getTotalPriceByProductId(productId)).willReturn(0);
        given(productMapper.toDepositListResponse(any(Page.class), anyInt(), any(UserRepository.class))).willReturn(
                createDepositListResponse());

        // when
        DepositListResponse result = productService.getDeposits(productId, page, size, user);

        // then
        assertThat(result).isNotNull();
        verify(productRepository, times(1)).findByIdAndBoolActiveTrue(productId);
        verify(depositRepository, times(1)).findActiveDepositsByProductId(eq(productId), any());
        verify(depositRepository, times(1)).getTotalPriceByProductId(productId);
    }

    @Test
    void 다른사용자의_예치금조회시_예외발생() {
        // given
        Integer productId = 1;
        Integer ownerId = 1;
        Integer requesterId = 2;
        int page = 1;
        int size = 20;
        User ownerUser = createUser(ownerId);
        User requesterUser = createUser(requesterId);
        Product product = createProduct(ownerUser);

        given(productRepository.findByIdAndBoolActiveTrue(productId)).willReturn(Optional.of(product));

        // when & then
        assertThatThrownBy(() -> productService.getDeposits(productId, page, size, requesterUser))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", PRODUCT_ACCESS_DENIED);
    }

    @Test
    void 카테고리가_null일때_모든_카테고리_상품을_조회한다() {
        // given
        String type = "ITEM";
        ProductListRequest request = new ProductListRequest(1, 20, null, false, "CREATED_AT", "DESC");
        User user = createUser(1);
        Product product = createProduct(user);
        Page<Product> productPage = new PageImpl<>(List.of(product), PageRequest.of(0, 20), 1);
        ProductListResponse expectedResponse = createProductListResponse();

        doNothing().when(productValidator).validateCategory(null);
        given(productRepository.findProductsWithFilters(
                eq(ProductType.ITEM), eq(null), eq(false), eq("CREATED_AT"), eq("DESC"), any(PageRequest.class)))
                .willReturn(productPage);
        given(productMapper.toProductListResponse(productPage)).willReturn(expectedResponse);

        // when
        ProductListResponse result = productService.getProductList(type, request);

        // then
        assertThat(result).isNotNull();
        verify(productValidator, times(1)).validateCategory(null);
        verify(productRepository, times(1)).findProductsWithFilters(
                eq(ProductType.ITEM), eq(null), eq(false), eq("CREATED_AT"), eq("DESC"), any(PageRequest.class));
    }

    @Test
    void 카테고리가_빈문자열일때_모든_카테고리_상품을_조회한다() {
        // given
        String type = "ITEM";
        ProductListRequest request = new ProductListRequest(1, 20, "", false, "CREATED_AT", "DESC");
        User user = createUser(1);
        Product product = createProduct(user);
        Page<Product> productPage = new PageImpl<>(List.of(product), PageRequest.of(0, 20), 1);
        ProductListResponse expectedResponse = createProductListResponse();

        doNothing().when(productValidator).validateCategory("");
        given(productRepository.findProductsWithFilters(
                eq(ProductType.ITEM), eq(null), eq(false), eq("CREATED_AT"), eq("DESC"), any(PageRequest.class)))
                .willReturn(productPage);
        given(productMapper.toProductListResponse(productPage)).willReturn(expectedResponse);

        // when
        ProductListResponse result = productService.getProductList(type, request);

        // then
        assertThat(result).isNotNull();
        verify(productValidator, times(1)).validateCategory("");
        verify(productRepository, times(1)).findProductsWithFilters(
                eq(ProductType.ITEM), eq(null), eq(false), eq("CREATED_AT"), eq("DESC"), any(PageRequest.class));
    }

    @Test
    void 유효한_카테고리가_있을때_해당_카테고리_상품을_조회한다() {
        // given
        String type = "ITEM";
        ProductListRequest request = new ProductListRequest(1, 20, "OTHERS", false, "CREATED_AT", "DESC");
        User user = createUser(1);
        Product product = createProduct(user);
        Page<Product> productPage = new PageImpl<>(List.of(product), PageRequest.of(0, 20), 1);
        ProductListResponse expectedResponse = createProductListResponse();

        doNothing().when(productValidator).validateCategory("OTHERS");
        given(productRepository.findProductsWithFilters(
                eq(ProductType.ITEM), eq(ProductCategory.OTHERS), eq(false), eq("CREATED_AT"), eq("DESC"), any(PageRequest.class)))
                .willReturn(productPage);
        given(productMapper.toProductListResponse(productPage)).willReturn(expectedResponse);

        // when
        ProductListResponse result = productService.getProductList(type, request);

        // then
        assertThat(result).isNotNull();
        verify(productValidator, times(1)).validateCategory("OTHERS");
        verify(productRepository, times(1)).findProductsWithFilters(
                eq(ProductType.ITEM), eq(ProductCategory.OTHERS), eq(false), eq("CREATED_AT"), eq("DESC"), any(PageRequest.class));
    }

    private ProductCreateRequest createProductCreateRequest() {
        return new ProductCreateRequest(
                "아이폰 13",
                "깨끗한 상태의 아이폰입니다",
                List.of("https://your-bucket.s3.ap-northeast-2.amazonaws.com/products/image1.jpg"),
                "ITEM",
                "OTHERS",
                50000,
                1
        );
    }

    private ProductUpdateRequest createProductUpdateRequest() {
        return new ProductUpdateRequest(
                "아이폰 13 Pro",
                "매우 깨끗한 상태의 아이폰입니다",
                List.of("https://your-bucket.s3.ap-northeast-2.amazonaws.com/products/image2.jpg"),
                "OTHERS",
                60000,
                2
        );
    }

    private Product createProduct(User user) {
        return Product.builder()
                .name("아이폰 13")
                .text("깨끗한 상태의 아이폰입니다")
                .imageUrls(List.of("https://your-bucket.s3.ap-northeast-2.amazonaws.com/products/image1.jpg"))
                .type(ProductType.ITEM)
                .category(ProductCategory.OTHERS)
                .price(50000)
                .user(user)
                .adTierId(1)
                .build();
    }

    private User createUser(Integer userId) {
        return User.builder()
                .uuid(UUID.randomUUID())
                .name("테스트사용자")
                .email("test@example.com")
                .nickname("testuser")
                .password("encodedPassword")
                .grade(1)
                .className("1")
                .imageUrl("")
                .ssal(1000)
                .accumulatedSsal(1000)
                .provider(Provider.LOCAL)
                .boolBlocked(false)
                .quizStreak(0)
                .boolActive(true)
                .school(new School("test school", "Test City", true))
                .build();
    }

    private ProductCreateResponse createProductCreateResponse() {
        return new ProductCreateResponse(
                1,
                "아이폰 13",
                "깨끗한 상태의 아이폰입니다",
                List.of("https://your-bucket.s3.ap-northeast-2.amazonaws.com/products/image1.jpg"),
                "ITEM",
                "OTHERS",
                50000,
                1,
                LocalDateTime.now()
        );
    }

    private ProductDetailResponse createProductDetailResponse() {
        ProductDetailResponse.SellerInfo sellerInfo = new ProductDetailResponse.SellerInfo(
                1,
                "testuser",
                null
        );

        return new ProductDetailResponse(
                1,
                "아이폰 13",
                "깨끗한 상태의 아이폰입니다",
                List.of("https://your-bucket.s3.ap-northeast-2.amazonaws.com/products/image1.jpg"),
                "ITEM",
                "OTHERS",
                50000,
                false,
                1,
                sellerInfo,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
    }

    private DepositListResponse createDepositListResponse() {
        ProductListResponse.PaginationInfo pagination =
                new ProductListResponse.PaginationInfo(
                        1, 20, 0, 0, false, false);

        return new DepositListResponse(
                Collections.emptyList(),
                0,
                pagination
        );
    }

    private ProductListResponse createProductListResponse() {
        ProductListResponse.ProductSummary productSummary = new ProductListResponse.ProductSummary(
                1,
                "아이폰 13",
                "https://your-bucket.s3.ap-northeast-2.amazonaws.com/products/image1.jpg",
                "ITEM",
                "OTHERS",
                50000,
                false,
                1,
                LocalDateTime.now()
        );

        ProductListResponse.PaginationInfo pagination =
                new ProductListResponse.PaginationInfo(
                        1, 20, 1, 1, false, false);

        return new ProductListResponse(
                List.of(productSummary),
                pagination
        );
    }
}
