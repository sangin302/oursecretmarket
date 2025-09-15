package com.a306.osm.domain.trade.service;

import com.a306.osm.domain.trade.dto.request.TradeHistoryCreateRequest;
import com.a306.osm.domain.trade.dto.response.TradeHistoryListResponse;
import com.a306.osm.domain.trade.dto.response.TradeHistoryResponse;
import com.a306.osm.domain.trade.dto.response.TradeStatisticsResponse;
import com.a306.osm.domain.trade.entity.TradeType;

public interface TradeHistoryService {

    TradeHistoryResponse createTradeHistory(TradeHistoryCreateRequest request, int userId);

    void createItemTradeHistories(int productId, int buyerId, int sellerId, int finalPrice,
                                Integer depositId);

    TradeHistoryListResponse getMyTradeHistories(int userId, int page, int size,
                                               TradeType type, String startDate, String endDate);

    TradeHistoryResponse getTradeHistoryDetail(Long tradeHistoryId, int userId);

    TradeStatisticsResponse getTradeStatistics(int userId, String period, TradeType type,
                                             String startDate, String endDate);
}