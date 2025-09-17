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
        uses = {TradeHistoryRepository.class, ProductRepository.class, DepositRepository.class}
)
public interface TradeMapper {

    @Mapping(target = "sales", expression = "java(mapSalesInfo(salesProducts.getContent(), userId, depositRepository))")
    @Mapping(target = "pagination", expression = "java(mapPaginationInfo(salesProducts))")
    SalesHistoryResponse toSalesHistoryResponse(Page<Product> salesProducts, int userId,
                                                DepositRepository depositRepository);

    @Mapping(target = "purchases", expression = "java(mapPurchasesInfo(purchases.getContent(), productRepository))")
    @Mapping(target = "pagination", expression = "java(mapPaginationInfo(purchases))")
    PurchasesHistoryResponse toPurchasesHistoryResponse(Page<Deposit> purchases, ProductRepository productRepository);

    @Mapping(target = "id", source = "tradeHistory.id")
    @Mapping(target = "price", source = "tradeHistory.price")
    @Mapping(target = "type", expression = "java(tradeHistory.getTradeType().getDescription())")
    @Mapping(target = "createdAt", source = "tradeHistory.createdAt")
    @Mapping(target = "updatedAt", source = "tradeHistory.updatedAt")
    @Mapping(target = "userId", source = "tradeHistory.user.id")
    @Mapping(target = "product", expression = "java(mapProductInfo(product))")
    @Mapping(target = "deposit", expression = "java(mapDepositInfo(deposit))")
    @Mapping(target = "participants", expression = "java(mapParticipantsInfo(seller, buyer))")
    TradeDetailResponse toTradeDetailResponse(TradeHistory tradeHistory, Product product, Deposit deposit, User seller,
                                              User buyer);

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
                    ProductCategory category = (ProductCategory) result[0];
                    long count = (Long) result[1];
                    long volume = (Long) result[2];
                    int averagePrice = count > 0 ? (int) (volume / count) : 0;

                    return new TradeStatisticsApiResponse.CategoryStatistics(
                            category.getDescription(),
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

    default List<SalesHistoryResponse.SaleInfo> mapSalesInfo(List<Product> products, int userId,
                                                             DepositRepository depositRepository) {
        return products.stream()
                .map(product -> mapSaleInfo(product, userId, depositRepository))
                .toList();
    }

    default SalesHistoryResponse.SaleInfo mapSaleInfo(Product product, int userId,
                                                      DepositRepository depositRepository) {
        List<Deposit> productDeposits = depositRepository.findByProductIdAndBoolProcessedTrue(
                product.getId().intValue());
        List<SalesHistoryResponse.SaleInfo.DepositInfo> deposits = productDeposits.stream()
                .map(deposit -> new SalesHistoryResponse.SaleInfo.DepositInfo(
                        deposit.getId(),
                        deposit.getPrice(),
                        deposit.isBoolProcessed(),
                        deposit.getCreatedAt(),
                        deposit.getProcessedAt(),
                        deposit.getUser().getId()
                ))
                .toList();

        return new SalesHistoryResponse.SaleInfo(
                product.getId(),
                product.getName(),
                product.getPrice(),
                convertImageUrlToArray(product.getImageUrls()),
                product.getUpdatedAt(),
                deposits
        );
    }

    default List<PurchasesHistoryResponse.PurchaseInfo> mapPurchasesInfo(List<Deposit> deposits,
                                                                         ProductRepository productRepository) {
        return deposits.stream()
                .map(deposit -> mapPurchaseInfo(deposit, productRepository))
                .toList();
    }

    default PurchasesHistoryResponse.PurchaseInfo mapPurchaseInfo(Deposit deposit,
                                                                  ProductRepository productRepository) {
        Product product = productRepository.findById(deposit.getProduct().getId()).orElse(null);

        String productName = product != null ? product.getName() : "알 수 없는 상품";
        String[] productImages = product != null ? convertImageUrlToArray(product.getImageUrls()) : new String[0];
        int sellerId = product != null ? product.getUser().getId() : 0;

        return new PurchasesHistoryResponse.PurchaseInfo(
                deposit.getId(),
                deposit.getPrice(),
                deposit.isBoolProcessed(),
                deposit.getCreatedAt(),
                deposit.getProcessedAt(),
                deposit.getProduct().getId(),
                productName,
                productImages,
                sellerId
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

    default TradeDetailResponse.ProductInfo mapProductInfo(Product product) {
        if (product == null) {
            return null;
        }

        return new TradeDetailResponse.ProductInfo(
                product.getId(),
                product.getName(),
                product.getText(),
                convertImageUrlToArray(product.getImageUrls()),
                product.getCategory().getDescription(),
                product.getUser().getId()
        );
    }

    default TradeDetailResponse.DepositInfo mapDepositInfo(Deposit deposit) {
        if (deposit == null) {
            return null;
        }

        return new TradeDetailResponse.DepositInfo(
                deposit.getId(),
                deposit.getPrice(),
                deposit.isBoolProcessed(),
                deposit.getCreatedAt(),
                deposit.getProcessedAt(),
                deposit.getUser().getId()
        );
    }

    default TradeDetailResponse.ParticipantsInfo mapParticipantsInfo(User seller, User buyer) {
        TradeDetailResponse.ParticipantsInfo.UserInfo sellerInfo = seller != null ?
                new TradeDetailResponse.ParticipantsInfo.UserInfo(
                        seller.getId(),
                        seller.getNickname(),
                        seller.getGrade(),
                        seller.getClassName()
                ) : null;

        TradeDetailResponse.ParticipantsInfo.UserInfo buyerInfo = buyer != null ?
                new TradeDetailResponse.ParticipantsInfo.UserInfo(
                        buyer.getId(),
                        buyer.getNickname(),
                        buyer.getGrade(),
                        buyer.getClassName()
                ) : null;

        return new TradeDetailResponse.ParticipantsInfo(sellerInfo, buyerInfo);
    }

    // === 이미지 URL 변환 헬퍼 메서드 ===

    default String[] convertImageUrlToArray(String imageUrl) {
        if (imageUrl == null || imageUrl.trim().isEmpty()) {
            return new String[0];
        }
        List<String> imageList = ImageUtils.stringToImageList(imageUrl);
        return imageList.toArray(new String[0]);
    }

    default String[] convertImageUrlToArray(List<String> imageUrls) {
        if (imageUrls == null || imageUrls.isEmpty()) {
            return new String[0];
        }
        return imageUrls.toArray(new String[0]);
    }
}
