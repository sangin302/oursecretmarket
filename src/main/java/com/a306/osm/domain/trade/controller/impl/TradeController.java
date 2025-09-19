package com.a306.osm.domain.trade.controller.impl;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.trade.controller.TradeApi;
import com.a306.osm.domain.trade.dto.request.TradeHistoryRequest;
import com.a306.osm.domain.trade.dto.response.TradeListResponse;
import com.a306.osm.domain.trade.entity.TradeType;
import com.a306.osm.domain.trade.service.TradeService;
import com.a306.osm.global.constants.SuccessCode;
import com.a306.osm.global.dto.response.ApiResponseFactory;
import com.a306.osm.global.dto.response.BaseResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/trades")
@RequiredArgsConstructor
public class TradeController implements TradeApi {

    private final TradeService tradeService;

    @Override
    @GetMapping
    public ResponseEntity<? extends BaseResponse> getTradeHistory(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @ModelAttribute TradeHistoryRequest request) {

        Integer userId = userDetails.getUserId();
        TradeListResponse response = tradeService.getTradeHistories(userId, null, request);
        return ApiResponseFactory.success(SuccessCode.TRADE_LIST_SUCCESS, response);
    }

    @Override
    @GetMapping("/{tradeType}")
    public ResponseEntity<? extends BaseResponse> getTradeHistoryByType(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable TradeType tradeType,
            @ModelAttribute TradeHistoryRequest request) {

        Integer userId = userDetails.getUserId();
        TradeListResponse response = tradeService.getTradeHistories(userId, tradeType, request);
        return ApiResponseFactory.success(SuccessCode.TRADE_LIST_SUCCESS, response);
    }
}
