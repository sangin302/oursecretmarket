package com.a306.osm.domain.trade.service.impl;

import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.product.repository.ProductRepository;
import com.a306.osm.domain.trade.dto.request.TradeHistoryCreateRequest;
import com.a306.osm.domain.trade.dto.response.TradeHistoryListResponse;
import com.a306.osm.domain.trade.dto.response.TradeHistoryResponse;
import com.a306.osm.domain.trade.dto.response.TradeStatisticsResponse;
import com.a306.osm.domain.trade.entity.TradeHistory;
import com.a306.osm.domain.trade.entity.TradeType;
import com.a306.osm.domain.trade.mapper.TradeHistoryMapper;
import com.a306.osm.domain.trade.repository.TradeHistoryRepository;
import com.a306.osm.domain.trade.service.TradeHistoryService;
import com.a306.osm.domain.trade.validator.TradeHistoryValidator;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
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
public class TradeHistoryServiceImpl implements TradeHistoryService {

    private final TradeHistoryRepository tradeHistoryRepository;
    private final ProductRepository productRepository;
    private final TradeHistoryMapper tradeHistoryMapper;
    private final TradeHistoryValidator tradeHistoryValidator;

    @Override
    @Transactional
    public TradeHistoryResponse createTradeHistory(final TradeHistoryCreateRequest request, final int userId) {
        log.info("거래 내역 생성 시도 - 사용자: {}, 가격: {}, 타입: {}", userId, request.price(), request.tradeType());

        tradeHistoryValidator.validatePrice(request.price());

        final TradeHistory tradeHistory = tradeHistoryMapper.toEntity(request, userId);
        final TradeHistory savedTradeHistory = tradeHistoryRepository.save(tradeHistory);

        final Map<Integer, Product> productMap = getProductMap(List.of(savedTradeHistory));

        log.info("거래 내역 생성 완료 - ID: {}", savedTradeHistory.getId());
        return tradeHistoryMapper.toResponse(savedTradeHistory, productMap);
    }

    @Override
    @Transactional
    public void createItemTradeHistories(final int productId, final int buyerId, final int sellerId,
                                       final int finalPrice, final Integer depositId) {
        log.info("아이템 거래 내역 생성 - 상품: {}, 구매자: {}, 판매자: {}, 가격: {}", productId, buyerId, sellerId, finalPrice);

        final TradeHistory buyerTrade = TradeHistory.builder()
                .price(-finalPrice)  // 음수로 지출 표시
                .tradeType(TradeType.ITEM)
                .userId(buyerId)
                .productId(productId)
                .depositId(depositId)
                .build();

        final TradeHistory sellerTrade = TradeHistory.builder()
                .price(finalPrice)   // 양수로 수입 표시
                .tradeType(TradeType.ITEM)
                .userId(sellerId)
                .productId(productId)
                .depositId(depositId)
                .build();

        tradeHistoryRepository.saveAll(Arrays.asList(buyerTrade, sellerTrade));
        log.info("아이템 거래 내역 생성 완료 - 구매자: {}, 판매자: {}", buyerTrade.getId(), sellerTrade.getId());
    }

    @Override
    public TradeHistoryListResponse getMyTradeHistories(final int userId, final int page, final int size,
                                                      final TradeType type, final String startDate, final String endDate) {
        log.info("거래 내역 조회 - 사용자: {}, 페이지: {}, 크기: {}, 타입: {}", userId, page, size, type);

        final LocalDateTime startDateTime = tradeHistoryValidator.parseDate(startDate);
        final LocalDateTime endDateTime = tradeHistoryValidator.parseEndDate(endDate);

        tradeHistoryValidator.validateDateRange(startDateTime, endDateTime);

        final Pageable pageable = PageRequest.of(page - 1, size);
        final Page<TradeHistory> tradeHistoryPage = tradeHistoryRepository.findByUserIdWithFilters(
                userId, type, startDateTime, endDateTime, pageable);

        final Map<Integer, Product> productMap = getProductMap(tradeHistoryPage.getContent());

        return tradeHistoryMapper.toTradeHistoryListResponse(tradeHistoryPage, productMap);
    }

    @Override
    public TradeHistoryResponse getTradeHistoryDetail(final Long tradeHistoryId, final int userId) {
        log.info("거래 내역 상세 조회 - ID: {}, 사용자: {}", tradeHistoryId, userId);

        final TradeHistory tradeHistory = tradeHistoryRepository.findById(tradeHistoryId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TRADE_HISTORY_NOT_FOUND));

        tradeHistoryValidator.validateTradeHistoryAccess(tradeHistory.getUserId(), userId);

        final Map<Integer, Product> productMap = getProductMap(List.of(tradeHistory));

        return tradeHistoryMapper.toResponse(tradeHistory, productMap);
    }

    @Override
    public TradeStatisticsResponse getTradeStatistics(final int userId, final String period, final TradeType type,
                                                     final String startDate, final String endDate) {
        log.info("거래 통계 조회 - 사용자: {}, 기간: {}, 타입: {}", userId, period, type);

        tradeHistoryValidator.validatePeriod(period);

        final LocalDateTime startDateTime = determineStartDateTime(period, startDate);
        final LocalDateTime endDateTime = tradeHistoryValidator.parseEndDate(endDate);

        tradeHistoryValidator.validateDateRange(startDateTime, endDateTime);

        final int totalIncome = tradeHistoryRepository.getTotalIncomeByPeriod(userId, startDateTime, endDateTime, type);
        final int totalExpense = tradeHistoryRepository.getTotalExpenseByPeriod(userId, startDateTime, endDateTime, type);
        final long totalTransactions = tradeHistoryRepository.getTransactionCountByPeriod(userId, startDateTime, endDateTime, type);

        final List<TradeStatisticsResponse.TradeTypeStatistics> tradeTypeStatistics =
                calculateTradeTypeStatistics(userId, startDateTime, endDateTime);

        return tradeHistoryMapper.toTradeStatisticsResponse(
                totalIncome, totalExpense, totalTransactions, period, tradeTypeStatistics);
    }

    private Map<Integer, Product> getProductMap(final List<TradeHistory> tradeHistories) {
        final List<Integer> productIds = tradeHistories.stream()
                .map(TradeHistory::getProductId)
                .filter(productId -> productId != null)
                .distinct()
                .toList();

        if (productIds.isEmpty()) {
            return Map.of();
        }

        final List<Long> longProductIds = productIds.stream()
                .map(Integer::longValue)
                .toList();

        return productRepository.findAllById(longProductIds).stream()
                .collect(Collectors.toMap(
                        product -> product.getId().intValue(),
                        product -> product
                ));
    }

    private LocalDateTime determineStartDateTime(final String period, final String startDate) {
        if (startDate != null && !startDate.trim().isEmpty()) {
            return tradeHistoryValidator.parseDate(startDate);
        }

        if (period == null) {
            return null;
        }

        final LocalDateTime now = LocalDateTime.now();
        return switch (period) {
            case "day" -> now.minusDays(1);
            case "week" -> now.minusWeeks(1);
            case "month" -> now.minusMonths(1);
            case "year" -> now.minusYears(1);
            default -> null;
        };
    }

    private List<TradeStatisticsResponse.TradeTypeStatistics> calculateTradeTypeStatistics(final int userId,
                                                                                          final LocalDateTime startDateTime,
                                                                                          final LocalDateTime endDateTime) {
        return Arrays.stream(TradeType.values())
                .map(tradeType -> {
                    final int income = tradeHistoryRepository.getTotalIncomeByPeriod(userId, startDateTime, endDateTime, tradeType);
                    final int expense = tradeHistoryRepository.getTotalExpenseByPeriod(userId, startDateTime, endDateTime, tradeType);
                    final long transactionCount = tradeHistoryRepository.getTransactionCountByPeriod(userId, startDateTime, endDateTime, tradeType);

                    return tradeHistoryMapper.toTradeTypeStatistics(tradeType, income, expense, transactionCount);
                })
                .filter(stat -> stat.transactionCount() > 0) // 거래가 있는 타입만 포함
                .toList();
    }
}