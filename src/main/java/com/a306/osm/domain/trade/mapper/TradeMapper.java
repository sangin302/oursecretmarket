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

    /**
     * 판매 내역 페이지(Page&lt;TradeHistory&gt;)를 SalesHistoryResponse DTO로 변환합니다.
     *
     * @param salesHistory 판매 내역을 담고 있는 Page 객체
     * @return 판매 내역 리스트와 페이지네이션 정보를 포함한 응답 DTO
     */
    @Mapping(target = "sales", expression = "java(mapSalesInfoFromTradeHistory(salesHistory.getContent()))")
    @Mapping(target = "pagination", expression = "java(mapPaginationInfo(salesHistory))")
    SalesHistoryResponse toSalesHistoryResponse(Page<TradeHistory> salesHistory);

    /**
     * 구매 내역 페이지(Page&lt;TradeHistory&gt;)를 PurchasesHistoryResponse DTO로 변환합니다.
     *
     * @param purchasesHistory 구매 내역을 담고 있는 Page 객체
     * @return 구매 내역 리스트와 페이지네이션 정보를 포함한 응답 DTO
     */
    @Mapping(target = "purchases", expression = "java(mapPurchasesInfoFromTradeHistory(purchasesHistory.getContent()))")
    @Mapping(target = "pagination", expression = "java(mapPaginationInfo(purchasesHistory))")
    PurchasesHistoryResponse toPurchasesHistoryResponse(Page<TradeHistory> purchasesHistory);


    /**
     * TradeHistory 엔티티를 TradeDetailResponse DTO로 변환합니다.
     *
     * @param tradeHistory 변환할 거래 내역 엔티티
     * @return 변환된 거래 상세 정보 DTO
     */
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

    /**
     * 주어진 조건에 따라 사용자의 거래 통계 정보를 계산하여 TradeStatisticsApiResponse DTO로 변환합니다.
     *
     * @param userId                 사용자 ID
     * @param startDate              조회 시작일
     * @param endDate                조회 종료일
     * @param tradeTypeFilter        필터링할 거래 타입
     * @param categoryFilter         필터링할 상품 카테고리
     * @param tradeHistoryRepository 거래 내역 조회를 위한 리포지토리
     * @return 계산된 거래 통계 정보를 담은 응답 DTO
     */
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

    /**
     * 사용자의 거래 완료율을 계산합니다.
     *
     * @param userId                 사용자 ID
     * @param startDate              조회 시작일
     * @param endDate                조회 종료일
     * @param tradeHistoryRepository 거래 내역 조회를 위한 리포지토리
     * @return 거래 완료율 (백분율)
     */
    default double calculateCompletionRate(int userId, LocalDateTime startDate, LocalDateTime endDate,
                                           TradeHistoryRepository tradeHistoryRepository) {
        long totalTrades = tradeHistoryRepository.countTotalTradesByUserId(userId, startDate, endDate);
        long completedTrades = tradeHistoryRepository.countCompletedTradesByUserId(userId, startDate, endDate);

        if (totalTrades == 0) {
            return 0.0;
        }

        return (double) completedTrades / totalTrades * 100.0;
    }

    /**
     * 거래 유형(판매/구매)별 통계를 계산합니다.
     *
     * @param userId                 사용자 ID
     * @param startDate              조회 시작일
     * @param endDate                조회 종료일
     * @param tradeHistoryRepository 거래 내역 조회를 위한 리포지토리
     * @return 거래 유형별 통계 정보 리스트
     */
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

    /**
     * 시간대별(일별) 거래 통계를 계산합니다.
     *
     * @param userId                 사용자 ID
     * @param startDate              조회 시작일
     * @param endDate                조회 종료일
     * @param tradeHistoryRepository 거래 내역 조회를 위한 리포지토리
     * @return 일별 거래 통계 정보 리스트
     */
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

    /**
     * 카테고리별 거래 통계를 계산합니다.
     *
     * @param userId                 사용자 ID
     * @param startDate              조회 시작일
     * @param endDate                조회 종료일
     * @param tradeHistoryRepository 거래 내역 조회를 위한 리포지토리
     * @return 카테고리별 거래 통계 정보 리스트
     */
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

    /**
     * 가격대별 거래 분포를 계산합니다.
     *
     * @param userId                 사용자 ID
     * @param startDate              조회 시작일
     * @param endDate                조회 종료일
     * @param tradeHistoryRepository 거래 내역 조회를 위한 리포지토리
     * @return 가격대별 거래 분포 정보 리스트
     */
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

    /**
     * 거래 내역 리스트(List&lt;TradeHistory&gt;)를 판매 정보(SaleInfo) 리스트로 변환합니다.
     *
     * @param tradeHistories 거래 내역 엔티티 리스트
     * @return 변환된 판매 정보 DTO 리스트
     */
    default List<SalesHistoryResponse.SaleInfo> mapSalesInfoFromTradeHistory(List<TradeHistory> tradeHistories) {
        return tradeHistories.stream()
                .map(this::mapSaleInfoFromTradeHistory)
                .toList();
    }

    /**
     * 단일 거래 내역(TradeHistory)을 판매 정보(SaleInfo) DTO로 변환합니다.
     *
     * @param tradeHistory 거래 내역 엔티티
     * @return 변환된 판매 정보 DTO
     */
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

    /**
     * 거래 내역 리스트(List<TradeHistory>)를 구매 정보(PurchaseInfo) 리스트로 변환합니다.
     *
     * @param tradeHistories 거래 내역 엔티티 리스트
     * @return 변환된 구매 정보 DTO 리스트
     */
    default List<PurchasesHistoryResponse.PurchaseInfo> mapPurchasesInfoFromTradeHistory(
            List<TradeHistory> tradeHistories) {
        return tradeHistories.stream()
                .map(this::mapPurchaseInfoFromTradeHistory)
                .toList();
    }

    /**
     * 단일 거래 내역(TradeHistory)을 구매 정보(PurchaseInfo) DTO로 변환합니다.
     *
     * @param tradeHistory 거래 내역 엔티티
     * @return 변환된 구매 정보 DTO
     */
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

    /**
     * Spring Data의 Page 객체에서 페이지네이션 정보를 추출하여 PaginationInfo DTO로 변환합니다.
     *
     * @param page Page 객체
     * @return 변환된 페이지네이션 정보 DTO
     */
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
