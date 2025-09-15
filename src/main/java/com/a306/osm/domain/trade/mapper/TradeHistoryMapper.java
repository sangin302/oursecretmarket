package com.a306.osm.domain.trade.mapper;

import com.a306.osm.domain.product.dto.response.ProductListResponse;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.trade.dto.request.TradeHistoryCreateRequest;
import com.a306.osm.domain.trade.dto.response.TradeHistoryListResponse;
import com.a306.osm.domain.trade.dto.response.TradeHistoryResponse;
import com.a306.osm.domain.trade.dto.response.TradeStatisticsResponse;
import com.a306.osm.domain.trade.entity.TradeHistory;
import com.a306.osm.domain.trade.entity.TradeType;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.springframework.data.domain.Page;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TradeHistoryMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "userId", source = "userId")
    TradeHistory toEntity(TradeHistoryCreateRequest request, int userId);

    @Mapping(target = "tradeTypeDescription", expression = "java(tradeHistory.getTradeType().getDescription())")
    @Mapping(target = "productInfo", expression = "java(mapProductInfo(productMap, tradeHistory.getProductId()))")
    TradeHistoryResponse toResponse(TradeHistory tradeHistory, Map<Integer, Product> productMap);

    default TradeHistoryResponse.ProductInfo mapProductInfo(Map<Integer, Product> productMap, Integer productId) {
        if (productId == null || productMap == null) {
            return null;
        }

        Product product = productMap.get(productId);
        if (product == null) {
            return null;
        }

        return new TradeHistoryResponse.ProductInfo(
            product.getId(),
            product.getName(),
            product.getImageUrl()
        );
    }

    default TradeHistoryListResponse toTradeHistoryListResponse(Page<TradeHistory> tradeHistoryPage,
                                                              Map<Integer, Product> productMap) {
        List<TradeHistoryResponse> tradeHistories = tradeHistoryPage.getContent().stream()
            .map(tradeHistory -> toResponse(tradeHistory, productMap))
            .toList();

        ProductListResponse.PaginationInfo pagination = new ProductListResponse.PaginationInfo(
            tradeHistoryPage.getNumber() + 1,
            tradeHistoryPage.getSize(),
            (int) tradeHistoryPage.getTotalElements(),
            tradeHistoryPage.getTotalPages(),
            tradeHistoryPage.hasPrevious(),
            tradeHistoryPage.hasNext()
        );

        return new TradeHistoryListResponse(tradeHistories, pagination);
    }

    default TradeStatisticsResponse toTradeStatisticsResponse(int totalIncome,
                                                            int totalExpense,
                                                            long totalTransactions,
                                                            String period,
                                                            List<TradeStatisticsResponse.TradeTypeStatistics> tradeTypeStatistics) {
        int netAmount = totalIncome + totalExpense; // expense는 이미 음수

        return new TradeStatisticsResponse(
            totalIncome,
            Math.abs(totalExpense),
            netAmount,
            totalTransactions,
            period,
            tradeTypeStatistics != null ? tradeTypeStatistics : List.of()
        );
    }

    default TradeStatisticsResponse.TradeTypeStatistics toTradeTypeStatistics(TradeType tradeType,
                                                                            int income,
                                                                            int expense,
                                                                            long transactionCount) {
        return new TradeStatisticsResponse.TradeTypeStatistics(
            tradeType.name(),
            tradeType.getDescription(),
            income,
            Math.abs(expense),
            transactionCount
        );
    }
}