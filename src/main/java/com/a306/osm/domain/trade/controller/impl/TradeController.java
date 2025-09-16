package com.a306.osm.domain.trade.controller.impl;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.trade.controller.TradeApi;
import com.a306.osm.domain.trade.dto.response.PurchasesHistoryResponse;
import com.a306.osm.domain.trade.dto.response.SalesHistoryResponse;
import com.a306.osm.domain.trade.dto.response.TradeDetailResponse;
import com.a306.osm.domain.trade.dto.response.TradeStatisticsApiResponse;
import com.a306.osm.domain.trade.service.TradeService;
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
@RequestMapping("/api/trades")
@RequiredArgsConstructor
public class TradeController implements TradeApi {

    private final TradeService tradeService;

    @Override
    @GetMapping("/sales")
    public ResponseEntity<? extends BaseResponse> getSalesHistory(
            @RequestParam(defaultValue = "1") final int page,
            @RequestParam(defaultValue = "20") final int size,
            @AuthenticationPrincipal final CustomUserDetails userDetails) {

        // CustomUserDetails.getUserId()는 Long을 반환하지만, 서비스 레이어에서는 int를 요구함
        // 이는 데이터베이스 스키마 불일치로 인한 임시 처리임 (User.id는 Long, 대부분 비즈니스 로직은 int 사용)
        // TODO: 향후 전체 시스템의 ID 타입을 Long으로 통일하는 것을 권장
        final Long userIdLong = userDetails.getUserId();
        final int userId = userIdLong.intValue(); // 명시적 타입 변환

        final SalesHistoryResponse response = tradeService.getSalesHistory(userId, page, size);

        return ApiResponseFactory.success(SuccessCode.SALES_HISTORY_SUCCESS, response);
    }

    @Override
    @GetMapping("/purchases")
    public ResponseEntity<? extends BaseResponse> getPurchasesHistory(
            @RequestParam(defaultValue = "1") final int page,
            @RequestParam(defaultValue = "20") final int size,
            @AuthenticationPrincipal final CustomUserDetails userDetails) {

        // CustomUserDetails.getUserId()는 Long을 반환하지만, 서비스 레이어에서는 int를 요구함
        // 이는 데이터베이스 스키마 불일치로 인한 임시 처리임 (User.id는 Long, 대부분 비즈니스 로직은 int 사용)
        // TODO: 향후 전체 시스템의 ID 타입을 Long으로 통일하는 것을 권장
        final Long userIdLong = userDetails.getUserId();
        final int userId = userIdLong.intValue(); // 명시적 타입 변환

        final PurchasesHistoryResponse response = tradeService.getPurchasesHistory(userId, page, size);

        return ApiResponseFactory.success(SuccessCode.PURCHASES_HISTORY_SUCCESS, response);
    }

    @Override
    @GetMapping("/{tradeId}")
    public ResponseEntity<? extends BaseResponse> getTradeDetail(
            @PathVariable final Long tradeId,
            @AuthenticationPrincipal final CustomUserDetails userDetails) {

        // CustomUserDetails.getUserId()는 Long을 반환하지만, 서비스 레이어에서는 int를 요구함
        // 이는 데이터베이스 스키마 불일치로 인한 임시 처리임 (User.id는 Long, 대부분 비즈니스 로직은 int 사용)
        // TODO: 향후 전체 시스템의 ID 타입을 Long으로 통일하는 것을 권장
        final Long userIdLong = userDetails.getUserId();
        final int userId = userIdLong.intValue(); // 명시적 타입 변환

        final TradeDetailResponse response = tradeService.getTradeDetail(tradeId, userId);

        return ApiResponseFactory.success(SuccessCode.TRADE_DETAIL_SUCCESS, response);
    }

    @Override
    @GetMapping("/statistics")
    public ResponseEntity<? extends BaseResponse> getTradeStatistics(
            @RequestParam(required = false) final String period,
            @RequestParam(required = false) final String type,
            @RequestParam(required = false) final String category,
            @AuthenticationPrincipal final CustomUserDetails userDetails) {

        // CustomUserDetails.getUserId()는 Long을 반환하지만, 서비스 레이어에서는 int를 요구함
        // 이는 데이터베이스 스키마 불일치로 인한 임시 처리임 (User.id는 Long, 대부분 비즈니스 로직은 int 사용)
        // TODO: 향후 전체 시스템의 ID 타입을 Long으로 통일하는 것을 권장
        final Long userIdLong = userDetails.getUserId();
        final int userId = userIdLong.intValue(); // 명시적 타입 변환

        final TradeStatisticsApiResponse response = tradeService.getTradeStatistics(userId, period, type, category);

        return ApiResponseFactory.success(SuccessCode.TRADE_STATISTICS_API_SUCCESS, response);
    }
}