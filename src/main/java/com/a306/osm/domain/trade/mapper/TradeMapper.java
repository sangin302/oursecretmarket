package com.a306.osm.domain.trade.mapper;

import com.a306.osm.domain.deposit.entity.Deposit;
import com.a306.osm.domain.deposit.repository.DepositRepository;
import com.a306.osm.domain.product.dto.response.ProductListResponse;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.product.entity.ProductCategory;
import com.a306.osm.domain.product.repository.ProductRepository;
import com.a306.osm.domain.trade.dto.response.PurchasesHistoryResponse;
import com.a306.osm.domain.trade.dto.response.SalesHistoryResponse;
import com.a306.osm.domain.trade.dto.response.TradeDetailResponse;
import com.a306.osm.domain.trade.dto.response.TradeStatisticsApiResponse;
import com.a306.osm.domain.trade.entity.TradeHistory;
import com.a306.osm.domain.trade.entity.TradeType;
import com.a306.osm.domain.trade.repository.TradeHistoryRepository;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.global.utils.ImageUtils;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TradeMapper {

    private final TradeHistoryRepository tradeHistoryRepository;
    private final ProductRepository productRepository;
    private final DepositRepository depositRepository;

    public SalesHistoryResponse toSalesHistoryResponse(final Page<Product> salesProducts, final int userId) {
        final List<SalesHistoryResponse.SaleInfo> sales = salesProducts.getContent().stream()
                .map(product -> toSaleInfo(product, userId))
                .toList();

        final ProductListResponse.PaginationInfo pagination = new ProductListResponse.PaginationInfo(
                salesProducts.getNumber() + 1,
                salesProducts.getSize(),
                (int) salesProducts.getTotalElements(),
                salesProducts.getTotalPages(),
                salesProducts.hasPrevious(),
                salesProducts.hasNext()
        );

        return new SalesHistoryResponse(sales, pagination);
    }

    private SalesHistoryResponse.SaleInfo toSaleInfo(final Product product, final int userId) {
        // 해당 상품의 처리된 예치금 목록 조회
        final List<Deposit> productDeposits = depositRepository.findByProductIdAndBoolProcessedTrue(product.getId().intValue());
        final List<SalesHistoryResponse.SaleInfo.DepositInfo> deposits = productDeposits.stream()
                .map(deposit -> new SalesHistoryResponse.SaleInfo.DepositInfo(
                        deposit.getId(),
                        deposit.getPrice(),
                        deposit.isBoolProcessed(),
                        deposit.getCreatedAt(),
                        deposit.getProcessedAt(),
                        deposit.getUserId()
                ))
                .toList();

        return new SalesHistoryResponse.SaleInfo(
                product.getId(),
                product.getName(),
                product.getPrice(),
                convertImageUrlToArray(product.getImageUrl()),
                product.getUpdatedAt(), // 거래 완료 시점으로 가정
                deposits
        );
    }

    public PurchasesHistoryResponse toPurchasesHistoryResponse(final Page<Deposit> purchases) {
        final List<PurchasesHistoryResponse.PurchaseInfo> purchaseInfos = purchases.getContent().stream()
                .map(this::toPurchaseInfo)
                .toList();

        final ProductListResponse.PaginationInfo pagination = new ProductListResponse.PaginationInfo(
                purchases.getNumber() + 1,
                purchases.getSize(),
                (int) purchases.getTotalElements(),
                purchases.getTotalPages(),
                purchases.hasPrevious(),
                purchases.hasNext()
        );

        return new PurchasesHistoryResponse(purchaseInfos, pagination);
    }

    private PurchasesHistoryResponse.PurchaseInfo toPurchaseInfo(final Deposit deposit) {
        // Product 정보 조회
        final Product product = productRepository.findById((long) deposit.getProductId()).orElse(null);

        final String productName = product != null ? product.getName() : "알 수 없는 상품";
        final String[] productImages = product != null ?
                convertImageUrlToArray(product.getImageUrl()) : new String[0];
        final int sellerId = product != null ? product.getUserId() : 0;

        return new PurchasesHistoryResponse.PurchaseInfo(
                deposit.getId(),
                deposit.getPrice(),
                deposit.isBoolProcessed(),
                deposit.getCreatedAt(),
                deposit.getProcessedAt(),
                (long) deposit.getProductId(),
                productName,
                productImages,
                sellerId
        );
    }

    public TradeDetailResponse toTradeDetailResponse(final TradeHistory tradeHistory,
                                                   final Product product,
                                                   final Deposit deposit,
                                                   final User seller,
                                                   final User buyer) {
        final TradeDetailResponse.ProductInfo productInfo = product != null ?
                new TradeDetailResponse.ProductInfo(
                        product.getId(),
                        product.getName(),
                        product.getText(),
                        convertImageUrlToArray(product.getImageUrl()),
                        product.getCategory().getDescription(),
                        product.getUserId()
                ) : null;

        final TradeDetailResponse.DepositInfo depositInfo = deposit != null ?
                new TradeDetailResponse.DepositInfo(
                        deposit.getId(),
                        deposit.getPrice(),
                        deposit.isBoolProcessed(),
                        deposit.getCreatedAt(),
                        deposit.getProcessedAt(),
                        deposit.getUserId()
                ) : null;

        final TradeDetailResponse.ParticipantsInfo.UserInfo sellerInfo = seller != null ?
                new TradeDetailResponse.ParticipantsInfo.UserInfo(
                        seller.getId().intValue(),
                        seller.getNickname(),
                        seller.getGrade(),
                        seller.getClassName()
                ) : null;

        final TradeDetailResponse.ParticipantsInfo.UserInfo buyerInfo = buyer != null ?
                new TradeDetailResponse.ParticipantsInfo.UserInfo(
                        buyer.getId().intValue(),
                        buyer.getNickname(),
                        buyer.getGrade(),
                        buyer.getClassName()
                ) : null;

        final TradeDetailResponse.ParticipantsInfo participants =
                new TradeDetailResponse.ParticipantsInfo(sellerInfo, buyerInfo);

        return new TradeDetailResponse(
                tradeHistory.getId(),
                tradeHistory.getPrice(),
                tradeHistory.getTradeType().getDescription(),
                tradeHistory.getCreatedAt(),
                tradeHistory.getUpdatedAt(),
                tradeHistory.getUserId(),
                productInfo,
                depositInfo,
                participants
        );
    }

    public TradeStatisticsApiResponse toTradeStatisticsApiResponse(final int userId,
                                                                 final LocalDateTime startDate,
                                                                 final LocalDateTime endDate,
                                                                 final TradeType tradeTypeFilter,
                                                                 final ProductCategory categoryFilter) {
        // 기본 통계 계산
        final long totalTrades = tradeHistoryRepository.countTotalTradesByUserId(userId, startDate, endDate);
        final long totalVolume = tradeHistoryRepository.sumTotalVolumeByUserId(userId, startDate, endDate);
        final int averagePrice = totalTrades > 0 ? (int) (totalVolume / totalTrades) : 0;
        final double completionRate = calculateCompletionRate(userId, startDate, endDate);

        final TradeStatisticsApiResponse.SummaryInfo summary =
                new TradeStatisticsApiResponse.SummaryInfo(totalTrades, totalVolume, averagePrice, completionRate);

        // 타입별 통계
        final List<TradeStatisticsApiResponse.TypeStatistics> byType = calculateTypeStatistics(userId, startDate, endDate);

        // 카테고리별 통계
        final List<TradeStatisticsApiResponse.CategoryStatistics> byCategory = calculateCategoryStatistics(userId, startDate, endDate);

        // 시간대별 통계
        final List<TradeStatisticsApiResponse.TimelineStatistics> timeline = calculateTimelineStatistics(userId, startDate, endDate);

        // 가격 분포
        final List<TradeStatisticsApiResponse.PriceDistribution> priceDistribution = calculatePriceDistribution(userId, startDate, endDate);

        return new TradeStatisticsApiResponse(summary, byType, byCategory, timeline, priceDistribution);
    }

    private double calculateCompletionRate(final int userId, final LocalDateTime startDate, final LocalDateTime endDate) {
        final long totalTrades = tradeHistoryRepository.countTotalTradesByUserId(userId, startDate, endDate);
        final long completedTrades = tradeHistoryRepository.countCompletedTradesByUserId(userId, startDate, endDate);

        if (totalTrades == 0) {
            return 0.0;
        }

        return (double) completedTrades / totalTrades * 100.0;
    }

    private List<TradeStatisticsApiResponse.TypeStatistics> calculateTypeStatistics(final int userId,
                                                                                  final LocalDateTime startDate,
                                                                                  final LocalDateTime endDate) {
        final List<Object[]> results = tradeHistoryRepository.findTypeStatisticsByUserId(userId, startDate, endDate);

        return results.stream()
                .map(result -> {
                    final TradeType type = (TradeType) result[0];
                    final long count = (Long) result[1];
                    final long volume = (Long) result[2];
                    final int averagePrice = count > 0 ? (int) (volume / count) : 0;

                    return new TradeStatisticsApiResponse.TypeStatistics(
                            type.getDescription(),
                            count,
                            volume,
                            averagePrice
                    );
                })
                .toList();
    }

    private List<TradeStatisticsApiResponse.TimelineStatistics> calculateTimelineStatistics(final int userId,
                                                                                           final LocalDateTime startDate,
                                                                                           final LocalDateTime endDate) {
        final List<Object[]> results = tradeHistoryRepository.findTimelineStatisticsByUserId(userId, startDate, endDate);

        return results.stream()
                .map(result -> {
                    final LocalDate date = (LocalDate) result[0];
                    final long count = (Long) result[1];
                    final long volume = (Long) result[2];

                    return new TradeStatisticsApiResponse.TimelineStatistics(date, count, volume);
                })
                .toList();
    }

    private List<TradeStatisticsApiResponse.CategoryStatistics> calculateCategoryStatistics(final int userId,
                                                                                          final LocalDateTime startDate,
                                                                                          final LocalDateTime endDate) {
        final List<Object[]> results = tradeHistoryRepository.findCategoryStatisticsByUserId(userId, startDate, endDate);

        return results.stream()
                .map(result -> {
                    final ProductCategory category = (ProductCategory) result[0];
                    final long count = (Long) result[1];
                    final long volume = (Long) result[2];
                    final int averagePrice = count > 0 ? (int) (volume / count) : 0;

                    return new TradeStatisticsApiResponse.CategoryStatistics(
                            category.getDescription(),
                            count,
                            volume,
                            averagePrice
                    );
                })
                .toList();
    }

    private List<TradeStatisticsApiResponse.PriceDistribution> calculatePriceDistribution(final int userId,
                                                                                         final LocalDateTime startDate,
                                                                                         final LocalDateTime endDate) {
        final List<Object[]> results = tradeHistoryRepository.findPriceDistributionByUserId(userId, startDate, endDate);
        final long totalTrades = tradeHistoryRepository.countTotalTradesByUserId(userId, startDate, endDate);

        return results.stream()
                .map(result -> {
                    final String priceRange = (String) result[0];
                    final long count = (Long) result[1];
                    final double percentage = totalTrades > 0 ? (double) count / totalTrades * 100.0 : 0.0;

                    return new TradeStatisticsApiResponse.PriceDistribution(
                            priceRange,
                            count,
                            percentage
                    );
                })
                .toList();
    }

    private String[] convertImageUrlToArray(final String imageUrl) {
        if (imageUrl == null || imageUrl.trim().isEmpty()) {
            return new String[0];
        }
        final List<String> imageList = ImageUtils.stringToImageList(imageUrl);
        return imageList.toArray(new String[0]);
    }
}