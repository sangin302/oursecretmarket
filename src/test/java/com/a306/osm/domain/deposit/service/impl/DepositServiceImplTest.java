package com.a306.osm.domain.deposit.service.impl;

import static com.a306.osm.global.constants.ErrorCode.DEPOSIT_SELF_PRODUCT_NOT_ALLOWED;
import static com.a306.osm.global.constants.ErrorCode.PRODUCT_NOT_FOUND;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.verify;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.util.ReflectionTestUtils.setField;

import com.a306.osm.domain.deposit.dto.request.DepositCompleteRequest;
import com.a306.osm.domain.deposit.dto.request.DepositCreateRequest;
import com.a306.osm.domain.deposit.dto.response.DepositCompleteResponse;
import com.a306.osm.domain.deposit.dto.response.DepositCreateResponse;
import com.a306.osm.domain.deposit.entity.Deposit;
import com.a306.osm.domain.deposit.mapper.DepositMapper;
import com.a306.osm.domain.deposit.repository.DepositRepository;
import com.a306.osm.domain.deposit.validator.DepositValidator;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.global.constants.ProductCategory;
import com.a306.osm.domain.product.repository.ProductRepository;
import com.a306.osm.domain.school.entity.School;
import com.a306.osm.domain.trade.service.TradeService;
import com.a306.osm.domain.user.entity.Provider;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.domain.user.repository.UserRepository;
import com.a306.osm.global.constants.TradeType;
import com.a306.osm.global.exception.BusinessException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DepositServiceImplTest {

    @InjectMocks
    private DepositServiceImpl depositService;

    @Mock
    private DepositRepository depositRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private DepositValidator depositValidator;

    @Mock
    private DepositMapper depositMapper;

    @Mock
    private TradeService tradeService;

    @Test
    @DisplayName("예치금 등록 성공")
    void createDeposit_Success() {
        // given
        final DepositCreateRequest request = new DepositCreateRequest(1, 5000);
        final int userId = 123;

        final User user = createTestUser(userId, 10000);
        final Product product = createTestProduct(user);
        final Deposit savedDeposit = createTestDeposit(1, product, user, 5000);
        final DepositCreateResponse expectedResponse = createTestDepositCreateResponse();

        given(productRepository.findByIdAndBoolActiveTrue(1)).willReturn(Optional.of(product));
        given(userRepository.findById(123)).willReturn(Optional.of(user));
        given(depositRepository.save(any(Deposit.class))).willReturn(savedDeposit);
        given(depositMapper.toDepositCreateResponse(savedDeposit, user)).willReturn(expectedResponse);

        // when
        final DepositCreateResponse response = depositService.createDeposit(request, userId);

        // then
        assertThat(response).isNotNull();
        verify(depositValidator).validateProductForDeposit(product);
        verify(depositValidator).validateNotSelfProduct(product, userId);
        verify(depositValidator).validateUserForDeposit(user, 5000);
        verify(depositValidator).validateDuplicateDeposit(userId, 1);
        verify(depositRepository).save(any(Deposit.class));
    }

    @Test
    @DisplayName("예치금 등록 실패 - 존재하지 않는 상품")
    void createDeposit_ProductNotFound() {
        // given
        final DepositCreateRequest request = new DepositCreateRequest(999, 5000);
        final int userId = 123;

        given(productRepository.findByIdAndBoolActiveTrue(999)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> depositService.createDeposit(request, userId))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining(PRODUCT_NOT_FOUND.getMessage());
    }

    @Test
    @DisplayName("예치금 등록 실패 - 본인 상품에 예치금 등록 시도")
    void createDeposit_SelfProductNotAllowed() {
        // given
        final int userId = 123;
        final DepositCreateRequest request = new DepositCreateRequest(1, 5000);

        final User user = createTestUser(userId, 10000);
        final Product product = createTestProduct(user); // 동일한 userId로 상품 생성

        given(productRepository.findByIdAndBoolActiveTrue(1)).willReturn(Optional.of(product));

        // Mock validator가 본인 상품 검증에서 예외를 발생시키도록 설정
        doThrow(new BusinessException(DEPOSIT_SELF_PRODUCT_NOT_ALLOWED))
                .when(depositValidator).validateNotSelfProduct(product, userId);

        // when & then
        assertThatThrownBy(() -> depositService.createDeposit(request, userId))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", DEPOSIT_SELF_PRODUCT_NOT_ALLOWED);

        // validateNotSelfProduct에서 예외가 발생하므로 이후 로직은 실행되지 않음
        verify(depositValidator).validateProductForDeposit(product);
        verify(depositValidator).validateNotSelfProduct(product, userId);
    }

    @Test
    @DisplayName("예치금 취소 성공")
    void cancelDeposit_Success() {
        // given
        final Integer depositId = 1;
        final int userId = 123;

        final User user = createTestUser(userId, 5000);
        final Product product = createTestProduct(user);
        final Deposit deposit = createTestDeposit(depositId, product, user, 5000);

        given(depositRepository.findByIdAndBoolProcessedFalse(depositId)).willReturn(Optional.of(deposit));
        given(userRepository.findById(123)).willReturn(Optional.of(user));

        // when
        depositService.cancelDeposit(depositId, userId);

        // then
        verify(depositValidator).validateDepositOwner(deposit, userId);
        verify(depositRepository).delete(deposit);
    }

    @Test
    @DisplayName("거래 체결 성공")
    void completeDeposit_Success() {
        // given
        final DepositCompleteRequest request = new DepositCompleteRequest(1);
        final int sellerId = 456;

        final User buyer = createTestUser(123, 0);
        final User seller = createTestUser(sellerId, 10000);
        final Product product = createTestProductWithOwner(seller);
        final Deposit deposit = createTestDeposit(1, product, buyer, 5000);
        final DepositCompleteResponse expectedResponse = createTestDepositCompleteResponse();

        given(depositRepository.findByIdAndBoolProcessedFalse(1)).willReturn(Optional.of(deposit));
        given(productRepository.findByIdAndBoolActiveTrue(1)).willReturn(Optional.of(product));
        given(userRepository.findById(123)).willReturn(Optional.of(buyer));
        given(depositMapper.toDepositCompleteResponse(deposit, product, buyer, seller, 5000)).willReturn(
                expectedResponse);
        given(depositRepository.findRemainingDepositsByProductId(1, 1)).willReturn(List.of());

        // when
        final DepositCompleteResponse response = depositService.completeDeposit(request, seller);

        // then
        assertThat(response).isNotNull();
        verify(depositValidator).validateSellerAuthority(product, seller);
        verify(depositRepository).save(deposit);
        verify(productRepository).save(product);
        verify(tradeService).createTradeHistories(
                buyer.getId(), seller.getId(), product.getName(), deposit.getPrice(), product.getType());
        verify(userRepository).save(seller);
        verify(depositRepository).findRemainingDepositsByProductId(product.getId(), deposit.getId());
    }

    @Test
    @DisplayName("거래 체결 성공 - 나머지 예치금 자동 반환")
    void completeDeposit_WithRemainingDeposits_Success() {
        // given
        final DepositCompleteRequest request = new DepositCompleteRequest(1);
        final int sellerId = 456;

        final User buyer = createTestUser(123, 0);
        final User seller = createTestUser(sellerId, 10000);
        final User otherBuyer1 = createTestUser(789, 8000);
        final User otherBuyer2 = createTestUser(999, 6000);

        final Product product = createTestProductWithOwner(seller);
        final Deposit deposit = createTestDeposit(1, product, buyer, 5000);
        final Deposit remainingDeposit1 = createTestDeposit(2, product, otherBuyer1, 4000);
        final Deposit remainingDeposit2 = createTestDeposit(3, product, otherBuyer2, 6000);
        final DepositCompleteResponse expectedResponse = createTestDepositCompleteResponse();

        given(depositRepository.findByIdAndBoolProcessedFalse(1)).willReturn(Optional.of(deposit));
        given(productRepository.findByIdAndBoolActiveTrue(1)).willReturn(Optional.of(product));
        given(userRepository.findById(123)).willReturn(Optional.of(buyer));
        given(depositMapper.toDepositCompleteResponse(deposit, product, buyer, seller, 5000)).willReturn(
                expectedResponse);
        given(depositRepository.findRemainingDepositsByProductId(1, 1))
                .willReturn(List.of(remainingDeposit1, remainingDeposit2));
        given(userRepository.findById(789)).willReturn(Optional.of(otherBuyer1));
        given(userRepository.findById(999)).willReturn(Optional.of(otherBuyer2));

        // when
        final DepositCompleteResponse response = depositService.completeDeposit(request, seller);

        // then
        assertThat(response).isNotNull();
        verify(depositValidator).validateSellerAuthority(product, seller);
        verify(depositRepository).save(deposit);
        verify(productRepository).save(product);
        verify(tradeService).createTradeHistories(
                buyer.getId(), seller.getId(), product.getName(), deposit.getPrice(), product.getType());
        verify(userRepository).save(seller);
        verify(depositRepository).findRemainingDepositsByProductId(product.getId(), deposit.getId());

        // 나머지 예치금 반환 검증
        verify(userRepository).save(otherBuyer1);
        verify(userRepository).save(otherBuyer2);
        verify(depositRepository).save(remainingDeposit1);
        verify(depositRepository).save(remainingDeposit2);
    }

    private Product createTestProduct(User user) {
        return Product.builder()
                .name("테스트 상품")
                .text("테스트 설명")
                .imageUrls(List.of())
                .type(TradeType.ITEM)
                .category(ProductCategory.OTHERS)
                .price(10000)
                .user(user)
                .adTierId(null)
                .build();
    }

    private Product createTestProductWithOwner(final User owner) {
        Product product = Product.builder()
                .name("테스트 상품")
                .text("테스트 설명")
                .imageUrls(List.of())
                .type(TradeType.ITEM)
                .category(ProductCategory.OTHERS)
                .price(10000)
                .user(owner)
                .adTierId(null)
                .build();
        setField(product, "user", owner);
        setField(product, "id", 1);
        return product;
    }

    private User createTestUser(final int userId, final int ssal) {
        User user = User.builder()
                .uuid(UUID.randomUUID())
                .name("테스트 사용자")
                .email("test@example.com")
                .nickname("testnick")
                .password("password")
                .grade(3)
                .className("1")
                .imageUrl("")
                .ssal(ssal)
                .accumulatedSsal(ssal)
                .provider(Provider.LOCAL)
                .boolBlocked(false)
                .quizStreak(0)
                .boolActive(true)
                .school(School.builder().name("test school").city("Test City").boolMiddle(true).build())
                .build();
        setField(user, "id", userId);
        return user;
    }

    private Deposit createTestDeposit(final Integer id, final Product product, final User user, final int price) {
        final Deposit deposit = Deposit.builder()
                .product(product)
                .user(user)
                .price(price)
                .build();

        setField(deposit, "id", id); // deposit ID 설정
        setField(product, "id", 1); // 강제로 ID 세팅
        return deposit;
    }

    private DepositCreateResponse createTestDepositCreateResponse() {
        final DepositCreateResponse.DepositInfo depositInfo = new DepositCreateResponse.DepositInfo(
                1, 1, 5000, false, LocalDateTime.now()
        );
        final DepositCreateResponse.WalletSnapshot walletSnapshot = new DepositCreateResponse.WalletSnapshot(
                10000, 5000, 5000
        );
        return new DepositCreateResponse(depositInfo, walletSnapshot);
    }

    private DepositCompleteResponse createTestDepositCompleteResponse() {
        final DepositCompleteResponse.UserInfo buyer = new DepositCompleteResponse.UserInfo(123, "구매자");
        final DepositCompleteResponse.UserInfo seller = new DepositCompleteResponse.UserInfo(456, "판매자");
        final DepositCompleteResponse.TradeInfo trade = new DepositCompleteResponse.TradeInfo(
                1, 5000, LocalDateTime.now(), buyer, seller
        );
        final DepositCompleteResponse.ProductInfo productInfo = new DepositCompleteResponse.ProductInfo(
                1, "테스트 상품", true
        );
        return new DepositCompleteResponse(trade, productInfo);
    }
}
