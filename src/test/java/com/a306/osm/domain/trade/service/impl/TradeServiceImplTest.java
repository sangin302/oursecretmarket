package com.a306.osm.domain.trade.service.impl;

import static com.a306.osm.global.constants.ErrorCode.TRADE_NOT_FOUND;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.times;
import static org.mockito.BDDMockito.verify;

import com.a306.osm.domain.trade.dto.response.PurchasesHistoryResponse;
import com.a306.osm.domain.trade.dto.response.SalesHistoryResponse;
import com.a306.osm.domain.trade.dto.response.TradeDetailResponse;
import com.a306.osm.domain.trade.dto.response.TradeStatisticsApiResponse;
import com.a306.osm.domain.trade.entity.TradeHistory;
import com.a306.osm.domain.trade.entity.TradeType;
import com.a306.osm.domain.trade.mapper.TradeMapper;
import com.a306.osm.domain.trade.repository.TradeHistoryRepository;
import com.a306.osm.domain.trade.validator.TradeValidator;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.domain.user.repository.UserRepository;
import com.a306.osm.global.exception.BusinessException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class TradeServiceImplTest {

    @InjectMocks
    private TradeServiceImpl tradeService;

    @Mock
    private TradeHistoryRepository tradeHistoryRepository;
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
        User user = createUser(userId);
        int page = 1;
        int size = 20;
        TradeHistory tradeHistory = createTradeHistory(1, user);
        Page<TradeHistory> tradeHistoryPage = new PageImpl<>(List.of(tradeHistory));
        SalesHistoryResponse response = createSalesHistoryResponse();

        given(tradeHistoryRepository.findSalesHistoryByUserId(eq(userId), any(Pageable.class)))
                .willReturn(tradeHistoryPage);
        given(tradeMapper.toSalesHistoryResponse(any(Page.class)))
                .willReturn(response);

        // when
        SalesHistoryResponse result = tradeService.getSalesHistory(userId, page, size);

        // then
        assertThat(result).isNotNull();
        verify(tradeHistoryRepository, times(1)).findSalesHistoryByUserId(eq(userId), any());
        verify(tradeMapper, times(1)).toSalesHistoryResponse(tradeHistoryPage);
    }

    @Test
    void 구매내역_조회를_성공한다() {
        // given
        int userId = 1;
        User user = createUser(userId);
        int page = 1;
        int size = 20;
        TradeHistory tradeHistory = createTradeHistory(1, user);
        Page<TradeHistory> tradeHistoryPage = new PageImpl<>(List.of(tradeHistory));
        PurchasesHistoryResponse response = createPurchasesHistoryResponse();

        given(tradeHistoryRepository.findPurchasesHistoryByUserId(eq(userId), any(Pageable.class)))
                .willReturn(tradeHistoryPage);
        given(tradeMapper.toPurchasesHistoryResponse(any(Page.class)))
                .willReturn(response);

        // when
        PurchasesHistoryResponse result = tradeService.getPurchasesHistory(userId, page, size);

        // then
        assertThat(result).isNotNull();
        verify(tradeHistoryRepository, times(1)).findPurchasesHistoryByUserId(eq(userId), any());
        verify(tradeMapper, times(1)).toPurchasesHistoryResponse(tradeHistoryPage);
    }

    @Test
    void 거래상세조회를_성공한다() {
        // given
        Integer tradeId = 1;
        int userId = 1;
        User user = createUser(userId);
        TradeHistory tradeHistory = createTradeHistory(tradeId, user);
        TradeDetailResponse response = createTradeDetailResponse();

        given(tradeHistoryRepository.findById(tradeId)).willReturn(Optional.of(tradeHistory));
        given(tradeMapper.toTradeDetailResponse(any(TradeHistory.class))).willReturn(response);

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
        String period = "MONTHLY";
        String type = "ITEM";
        String category = "BOOKS";
        TradeStatisticsApiResponse response = createTradeStatisticsResponse();

        given(tradeMapper.toTradeStatisticsApiResponse(eq(userId), any(), any(), any(), any(),
                any(TradeHistoryRepository.class)))
                .willReturn(response);

        // when
        TradeStatisticsApiResponse result = tradeService.getTradeStatistics(userId, period, type, category);

        // then
        assertThat(result).isNotNull();
        verify(tradeValidator, times(1)).validateStatisticsParameters(period, type, category);
        verify(tradeMapper, times(1)).toTradeStatisticsApiResponse(eq(userId), any(), any(), any(), any(),
                any(TradeHistoryRepository.class));
    }



    private TradeHistory createTradeHistory(Integer id, User user) {
        return TradeHistory.builder()
                .price(50000)
                .tradeType(TradeType.ITEM)
                .user(user)
                .build();
    }

    private User createUser(int userId) {
        User user = Mockito.mock(User.class);
        return user;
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
