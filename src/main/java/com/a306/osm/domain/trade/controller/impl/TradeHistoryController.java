package com.a306.osm.domain.trade.controller.impl;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.trade.controller.TradeHistoryApi;
import com.a306.osm.domain.trade.dto.response.TradeHistoryListResponse;
import com.a306.osm.domain.trade.dto.response.TradeHistoryResponse;
import com.a306.osm.domain.trade.dto.response.TradeStatisticsResponse;
import com.a306.osm.domain.trade.entity.TradeType;
import com.a306.osm.domain.trade.service.TradeHistoryService;
import com.a306.osm.global.constants.SuccessCode;
import com.a306.osm.global.dto.response.ApiResponseFactory;
import com.a306.osm.global.dto.response.BaseResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/trade-histories")
@RequiredArgsConstructor
public class TradeHistoryController implements TradeHistoryApi {

    private final TradeHistoryService tradeHistoryService;

    @Override
    @GetMapping("/my")
    public ResponseEntity<BaseResponse<TradeHistoryListResponse>> getMyTradeHistories(
            @RequestParam(defaultValue = "1") final int page,
            @RequestParam(defaultValue = "20") final int size,
            @RequestParam(required = false) final TradeType type,
            @RequestParam(required = false) final String startDate,
            @RequestParam(required = false) final String endDate,
            @AuthenticationPrincipal final CustomUserDetails userDetails) {

        final int userId = userDetails.getUserId();
        final TradeHistoryListResponse response = tradeHistoryService.getMyTradeHistories(
                userId, page, size, type, startDate, endDate);

        return ApiResponseFactory.success(SuccessCode.SUCCESS, response);
    }

    @Override
    @GetMapping("/{tradeHistoryId}")
    public ResponseEntity<BaseResponse<TradeHistoryResponse>> getTradeHistoryDetail(
            @PathVariable final Long tradeHistoryId,
            @AuthenticationPrincipal final CustomUserDetails userDetails) {

        final int userId = userDetails.getUserId();
        final TradeHistoryResponse response = tradeHistoryService.getTradeHistoryDetail(tradeHistoryId, userId);

        return ApiResponseFactory.success(SuccessCode.SUCCESS, response);
    }

    @Override
    @GetMapping("/statistics")
    public ResponseEntity<BaseResponse<TradeStatisticsResponse>> getTradeStatistics(
            @RequestParam(required = false) final String period,
            @RequestParam(required = false) final TradeType type,
            @RequestParam(required = false) final String startDate,
            @RequestParam(required = false) final String endDate,
            @AuthenticationPrincipal final CustomUserDetails userDetails) {

        final int userId = userDetails.getUserId();
        final TradeStatisticsResponse response = tradeHistoryService.getTradeStatistics(
                userId, period, type, startDate, endDate);

        return ApiResponseFactory.success(SuccessCode.SUCCESS, response);
    }
}