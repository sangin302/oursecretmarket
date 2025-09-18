package com.a306.osm.domain.trade.service.impl;

import com.a306.osm.domain.product.entity.ProductCategory;
import com.a306.osm.domain.trade.dto.response.PurchasesHistoryResponse;
import com.a306.osm.domain.trade.dto.response.SalesHistoryResponse;
import com.a306.osm.domain.trade.dto.response.TradeDetailResponse;
import com.a306.osm.domain.trade.dto.response.TradeStatisticsApiResponse;
import com.a306.osm.domain.trade.entity.TradeHistory;
import com.a306.osm.domain.trade.entity.TradeType;
import com.a306.osm.domain.trade.mapper.TradeMapper;
import com.a306.osm.domain.trade.repository.TradeHistoryRepository;
import com.a306.osm.domain.trade.service.TradeService;
import com.a306.osm.domain.trade.validator.TradeValidator;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.domain.user.repository.UserRepository;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import io.micrometer.common.util.StringUtils;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class TradeServiceImpl implements TradeService {

    private static final String LOG_PREFIX = "[TradeService] ";

    private final TradeHistoryRepository tradeHistoryRepository;
    private final UserRepository userRepository;
    private final TradeMapper tradeMapper;
    private final TradeValidator tradeValidator;

    @Override
    public SalesHistoryResponse getSalesHistory(final int userId, final int page, final int size) {
        log.info("{} 판매 내역 조회 - 사용자: {}, 페이지: {}, 크기: {}", LOG_PREFIX, userId, page, size);

        final Pageable pageable = PageRequest.of(page - 1, size);
        final Page<TradeHistory> salesHistory = tradeHistoryRepository.findSalesHistoryByUserId(userId, pageable);

        return tradeMapper.toSalesHistoryResponse(salesHistory);
    }

    @Override
    public PurchasesHistoryResponse getPurchasesHistory(final int userId, final int page, final int size) {
        log.info("{} 구매 내역 조회 - 사용자: {}, 페이지: {}, 크기: {}", LOG_PREFIX, userId, page, size);

        final Pageable pageable = PageRequest.of(page - 1, size);
        final Page<TradeHistory> purchasesHistory = tradeHistoryRepository.findPurchasesHistoryByUserId(userId,
                pageable);

        return tradeMapper.toPurchasesHistoryResponse(purchasesHistory);
    }

    @Override
    public TradeDetailResponse getTradeDetail(final Integer tradeId, final int userId) {
        log.info("{} 거래 상세 조회 - 거래 ID: {}, 사용자: {}", LOG_PREFIX, tradeId, userId);

        final TradeHistory tradeHistory = tradeHistoryRepository.findById(tradeId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TRADE_NOT_FOUND));

        // 권한 검증: 해당 거래의 소유자만 조회 가능
        tradeValidator.validateTradeAccess(tradeHistory, userId);

        // 단순화된 거래 정보만 반환 (상품/예치금 정보 없음)
        return tradeMapper.toTradeDetailResponse(tradeHistory);
    }

    @Override
    public TradeStatisticsApiResponse getTradeStatistics(final int userId, final String period,
                                                         final String type, final String category) {
        log.info("{} 거래 통계 조회 - 사용자: {}, 기간: {}, 타입: {}, 카테고리: {}", LOG_PREFIX, userId, period, type, category);

        // 파라미터 검증
        tradeValidator.validateStatisticsParameters(period, type, category);

        // 날짜 범위 계산
        final LocalDateTime[] dateRange = calculateDateRange(period);
        final LocalDateTime startDate = dateRange[0];
        final LocalDateTime endDate = dateRange[1];

        // 타입 및 카테고리 필터 적용
        final TradeType tradeTypeFilter = parseTradeType(type);
        final ProductCategory categoryFilter = parseCategory(category);

        return tradeMapper.toTradeStatisticsApiResponse(userId, startDate, endDate, tradeTypeFilter, categoryFilter,
                tradeHistoryRepository);
    }

    private LocalDateTime[] calculateDateRange(final String period) {
        if (StringUtils.isBlank(period) || "ALL".equals(period)) {
            return new LocalDateTime[]{null, null};
        }

        final LocalDateTime now = LocalDateTime.now();
        final LocalDateTime startDate;

        switch (period) {
            case "DAILY" -> startDate = now.minusDays(1);
            case "WEEKLY" -> startDate = now.minusWeeks(1);
            case "MONTHLY" -> startDate = now.minusMonths(1);
            default -> startDate = null;
        }

        return new LocalDateTime[]{startDate, now};
    }

    private TradeType parseTradeType(final String type) {
        if (type == null || "ALL".equals(type)) {
            return null;
        }

        return switch (type) {
            case "MANITO" -> TradeType.MANITO;
            case "ITEM" -> TradeType.ITEM;
            default -> null;
        };
    }

    private ProductCategory parseCategory(final String category) {
        if (category == null || "ALL".equals(category)) {
            return null;
        }

        return switch (category) {
            case "STATIONERY" -> ProductCategory.STATIONERY;
            case "CLOTHING" -> ProductCategory.CLOTHING;
            case "HOBBIES" -> ProductCategory.HOBBIES;
            case "BEAUTY" -> ProductCategory.BEAUTY;
            case "BOOKS" -> ProductCategory.BOOKS;
            case "OTHERS" -> ProductCategory.OTHERS;
            default -> null;
        };
    }

    @Override
    @Transactional
    public void createItemTradeHistories(final int buyerId, final int sellerId, final int finalPrice) {
        log.info("{} ITEM 거래 내역 생성 - 구매자: {}, 판매자: {}, 가격: {}", LOG_PREFIX, buyerId, sellerId, finalPrice);

        User buyer = userRepository.findById(buyerId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        User seller = userRepository.findById(sellerId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        // 구매자 지출 내역 (음수)
        final TradeHistory buyerTradeHistory = TradeHistory.builder()
                .price(-finalPrice)
                .tradeType(TradeType.ITEM)
                .user(buyer)
                .build();

        // 판매자 수입 내역 (양수)
        final TradeHistory sellerTradeHistory = TradeHistory.builder()
                .price(finalPrice)
                .tradeType(TradeType.ITEM)
                .user(seller)
                .build();

        tradeHistoryRepository.saveAll(List.of(buyerTradeHistory, sellerTradeHistory));
        log.info("{} ITEM 거래 내역 생성 완료", LOG_PREFIX);
    }
}
