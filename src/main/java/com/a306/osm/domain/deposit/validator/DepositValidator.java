package com.a306.osm.domain.deposit.validator;

import com.a306.osm.domain.deposit.entity.Deposit;
import com.a306.osm.domain.deposit.repository.DepositRepository;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DepositValidator {

    private static final String LOG_PREFIX = "[DepositValidator] ";
    private final DepositRepository depositRepository;

    /**
     * 상품이 예치금 등록 가능한 상태인지 검증합니다.
     */
    public void validateProductForDeposit(final Product product) {
        log.info("{} 상품 예치금 등록 가능 상태 검증 시작 - 상품 ID: {}", LOG_PREFIX, product.getId());
        if (product.isBoolSold()) {
            log.warn("{} 상품이 이미 판매되었습니다. - 상품 ID: {}", LOG_PREFIX, product.getId());
            throw new BusinessException(ErrorCode.PRODUCT_ALREADY_SOLD);
        }
        if (!product.isBoolActive()) {
            log.warn("{} 상품이 활성화 상태가 아닙니다. - 상품 ID: {}", LOG_PREFIX, product.getId());
            throw new BusinessException(ErrorCode.PRODUCT_NOT_ACTIVE);
        }
        log.info("{} 상품 예치금 등록 가능 상태 검증 완료 - 상품 ID: {}", LOG_PREFIX, product.getId());
    }

    /**
     * 사용자가 예치금을 등록할 수 있는 상태인지 검증합니다.
     */
    public void validateUserForDeposit(final User user, final int price) {
        log.info("{} 사용자 예치금 등록 가능 상태 검증 시작 - 사용자 ID: {}, 가격: {}", LOG_PREFIX, user.getId(), price);
        if (user.getSsal() < price) {
            log.warn("{} 사용자의 쌀이 부족합니다. - 사용자 ID: {}, 보유 쌀: {}, 필요 쌀: {}", LOG_PREFIX, user.getId(), user.getSsal(), price);
            throw new BusinessException(ErrorCode.INSUFFICIENT_SSAL);
        }
        if (user.isBoolBlocked()) {
            log.warn("{} 차단된 사용자입니다. - 사용자 ID: {}", LOG_PREFIX, user.getId());
            throw new BusinessException(ErrorCode.USER_BLOCKED);
        }
        log.info("{} 사용자 예치금 등록 가능 상태 검증 완료 - 사용자 ID: {}", LOG_PREFIX, user.getId());
    }

    /**
     * 동일 사용자가 같은 상품에 이미 예치금을 등록했는지 검증합니다.
     */
    public void validateDuplicateDeposit(final Integer userId, final Integer productId) {
        log.info("{} 중복 예치금 검증 시작 - 사용자 ID: {}, 상품 ID: {}", LOG_PREFIX, userId, productId);
        if (depositRepository.existsByUser_IdAndProduct_IdAndBoolProcessedFalse(userId, productId)) {
            log.warn("{} 이미 예치금을 등록한 상품입니다. - 사용자 ID: {}, 상품 ID: {}", LOG_PREFIX, userId, productId);
            throw new BusinessException(ErrorCode.DEPOSIT_ALREADY_EXISTS);
        }
        log.info("{} 중복 예치금 검증 완료 - 사용자 ID: {}, 상품 ID: {}", LOG_PREFIX, userId, productId);
    }

    /**
     * 예치금 가격이 유효한지 검증합니다 (100원 이상, 10원 단위).
     */
    public void validateDepositPrice(final int price) {
        log.info("{} 예치금 가격 유효성 검증 시작 - 가격: {}", LOG_PREFIX, price);
        if (price < 100) {
            log.warn("{} 예치금 가격이 너무 낮습니다. - 가격: {}", LOG_PREFIX, price);
            throw new BusinessException(ErrorCode.DEPOSIT_PRICE_TOO_LOW);
        }
        if (price % 10 != 0) {
            log.warn("{} 예치금 가격 단위가 유효하지 않습니다. - 가격: {}", LOG_PREFIX, price);
            throw new BusinessException(ErrorCode.DEPOSIT_PRICE_INVALID_UNIT);
        }
        log.info("{} 예치금 가격 유효성 검증 완료 - 가격: {}", LOG_PREFIX, price);
    }

    /**
     * 예치금의 소유자인지 검증합니다.
     */
    public void validateDepositOwner(final Deposit deposit, final Integer userId) {
        log.info("{} 예치금 소유자 검증 시작 - 예치금 ID: {}, 사용자 ID: {}", LOG_PREFIX, deposit.getId(), userId);
        if (!deposit.getUser().getId().equals(userId)) {
            log.warn("{} 예치금에 대한 접근 권한이 없습니다. - 예치금 ID: {}, 사용자 ID: {}", LOG_PREFIX, deposit.getId(), userId);
            throw new BusinessException(ErrorCode.DEPOSIT_ACCESS_DENIED);
        }
        log.info("{} 예치금 소유자 검증 완료 - 예치금 ID: {}, 사용자 ID: {}", LOG_PREFIX, deposit.getId(), userId);
    }

    /**
     * 상품 판매자 권한을 검증합니다.
     */
    public void validateSellerAuthority(final Product product, final User user) {
        log.info("{} 상품 판매자 권한 검증 시작 - 상품 ID: {}, 사용자 ID: {}", LOG_PREFIX, product.getId(), user.getId());
        if (!product.isOwner(user)) {
            log.warn("{} 상품에 대한 접근 권한이 없습니다. - 상품 ID: {}, 사용자 ID: {}", LOG_PREFIX, product.getId(), user.getId());
            throw new BusinessException(ErrorCode.PRODUCT_ACCESS_DENIED);
        }
        log.info("{} 상품 판매자 권한 검증 완료 - 상품 ID: {}, 사용자 ID: {}", LOG_PREFIX, product.getId(), user.getId());
    }

    /**
     * 최종 거래 가격이 유효한지 검증합니다.
     */
    public void validateFinalPrice(final int finalPrice) {
        log.info("{} 최종 거래 가격 유효성 검증 시작 - 가격: {}", LOG_PREFIX, finalPrice);
        if (finalPrice < 100) {
            log.warn("{} 최종 거래 가격이 너무 낮습니다. - 가격: {}", LOG_PREFIX, finalPrice);
            throw new BusinessException(ErrorCode.FINAL_PRICE_TOO_LOW);
        }
        if (finalPrice % 10 != 0) {
            log.warn("{} 최종 거래 가격 단위가 유효하지 않습니다. - 가격: {}", LOG_PREFIX, finalPrice);
            throw new BusinessException(ErrorCode.FINAL_PRICE_INVALID_UNIT);
        }
        log.info("{} 최종 거래 가격 유효성 검증 완료 - 가격: {}", LOG_PREFIX, finalPrice);
    }
}
