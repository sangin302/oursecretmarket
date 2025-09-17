package com.a306.osm.domain.trade.mapper;

import com.a306.osm.domain.product.dto.response.ProductListResponse;
import com.a306.osm.domain.product.entity.ProductCategory;
import com.a306.osm.domain.trade.dto.response.PurchasesHistoryResponse;
import com.a306.osm.domain.trade.dto.response.SalesHistoryResponse;
import com.a306.osm.domain.trade.dto.response.TradeDetailResponse;
import com.a306.osm.domain.trade.dto.response.TradeStatisticsApiResponse;
import com.a306.osm.domain.trade.entity.TradeHistory;
import com.a306.osm.domain.trade.entity.TradeType;
import com.a306.osm.domain.trade.repository.TradeHistoryRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.springframework.data.domain.Page;

/**
 * Trade 도메인의 Entity와 DTO 간 변환을 담당하는 MapStruct 매퍼
 *
 * @Mapping 어노테이션 사용 정책: - 단순 Entity ↔ DTO 변환: @Mapping으로 명시적 매핑 - 복잡한 로직 (통계 계산, 집계 데이터): default method 사용 - 헬퍼 메소드:
 * private default method 사용
 */
@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        uses = {TradeHistoryRepository.class}
)
public interface TradeMapper {

    @Mapping(target = "sales", expression = "java(mapSalesInfoFromTradeHistory(salesHistory.getContent()))")
    @Mapping(target = "pagination", expression = "java(mapPaginationInfo(salesHistory))")
    SalesHistoryResponse toSalesHistoryResponse(Page<TradeHistory> salesHistory);

    @Mapping(target = "purchases", expression = "java(mapPurchasesInfoFromTradeHistory(purchasesHistory.getContent()))")
    @Mapping(target = "pagination", expression = "java(mapPaginationInfo(purchasesHistory))")
    PurchasesHistoryResponse toPurchasesHistoryResponse(Page<TradeHistory> purchasesHistory);


    @Mapping(target = "id", source = "id")
    @Mapping(target = "price", source = "price")
    @Mapping(target = "type", expression = "java(tradeHistory.getTradeType().getDescription())")
    @Mapping(target = "createdAt", source = "createdAt")
    @Mapping(target = "updatedAt", source = "updatedAt")
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "product", ignore = true)
    @Mapping(target = "deposit", ignore = true)
    @Mapping(target = "participants", ignore = true)
    TradeDetailResponse toTradeDetailResponse(TradeHistory tradeHistory);

    default TradeStatisticsApiResponse toTradeStatisticsApiResponse(int userId, LocalDateTime startDate,
                                                                    LocalDateTime endDate,
                                                                    TradeType tradeTypeFilter,
                                                                    ProductCategory categoryFilter,
                                                                    TradeHistoryRepository tradeHistoryRepository) {
        // 기본 통계 계산
        long totalTrades = tradeHistoryRepository.countTotalTradesByUserId(userId, startDate, endDate);
        long totalVolume = tradeHistoryRepository.sumTotalVolumeByUserId(userId, startDate, endDate);
        int averagePrice = totalTrades > 0 ? (int) (totalVolume / totalTrades) : 0;
        double completionRate = calculateCompletionRate(userId, startDate, endDate, tradeHistoryRepository);

        TradeStatisticsApiResponse.SummaryInfo summary =
                new TradeStatisticsApiResponse.SummaryInfo(totalTrades, totalVolume, averagePrice, completionRate);

        // 타입별 통계
        List<TradeStatisticsApiResponse.TypeStatistics> byType = calculateTypeStatistics(userId, startDate, endDate,
                tradeHistoryRepository);

        // 카테고리별 통계
        List<TradeStatisticsApiResponse.CategoryStatistics> byCategory = calculateCategoryStatistics(userId, startDate,
                endDate, tradeHistoryRepository);

        // 시간대별 통계
        List<TradeStatisticsApiResponse.TimelineStatistics> timeline = calculateTimelineStatistics(userId, startDate,
                endDate, tradeHistoryRepository);

        // 가격 분포
        List<TradeStatisticsApiResponse.PriceDistribution> priceDistribution = calculatePriceDistribution(userId,
                startDate, endDate, tradeHistoryRepository);

        return new TradeStatisticsApiResponse(summary, byType, byCategory, timeline, priceDistribution);
    }

    // === 통계 계산 헬퍼 메서드들 ===

    default double calculateCompletionRate(int userId, LocalDateTime startDate, LocalDateTime endDate,
                                           TradeHistoryRepository tradeHistoryRepository) {
        long totalTrades = tradeHistoryRepository.countTotalTradesByUserId(userId, startDate, endDate);
        long completedTrades = tradeHistoryRepository.countCompletedTradesByUserId(userId, startDate, endDate);

        if (totalTrades == 0) {
            return 0.0;
        }

        return (double) completedTrades / totalTrades * 100.0;
    }

    default List<TradeStatisticsApiResponse.TypeStatistics> calculateTypeStatistics(int userId, LocalDateTime startDate,
                                                                                    LocalDateTime endDate,
                                                                                    TradeHistoryRepository tradeHistoryRepository) {
        List<Object[]> results = tradeHistoryRepository.findTypeStatisticsByUserId(userId, startDate, endDate);

        return results.stream()
                .map(result -> {
                    TradeType type = (TradeType) result[0];
                    long count = (Long) result[1];
                    long volume = (Long) result[2];
                    int averagePrice = count > 0 ? (int) (volume / count) : 0;

                    return new TradeStatisticsApiResponse.TypeStatistics(
                            type.getDescription(),
                            count,
                            volume,
                            averagePrice
                    );
                })
                .toList();
    }

    default List<TradeStatisticsApiResponse.TimelineStatistics> calculateTimelineStatistics(int userId,
                                                                                            LocalDateTime startDate,
                                                                                            LocalDateTime endDate,
                                                                                            TradeHistoryRepository tradeHistoryRepository) {
        List<Object[]> results = tradeHistoryRepository.findTimelineStatisticsByUserId(userId, startDate, endDate);

        return results.stream()
                .map(result -> {
                    LocalDate date = (LocalDate) result[0];
                    long count = (Long) result[1];
                    long volume = (Long) result[2];

                    return new TradeStatisticsApiResponse.TimelineStatistics(date, count, volume);
                })
                .toList();
    }

    default List<TradeStatisticsApiResponse.CategoryStatistics> calculateCategoryStatistics(int userId,
                                                                                            LocalDateTime startDate,
                                                                                            LocalDateTime endDate,
                                                                                            TradeHistoryRepository tradeHistoryRepository) {
        List<Object[]> results = tradeHistoryRepository.findCategoryStatisticsByUserId(userId, startDate, endDate);

        return results.stream()
                .map(result -> {
                    TradeType tradeType = (TradeType) result[0];
                    long count = (Long) result[1];
                    long volume = (Long) result[2];
                    int averagePrice = count > 0 ? (int) (volume / count) : 0;

                    return new TradeStatisticsApiResponse.CategoryStatistics(
                            tradeType.getDescription(),
                            count,
                            volume,
                            averagePrice
                    );
                })
                .toList();
    }

    default List<TradeStatisticsApiResponse.PriceDistribution> calculatePriceDistribution(int userId,
                                                                                          LocalDateTime startDate,
                                                                                          LocalDateTime endDate,
                                                                                          TradeHistoryRepository tradeHistoryRepository) {
        List<Object[]> results = tradeHistoryRepository.findPriceDistributionByUserId(userId, startDate, endDate);
        long totalTrades = tradeHistoryRepository.countTotalTradesByUserId(userId, startDate, endDate);

        return results.stream()
                .map(result -> {
                    String priceRange = (String) result[0];
                    long count = (Long) result[1];
                    double percentage = totalTrades > 0 ? (double) count / totalTrades * 100.0 : 0.0;

                    return new TradeStatisticsApiResponse.PriceDistribution(
                            priceRange,
                            count,
                            percentage
                    );
                })
                .toList();
    }

    // === 헬퍼 메서드들 ===

    // 단순화된 판매 내역 매핑 (TradeHistory 기반)
    default List<SalesHistoryResponse.SaleInfo> mapSalesInfoFromTradeHistory(List<TradeHistory> tradeHistories) {
        return tradeHistories.stream()
                .map(this::mapSaleInfoFromTradeHistory)
                .toList();
    }

    default SalesHistoryResponse.SaleInfo mapSaleInfoFromTradeHistory(TradeHistory tradeHistory) {
        return new SalesHistoryResponse.SaleInfo(
                tradeHistory.getId(),                    // productId 대신 tradeHistory ID 사용
                "거래 내역 #" + tradeHistory.getId(),        // 상품명 대신 거래 ID
                tradeHistory.getAbsoluteAmount(),        // 거래 금액
                new String[0],                           // 이미지 없음
                tradeHistory.getCreatedAt(),             // 거래 시간
                List.of()                                // 예치금 정보 없음
        );
    }

    // 단순화된 구매 내역 매핑 (TradeHistory 기반)
    default List<PurchasesHistoryResponse.PurchaseInfo> mapPurchasesInfoFromTradeHistory(List<TradeHistory> tradeHistories) {
        return tradeHistories.stream()
                .map(this::mapPurchaseInfoFromTradeHistory)
                .toList();
    }

    default PurchasesHistoryResponse.PurchaseInfo mapPurchaseInfoFromTradeHistory(TradeHistory tradeHistory) {
        return new PurchasesHistoryResponse.PurchaseInfo(
                tradeHistory.getId(),                    // depositId 대신 tradeHistory ID 사용
                tradeHistory.getAbsoluteAmount(),        // 거래 금액
                true,                                    // 처리완료로 간주
                tradeHistory.getCreatedAt(),             // 거래 시간
                tradeHistory.getCreatedAt(),             // 처리시간 = 거래시간
                tradeHistory.getId(),                    // productId 대신 tradeHistory ID
                "거래 내역 #" + tradeHistory.getId(),        // 상품명 대신 거래 ID
                new String[0],                           // 이미지 없음
                0                                        // 판매자 ID 없음
        );
    }

    default ProductListResponse.PaginationInfo mapPaginationInfo(Page<?> page) {
        return new ProductListResponse.PaginationInfo(
                page.getNumber() + 1,
                page.getSize(),
                (int) page.getTotalElements(),
                page.getTotalPages(),
                page.hasPrevious(),
                page.hasNext()
        );
    }
}
