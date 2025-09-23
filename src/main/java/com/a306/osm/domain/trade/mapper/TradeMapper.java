package com.a306.osm.domain.trade.mapper;

import com.a306.osm.domain.trade.dto.response.TradeListResponse;
import com.a306.osm.domain.trade.entity.TradeHistory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.springframework.data.domain.Page;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface TradeMapper {

    @Mapping(target = "trades", source = "content")
    @Mapping(target = "pagination", expression = "java(mapPaginationInfo(page))")
    TradeListResponse toTradeListResponse(Page<TradeHistory> page);

    @Mapping(source = "id", target = "tradeId")
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.ssal", target = "totalSsal")
    @Mapping(target = "tradeType", expression = "java(history.getTradeType().getName())") // 코드값만
    @Mapping(target = "title", expression = "java(history.getTitle())")
    TradeListResponse.TradeInfo toTradeInfo(TradeHistory history);

    default TradeListResponse.PaginationInfo mapPaginationInfo(Page<TradeHistory> page) {
        return new TradeListResponse.PaginationInfo(
                page.getNumber() + 1,
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.hasNext(),
                page.hasPrevious()
        );
    }
}


