package com.a306.osm.domain.trade.service.impl;

import static com.a306.osm.global.constants.ErrorCode.TRADE_ACCESS_DENIED;
import static com.a306.osm.global.constants.ErrorCode.TRADE_NOT_FOUND;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.times;
import static org.mockito.BDDMockito.verify;

import com.a306.osm.domain.deposit.entity.Deposit;
import com.a306.osm.domain.deposit.repository.DepositRepository;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.product.entity.ProductCategory;
import com.a306.osm.domain.product.entity.ProductType;
import com.a306.osm.domain.product.repository.ProductRepository;
import com.a306.osm.domain.school.entity.School;
import com.a306.osm.domain.trade.dto.response.PurchasesHistoryResponse;
import com.a306.osm.domain.trade.dto.response.SalesHistoryResponse;
import com.a306.osm.domain.trade.dto.response.TradeDetailResponse;
import com.a306.osm.domain.trade.dto.response.TradeStatisticsApiResponse;
import com.a306.osm.domain.trade.entity.TradeHistory;
import com.a306.osm.domain.trade.entity.TradeType;
import com.a306.osm.domain.trade.mapper.TradeMapper;
import com.a306.osm.domain.trade.repository.TradeHistoryRepository;
import com.a306.osm.domain.trade.validator.TradeValidator;
import com.a306.osm.domain.user.entity.Provider;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.domain.user.repository.UserRepository;
import com.a306.osm.global.exception.BusinessException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TradeServiceImplTest {

    @InjectMocks
    private TradeServiceImpl tradeService;

    @Mock
    private TradeHistoryRepository tradeHistoryRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private DepositRepository depositRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private TradeMapper tradeMapper;
    @Mock
    private TradeValidator tradeValidator;

    @Test
    void 판매내역_조회를_성공한다() {
        // given
        int userId = 1;
        int page = 1;
        int size = 20;
        Product product = createProduct(1, userId);
        Page<Product> productPage = new PageImpl<>(List.of(product));
        SalesHistoryResponse response = createSalesHistoryResponse();

        given(tradeHistoryRepository.findSalesProductsByUserId(eq(userId), any(Pageable.class)))
                .willReturn(productPage);
        given(tradeMapper.toSalesHistoryResponse(any(Page.class), eq(userId), any(DepositRepository.class)))
                .willReturn(response);

        // when
        SalesHistoryResponse result = tradeService.getSalesHistory(userId, page, size);

        // then
        assertThat(result).isNotNull();
        verify(tradeHistoryRepository, times(1)).findSalesProductsByUserId(eq(userId), any());
        verify(tradeMapper, times(1)).toSalesHistoryResponse(productPage, userId, depositRepository);
    }

    @Test
    void 구매내역_조회를_성공한다() {
        // given
        int userId = 1;
        int page = 1;
        int size = 20;
        Deposit deposit = createDeposit(1, userId);
        Page<Deposit> depositPage = new PageImpl<>(List.of(deposit));
        PurchasesHistoryResponse response = createPurchasesHistoryResponse();

        given(tradeHistoryRepository.findPurchasesByUserId(eq(userId), any(Pageable.class)))
                .willReturn(depositPage);
        given(tradeMapper.toPurchasesHistoryResponse(any(Page.class), any(ProductRepository.class)))
                .willReturn(response);

        // when
        PurchasesHistoryResponse result = tradeService.getPurchasesHistory(userId, page, size);

        // then
        assertThat(result).isNotNull();
        verify(tradeHistoryRepository, times(1)).findPurchasesByUserId(eq(userId), any());
        verify(tradeMapper, times(1)).toPurchasesHistoryResponse(depositPage, productRepository);
    }

    @Test
    void 거래상세조회를_성공한다() {
        // given
        Integer tradeId = 1;
        int userId = 1;
        TradeHistory tradeHistory = createTradeHistory(tradeId, userId);
        Product product = createProduct(1, userId);
        Deposit deposit = createDeposit(1, userId);
        User user = createUser(userId);
        TradeDetailResponse response = createTradeDetailResponse();

        given(tradeHistoryRepository.findById(tradeId)).willReturn(Optional.of(tradeHistory));
        given(productRepository.findById(anyInt())).willReturn(Optional.of(product));
        given(depositRepository.findById(anyInt())).willReturn(Optional.of(deposit));
        given(userRepository.findById(anyInt())).willReturn(Optional.of(user));
        given(tradeMapper.toTradeDetailResponse(any(), any(), any(), any(), any())).willReturn(response);

        // when
        TradeDetailResponse result = tradeService.getTradeDetail(tradeId, userId);

        // then
        assertThat(result).isNotNull();
        verify(tradeValidator, times(1)).validateTradeAccess(tradeHistory, userId);
        verify(tradeHistoryRepository, times(1)).findById(tradeId);
    }

    @Test
    void 존재하지않는_거래상세조회시_예외발생() {
        // given
        Integer tradeId = 999;
        int userId = 1;

        given(tradeHistoryRepository.findById(tradeId)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> tradeService.getTradeDetail(tradeId, userId))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", TRADE_NOT_FOUND);
    }

    @Test
    void 거래통계조회를_성공한다() {
        // given
        int userId = 1;
        String period = "monthly";
        String type = "ITEM";
        String category = "도서";
        TradeStatisticsApiResponse response = createTradeStatisticsResponse();

        given(tradeMapper.toTradeStatisticsApiResponse(eq(userId), any(), any(), any(), any(), any(TradeHistoryRepository.class)))
                .willReturn(response);

        // when
        TradeStatisticsApiResponse result = tradeService.getTradeStatistics(userId, period, type, category);

        // then
        assertThat(result).isNotNull();
        verify(tradeValidator, times(1)).validateStatisticsParameters(period, type, category);
        verify(tradeMapper, times(1)).toTradeStatisticsApiResponse(eq(userId), any(), any(), any(), any(), any(TradeHistoryRepository.class));
    }

    private Product createProduct(int id, int userId) {
        return Product.builder()
                .name("아이폰 13")
                .text("깨끗한 상태의 아이폰입니다")
                .imageUrls(List.of("https://example.com/image.jpg"))
                .type(ProductType.ITEM)
                .category(ProductCategory.OTHERS)
                .price(50000)
                .userId(userId)
                .adTierId(1)
                .build();
    }

    private Deposit createDeposit(Integer id, int userId) {
        final Deposit deposit = Deposit.builder()
                .price(50000)
                .userId(userId)
                .productId(1)
                .build();
        deposit.processDeposit(); // boolProcessed를 true로 설정하고 processedAt을 현재 시간으로 설정
        return deposit;
    }

    private TradeHistory createTradeHistory(Integer id, int userId) {
        return TradeHistory.builder()
                .price(50000)
                .tradeType(TradeType.ITEM)
                .userId(userId)
                .productId(1)
                .depositId(1)
                .build();
    }

    private User createUser(int userId) {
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

    private SalesHistoryResponse createSalesHistoryResponse() {
        return new SalesHistoryResponse(List.of(), null);
    }

    private PurchasesHistoryResponse createPurchasesHistoryResponse() {
        return new PurchasesHistoryResponse(List.of(), null);
    }

    private TradeDetailResponse createTradeDetailResponse() {
        return new TradeDetailResponse(
                1, 50000, "ITEM", LocalDateTime.now(), LocalDateTime.now(), 1,
                null, null, null
        );
    }

    private TradeStatisticsApiResponse createTradeStatisticsResponse() {
        TradeStatisticsApiResponse.SummaryInfo summary =
                new TradeStatisticsApiResponse.SummaryInfo(100, 1500000, 15000, 85.5);

        return new TradeStatisticsApiResponse(summary, List.of(), List.of(), List.of(), List.of());
    }
}
