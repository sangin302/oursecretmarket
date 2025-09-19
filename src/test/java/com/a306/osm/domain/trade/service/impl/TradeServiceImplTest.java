package com.a306.osm.domain.trade.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.a306.osm.domain.trade.dto.request.TradeHistoryRequest;
import com.a306.osm.domain.trade.dto.response.TradeListResponse;
import com.a306.osm.domain.trade.entity.TradeHistory;
import com.a306.osm.domain.trade.mapper.TradeMapper;
import com.a306.osm.domain.trade.repository.TradeHistoryRepository;
import com.a306.osm.domain.trade.validator.TradeValidator;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.domain.user.repository.UserRepository;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.constants.TradeType;
import com.a306.osm.global.exception.BusinessException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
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
    void 거래_내역_생성을_성공한다() {
        // given
        Integer userId = 1;
        String title = "테스트 아이템";
        int price = 10000;
        TradeType tradeType = TradeType.ITEM;
        User user = User.builder().build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(tradeHistoryRepository.save(any(TradeHistory.class))).thenAnswer(i -> i.getArguments()[0]);

        // when
        tradeService.createTradeHistory(userId, title, price, tradeType);

        // then
        ArgumentCaptor<TradeHistory> captor = ArgumentCaptor.forClass(TradeHistory.class);
        verify(tradeHistoryRepository, times(1)).save(captor.capture());
        TradeHistory savedHistory = captor.getValue();

        assertThat(savedHistory.getUser()).isEqualTo(user);
        assertThat(savedHistory.getTitle()).isEqualTo(title);
        assertThat(savedHistory.getPrice()).isEqualTo(price);
        assertThat(savedHistory.getTradeType()).isEqualTo(tradeType);
    }

    @Test
    void createTradeHistory_userNotFound() {
        // given
        Integer userId = 999; // Non-existent user
        String title = "테스트 아이템";
        int price = 10000;
        TradeType tradeType = TradeType.ITEM;

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // when & then
        BusinessException exception = assertThrows(BusinessException.class, () ->
                tradeService.createTradeHistory(userId, title, price, tradeType)
        );

        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.USER_NOT_FOUND);
        verify(tradeHistoryRepository, never()).save(any());
    }

    @Test
    void 구매자_판매자의_거래_내역을_성공적으로_생성한다() {
        // given
        Integer buyerId = 1;
        Integer sellerId = 2;
        String productName = "테스트 상품";
        int price = 5000;
        TradeType tradeType = TradeType.ITEM;

        User buyer = User.builder().build();
        User seller = User.builder().build();

        when(userRepository.findById(buyerId)).thenReturn(Optional.of(buyer));
        when(userRepository.findById(sellerId)).thenReturn(Optional.of(seller));

        // when
        tradeService.createTradeHistories(buyerId, sellerId, productName, price, tradeType);

        // then
        ArgumentCaptor<TradeHistory> captor = ArgumentCaptor.forClass(TradeHistory.class);
        verify(tradeHistoryRepository, times(2)).save(captor.capture());
        verify(userRepository, times(1)).findById(buyerId);
        verify(userRepository, times(1)).findById(sellerId);

        List<TradeHistory> capturedHistories = captor.getAllValues();
        TradeHistory buyerHistory = capturedHistories.stream().filter(h -> h.getPrice() > 0).findFirst().orElseThrow();
        TradeHistory sellerHistory = capturedHistories.stream().filter(h -> h.getPrice() < 0).findFirst().orElseThrow();

        assertThat(buyerHistory.getUser()).isEqualTo(buyer);
        assertThat(buyerHistory.getTitle()).isEqualTo(productName);
        assertThat(buyerHistory.getPrice()).isEqualTo(price);

        assertThat(sellerHistory.getUser()).isEqualTo(seller);
        assertThat(sellerHistory.getTitle()).isEqualTo(productName);
        assertThat(sellerHistory.getPrice()).isEqualTo(-price);
    }

    @Test
    void 구매자는_거래_내역을_생성할_수_없다() {
        // given
        Integer userId = 1;
        String productName = "테스트 상품";
        int price = 5000;
        TradeType tradeType = TradeType.ITEM;
        User user = User.builder().build();

        // when & then
        doThrow(new BusinessException(ErrorCode.TRADE_SAME_USER))
                .when(tradeValidator).validateSameUser(eq(userId), eq(userId));

        BusinessException exception = assertThrows(BusinessException.class, () ->
                tradeService.createTradeHistories(userId, userId, productName, price, tradeType)
        );

        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.TRADE_SAME_USER);
        verify(userRepository, never()).findById(any());
        verify(tradeHistoryRepository, never()).save(any());
    }

    @Test
    void 거래_내역_조회를_성공한다() {
        // given
        Integer userId = 1;
        TradeHistoryRequest request = new TradeHistoryRequest(1, 10, null, null);
        Pageable pageable = PageRequest.of(0, 10);
        List<TradeHistory> histories = new ArrayList<>();
        Page<TradeHistory> page = new PageImpl<>(histories, pageable, histories.size());

        TradeListResponse expectedResponse = new TradeListResponse(new ArrayList<>(), null);

        when(tradeValidator.parseDateTime(any())).thenReturn(null);
        when(tradeHistoryRepository.findTrades(eq(userId), isNull(), isNull(), isNull(), any(Pageable.class)))
                .thenReturn(page);
        when(tradeMapper.toTradeListResponse(page)).thenReturn(expectedResponse);

        // when
        TradeListResponse actualResponse = tradeService.getTradeHistories(userId, null, request);

        // then
        assertThat(actualResponse).isEqualTo(expectedResponse);
        verify(tradeHistoryRepository, times(1)).findTrades(eq(userId), isNull(), isNull(), isNull(),
                any(Pageable.class));
        verify(tradeMapper, times(1)).toTradeListResponse(page);
    }

    @Test
    void 자신의_거래_내역만_조회한다() {
        // given
        Integer userId = 123;
        TradeHistoryRequest request = new TradeHistoryRequest(1, 10, null, null);

        when(tradeHistoryRepository.findTrades(any(), any(), any(), any(), any(Pageable.class)))
                .thenReturn(Page.empty());

        // when
        tradeService.getTradeHistories(userId, null, request);

        // then
        ArgumentCaptor<Integer> userIdCaptor = ArgumentCaptor.forClass(Integer.class);
        verify(tradeHistoryRepository, times(1)).findTrades(userIdCaptor.capture(), any(), any(), any(),
                any(Pageable.class));

        assertThat(userIdCaptor.getValue()).isEqualTo(userId);
    }
}
