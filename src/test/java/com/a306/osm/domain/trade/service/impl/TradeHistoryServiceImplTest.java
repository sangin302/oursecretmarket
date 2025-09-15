package com.a306.osm.domain.trade.service.impl;

import static com.a306.osm.global.constants.ErrorCode.TRADE_HISTORY_ACCESS_DENIED;
import static com.a306.osm.global.constants.ErrorCode.TRADE_HISTORY_NOT_FOUND;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.times;
import static org.mockito.BDDMockito.verify;

import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.product.entity.ProductCategory;
import com.a306.osm.domain.product.entity.ProductType;
import com.a306.osm.domain.product.repository.ProductRepository;
import com.a306.osm.domain.trade.dto.response.TradeHistoryListResponse;
import com.a306.osm.domain.trade.dto.response.TradeHistoryResponse;
import com.a306.osm.domain.trade.dto.response.TradeStatisticsResponse;
import com.a306.osm.domain.trade.entity.TradeHistory;
import com.a306.osm.domain.trade.entity.TradeType;
import com.a306.osm.domain.trade.mapper.TradeHistoryMapper;
import com.a306.osm.domain.trade.repository.TradeHistoryRepository;
import com.a306.osm.domain.trade.validator.TradeHistoryValidator;
import com.a306.osm.global.exception.BusinessException;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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
class TradeHistoryServiceImplTest {

    @InjectMocks
    private TradeHistoryServiceImpl tradeHistoryService;

    @Mock
    private TradeHistoryRepository tradeHistoryRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private TradeHistoryMapper tradeHistoryMapper;
    @Mock
    private TradeHistoryValidator tradeHistoryValidator;

    @Test
    void 아이템_거래내역_생성을_성공한다() {
        // given
        int productId = 1;
        int buyerId = 1;
        int sellerId = 2;
        int finalPrice = 50000;
        Integer depositId = 1;

        given(tradeHistoryRepository.saveAll(anyList())).willReturn(Collections.emptyList());

        // when
        tradeHistoryService.createItemTradeHistories(productId, buyerId, sellerId, finalPrice, depositId);

        // then
        verify(tradeHistoryRepository, times(1)).saveAll(argThat(trades -> {
            List<TradeHistory> tradeList = (List<TradeHistory>) trades;
            return tradeList.size() == 2 &&
                   tradeList.get(0).getPrice() == -finalPrice &&  // 구매자 지출
                   tradeList.get(1).getPrice() == finalPrice;      // 판매자 수입
        }));
    }

    @Test
    void 내_거래내역_조회를_성공한다() {
        // given
        int userId = 1;
        int page = 1;
        int size = 20;
        TradeType type = TradeType.ITEM;
        String startDate = "2024-01-01";
        String endDate = "2024-12-31";

        TradeHistory tradeHistory = createTradeHistory(1L, userId, 50000, TradeType.ITEM);
        Page<TradeHistory> tradeHistoryPage = new PageImpl<>(List.of(tradeHistory));
        TradeHistoryListResponse response = createTradeHistoryListResponse();

        given(tradeHistoryValidator.parseDate(startDate)).willReturn(LocalDateTime.of(2024, 1, 1, 0, 0));
        given(tradeHistoryValidator.parseEndDate(endDate)).willReturn(LocalDateTime.of(2024, 12, 31, 23, 59, 59));
        given(tradeHistoryRepository.findByUserIdWithFilters(eq(userId), eq(type), any(), any(), any(Pageable.class)))
                .willReturn(tradeHistoryPage);
        given(productRepository.findAllById(anyList())).willReturn(Collections.emptyList());
        given(tradeHistoryMapper.toTradeHistoryListResponse(any(Page.class), any(Map.class))).willReturn(response);

        // when
        TradeHistoryListResponse result = tradeHistoryService.getMyTradeHistories(userId, page, size, type, startDate, endDate);

        // then
        assertThat(result).isNotNull();
        verify(tradeHistoryValidator, times(1)).validateDateRange(any(), any());
        verify(tradeHistoryRepository, times(1)).findByUserIdWithFilters(eq(userId), eq(type), any(), any(), any());
    }

    @Test
    void 거래내역_상세조회를_성공한다() {
        // given
        Long tradeHistoryId = 1L;
        int userId = 1;
        TradeHistory tradeHistory = createTradeHistory(tradeHistoryId, userId, 50000, TradeType.ITEM);
        TradeHistoryResponse response = createTradeHistoryResponse();

        given(tradeHistoryRepository.findById(tradeHistoryId)).willReturn(Optional.of(tradeHistory));
        given(productRepository.findAllById(anyList())).willReturn(Collections.emptyList());
        given(tradeHistoryMapper.toResponse(any(TradeHistory.class), any(Map.class))).willReturn(response);

        // when
        TradeHistoryResponse result = tradeHistoryService.getTradeHistoryDetail(tradeHistoryId, userId);

        // then
        assertThat(result).isNotNull();
        verify(tradeHistoryValidator, times(1)).validateTradeHistoryAccess(userId, userId);
        verify(tradeHistoryRepository, times(1)).findById(tradeHistoryId);
    }

    @Test
    void 존재하지않는_거래내역_상세조회시_예외발생() {
        // given
        Long tradeHistoryId = 999L;
        int userId = 1;

        given(tradeHistoryRepository.findById(tradeHistoryId)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> tradeHistoryService.getTradeHistoryDetail(tradeHistoryId, userId))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", TRADE_HISTORY_NOT_FOUND);
    }

    @Test
    void 권한없는_거래내역_상세조회시_예외발생() {
        // given
        Long tradeHistoryId = 1L;
        int ownerId = 1;
        int requesterId = 2;
        TradeHistory tradeHistory = createTradeHistory(tradeHistoryId, ownerId, 50000, TradeType.ITEM);

        given(tradeHistoryRepository.findById(tradeHistoryId)).willReturn(Optional.of(tradeHistory));
        given(tradeHistoryValidator.validateTradeHistoryAccess(ownerId, requesterId))
                .willThrow(new BusinessException(TRADE_HISTORY_ACCESS_DENIED));

        // when & then
        assertThatThrownBy(() -> tradeHistoryService.getTradeHistoryDetail(tradeHistoryId, requesterId))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", TRADE_HISTORY_ACCESS_DENIED);
    }

    @Test
    void 거래통계_조회를_성공한다() {
        // given
        int userId = 1;
        String period = "month";
        TradeType type = TradeType.ITEM;
        String startDate = "2024-01-01";
        String endDate = "2024-12-31";

        TradeStatisticsResponse response = createTradeStatisticsResponse();

        given(tradeHistoryValidator.parseDate(startDate)).willReturn(LocalDateTime.of(2024, 1, 1, 0, 0));
        given(tradeHistoryValidator.parseEndDate(endDate)).willReturn(LocalDateTime.of(2024, 12, 31, 23, 59, 59));
        given(tradeHistoryRepository.getTotalIncomeByPeriod(eq(userId), any(), any(), eq(type))).willReturn(100000);
        given(tradeHistoryRepository.getTotalExpenseByPeriod(eq(userId), any(), any(), eq(type))).willReturn(-50000);
        given(tradeHistoryRepository.getTransactionCountByPeriod(eq(userId), any(), any(), eq(type))).willReturn(10L);
        given(tradeHistoryMapper.toTradeStatisticsResponse(anyInt(), anyInt(), anyLong(), eq(period), anyList()))
                .willReturn(response);

        // when
        TradeStatisticsResponse result = tradeHistoryService.getTradeStatistics(userId, period, type, startDate, endDate);

        // then
        assertThat(result).isNotNull();
        verify(tradeHistoryValidator, times(1)).validatePeriod(period);
        verify(tradeHistoryValidator, times(1)).validateDateRange(any(), any());
    }

    private TradeHistory createTradeHistory(Long id, int userId, int price, TradeType tradeType) {
        return TradeHistory.builder()
                .price(price)
                .tradeType(tradeType)
                .userId(userId)
                .productId(1)
                .depositId(1)
                .build();
    }

    private Product createProduct(Long id, int userId) {
        return Product.builder()
                .name("아이폰 13")
                .text("깨끗한 상태의 아이폰입니다")
                .imageUrl("https://example.com/image.jpg")
                .type(ProductType.ITEM)
                .category(ProductCategory.ETC)
                .price(50000)
                .userId(userId)
                .adTierId(1)
                .build();
    }

    private TradeHistoryListResponse createTradeHistoryListResponse() {
        TradeHistoryResponse tradeHistoryResponse = createTradeHistoryResponse();
        com.a306.osm.domain.product.dto.response.ProductListResponse.PaginationInfo pagination =
                new com.a306.osm.domain.product.dto.response.ProductListResponse.PaginationInfo(
                        1, 20, 1, 1, false, false);

        return new TradeHistoryListResponse(List.of(tradeHistoryResponse), pagination);
    }

    private TradeHistoryResponse createTradeHistoryResponse() {
        TradeHistoryResponse.ProductInfo productInfo = new TradeHistoryResponse.ProductInfo(
                1L, "아이폰 13", "https://example.com/image.jpg");

        return new TradeHistoryResponse(
                1L,
                50000,
                TradeType.ITEM,
                "아이템",
                1,
                1,
                1,
                LocalDateTime.now(),
                productInfo
        );
    }

    private TradeStatisticsResponse createTradeStatisticsResponse() {
        TradeStatisticsResponse.TradeTypeStatistics tradeTypeStats =
                new TradeStatisticsResponse.TradeTypeStatistics(
                        "ITEM", "아이템", 100000, 50000, 10L);

        return new TradeStatisticsResponse(
                100000,
                50000,
                50000,
                10L,
                "month",
                List.of(tradeTypeStats)
        );
    }
}