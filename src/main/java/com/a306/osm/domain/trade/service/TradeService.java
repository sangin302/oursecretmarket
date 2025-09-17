package com.a306.osm.domain.trade.service;

import com.a306.osm.domain.trade.dto.response.PurchasesHistoryResponse;
import com.a306.osm.domain.trade.dto.response.SalesHistoryResponse;
import com.a306.osm.domain.trade.dto.response.TradeDetailResponse;
import com.a306.osm.domain.trade.dto.response.TradeStatisticsApiResponse;

public interface TradeService {

    /**
     * 사용자의 판매 내역을 조회합니다.
     *
     * @param userId 사용자 ID
     * @param page 페이지 번호 (1부터 시작)
     * @param size 페이지 크기
     * @return 판매 내역 응답
     */
    SalesHistoryResponse getSalesHistory(int userId, int page, int size);

    /**
     * 사용자의 구매 내역을 조회합니다.
     *
     * @param userId 사용자 ID
     * @param page 페이지 번호 (1부터 시작)
     * @param size 페이지 크기
     * @return 구매 내역 응답
     */
    PurchasesHistoryResponse getPurchasesHistory(int userId, int page, int size);

    /**
     * 거래 상세 정보를 조회합니다.
     *
     * @param tradeId 거래 ID
     * @param userId 조회 요청 사용자 ID
     * @return 거래 상세 응답
     */
    TradeDetailResponse getTradeDetail(Integer tradeId, int userId);

    /**
     * 사용자의 거래 통계를 조회합니다.
     *
     * @param userId 사용자 ID
     * @param period 조회 기간 (DAILY, WEEKLY, MONTHLY, ALL)
     * @param type 거래 타입 (MANITO, ITEM, ALL)
     * @param category 상품 카테고리 (STATIONERY, CLOTHING, HOBBIES, BEAUTY, BOOKS, OTHERS, ALL)
     * @return 거래 통계 응답
     */
    TradeStatisticsApiResponse getTradeStatistics(int userId, String period, String type, String category);

    /**
     * ITEM 거래 완료시 거래 내역을 생성합니다.
     *
     * @param productId 상품 ID
     * @param buyerId 구매자 ID
     * @param sellerId 판매자 ID
     * @param finalPrice 최종 거래 가격
     * @param depositId 예치금 ID
     */
    void createItemTradeHistories(int productId, int buyerId, int sellerId, int finalPrice, int depositId);
}
