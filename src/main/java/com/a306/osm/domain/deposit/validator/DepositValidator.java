package com.a306.osm.domain.deposit.validator;

import com.a306.osm.domain.deposit.entity.Deposit;
import com.a306.osm.domain.deposit.repository.DepositRepository;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DepositValidator {

    private final DepositRepository depositRepository;

    /**
     * 상품이 예치금 등록 가능한 상태인지 검증합니다.
     */
    public void validateProductForDeposit(final Product product) {
        if (product.isBoolSold()) {
            throw new BusinessException(ErrorCode.PRODUCT_ALREADY_SOLD);
        }
        if (!product.isBoolActive()) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_ACTIVE);
        }
    }

    /**
     * 사용자가 예치금을 등록할 수 있는 상태인지 검증합니다.
     */
    public void validateUserForDeposit(final User user, final int price) {
        if (user.getSsal() < price) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_SSAL);
        }
        if (user.isBoolBlocked()) {
            throw new BusinessException(ErrorCode.USER_BLOCKED);
        }
    }

    /**
     * 동일 사용자가 같은 상품에 이미 예치금을 등록했는지 검증합니다.
     */
    public void validateDuplicateDeposit(final Integer userId, final Integer productId) {
        if (depositRepository.existsByUser_IdAndProduct_IdAndBoolProcessedFalse(userId, productId)) {
            throw new BusinessException(ErrorCode.DEPOSIT_ALREADY_EXISTS);
        }
    }

    /**
     * 예치금 가격이 유효한지 검증합니다 (100원 이상, 10원 단위).
     */
    public void validateDepositPrice(final int price) {
        if (price < 100) {
            throw new BusinessException(ErrorCode.DEPOSIT_PRICE_TOO_LOW);
        }
        if (price % 10 != 0) {
            throw new BusinessException(ErrorCode.DEPOSIT_PRICE_INVALID_UNIT);
        }
    }

    /**
     * 예치금의 소유자인지 검증합니다.
     */
    public void validateDepositOwner(final Deposit deposit, final Integer userId) {
        if (!deposit.getUser().getId().equals(userId)) {
            throw new BusinessException(ErrorCode.DEPOSIT_ACCESS_DENIED);
        }
    }

    /**
     * 상품 판매자 권한을 검증합니다.
     */
    public void validateSellerAuthority(final Product product, final User user) {
        if (!product.isOwner(user)) {
            throw new BusinessException(ErrorCode.PRODUCT_ACCESS_DENIED);
        }
    }

    /**
     * 최종 거래 가격이 유효한지 검증합니다.
     */
    public void validateFinalPrice(final int finalPrice) {
        if (finalPrice < 100) {
            throw new BusinessException(ErrorCode.FINAL_PRICE_TOO_LOW);
        }
        if (finalPrice % 10 != 0) {
            throw new BusinessException(ErrorCode.FINAL_PRICE_INVALID_UNIT);
        }
    }
}
