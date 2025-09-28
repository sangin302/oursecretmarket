package com.a306.osm.domain.trade.service;

import com.a306.osm.domain.trade.dto.request.TradeHistoryRequest;
import com.a306.osm.domain.trade.dto.response.TradeListResponse;
import com.a306.osm.global.constants.TradeType;

public interface TradeService {

    TradeListResponse getTradeHistories(Integer userId, TradeType tradeType, TradeHistoryRequest request);

    void createTradeHistory(Integer userId, String title, int price, TradeType tradeType);

    void createTradeHistories(Integer buyerId, Integer sellerId, String productName, int price, TradeType tradeType);
}
