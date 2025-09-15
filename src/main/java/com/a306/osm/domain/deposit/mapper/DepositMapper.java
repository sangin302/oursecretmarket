package com.a306.osm.domain.deposit.mapper;

import com.a306.osm.domain.deposit.dto.response.DepositCompleteResponse;
import com.a306.osm.domain.deposit.dto.response.DepositCreateResponse;
import com.a306.osm.domain.deposit.entity.Deposit;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.user.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface DepositMapper {

    @Mapping(target = "deposit", expression = "java(mapDepositInfo(deposit))")
    @Mapping(target = "walletSnapshot", expression = "java(mapWalletSnapshot(user))")
    DepositCreateResponse toDepositCreateResponse(Deposit deposit, User user);

    @Mapping(target = "trade", expression = "java(mapTradeInfo(deposit, buyer, seller, finalPrice))")
    @Mapping(target = "product", expression = "java(mapProductInfo(product))")
    DepositCompleteResponse toDepositCompleteResponse(Deposit deposit, Product product, User buyer, User seller, int finalPrice);

    default DepositCreateResponse.WalletSnapshot mapWalletSnapshot(User user) {
        // TODO: 실제 예치된 쌀 계산 로직 구현 필요
        int ssalReserved = 0; // 현재 사용자의 총 예치금 합계
        return new DepositCreateResponse.WalletSnapshot(
                user.getSsal() + ssalReserved, // 총 쌀
                ssalReserved, // 예치된 쌀
                user.getSsal() // 사용 가능한 쌀
        );
    }

    default DepositCreateResponse.DepositInfo mapDepositInfo(Deposit deposit) {
        return new DepositCreateResponse.DepositInfo(
                deposit.getId(),
                (long)deposit.getProductId(),  // int to Long 변환
                deposit.getPrice(),
                deposit.isBoolProcessed(),
                deposit.getCreatedAt()
        );
    }

    default DepositCompleteResponse.TradeInfo mapTradeInfo(Deposit deposit, User buyer, User seller, int finalPrice) {
        return new DepositCompleteResponse.TradeInfo(
                deposit.getId(),
                finalPrice,
                deposit.getProcessedAt(),
                mapUserInfo(buyer),
                mapUserInfo(seller)
        );
    }

    default DepositCompleteResponse.ProductInfo mapProductInfo(Product product) {
        return new DepositCompleteResponse.ProductInfo(
                product.getId(),
                product.getName(),
                product.isBoolSold()
        );
    }

    default DepositCompleteResponse.UserInfo mapUserInfo(User user) {
        return new DepositCompleteResponse.UserInfo(
                user.getId().intValue(),
                user.getNickname()
        );
    }
}