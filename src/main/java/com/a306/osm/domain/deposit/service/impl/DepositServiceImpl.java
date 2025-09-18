package com.a306.osm.domain.deposit.service.impl;

import com.a306.osm.domain.deposit.dto.request.DepositCompleteRequest;
import com.a306.osm.domain.deposit.dto.request.DepositCreateRequest;
import com.a306.osm.domain.deposit.dto.response.DepositCompleteResponse;
import com.a306.osm.domain.deposit.dto.response.DepositCreateResponse;
import com.a306.osm.domain.deposit.entity.Deposit;
import com.a306.osm.domain.deposit.mapper.DepositMapper;
import com.a306.osm.domain.deposit.repository.DepositRepository;
import com.a306.osm.domain.deposit.service.DepositService;
import com.a306.osm.domain.deposit.validator.DepositValidator;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.product.repository.ProductRepository;
import com.a306.osm.domain.trade.service.TradeService;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.domain.user.repository.UserRepository;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class DepositServiceImpl implements DepositService {

    private static final String DEPOSIT_PREFIX = "[DepositService] ";

    private final DepositRepository depositRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final DepositValidator depositValidator;
    private final DepositMapper depositMapper;
    private final TradeService tradeService;

    @Override
    @Transactional
    public DepositCreateResponse createDeposit(final DepositCreateRequest request, final Integer userId) {
        // 1. 상품 조회 및 검증
        final Product product = getProductById(request.productId());
        depositValidator.validateProductForDeposit(product);

        // 2. 사용자 조회 및 쌀 잔액 검증
        final User user = getUserById(userId);
        log.info("{} 예치금 등록 시도 - 사용자: {}, 상품: {}, 금액: {}",
                DEPOSIT_PREFIX, user.getId(), product.getId(), request.price());
        depositValidator.validateUserForDeposit(user, request.price());

        // 3. 중복 예치금 검증
        depositValidator.validateDuplicateDeposit(userId, request.productId());

        // 4. 가격 유효성 검증
        depositValidator.validateDepositPrice(request.price());

        // 5. 사용자 쌀 차감
        deductUserSsal(user, request.price());

        // 6. 예치금 생성
        final Deposit deposit = Deposit.builder()
                .product(product)
                .user(user)
                .price(request.price())
                .build();

        final Deposit savedDeposit = depositRepository.save(deposit);

        log.info("{} 예치금 등록 완료 - ID: {}", DEPOSIT_PREFIX, savedDeposit.getId());
        return depositMapper.toDepositCreateResponse(savedDeposit, user);
    }

    @Override
    @Transactional
    public void cancelDeposit(final Integer depositId, final Integer userId) {
        log.info("{} 예치금 취소 시도 - 예치금: {}, 사용자: {}", DEPOSIT_PREFIX, depositId, userId);

        // 1. 예치금 조회 및 검증
        final Deposit deposit = getActiveDepositById(depositId);
        depositValidator.validateDepositOwner(deposit, userId);

        // 2. 사용자 쌀 반환
        final User user = getUserById(userId);
        refundUserSsal(user, deposit.getPrice());

        // 3. 예치금 삭제
        depositRepository.delete(deposit);

        log.info("{} 예치금 취소 완료 - ID: {}", DEPOSIT_PREFIX, depositId);
    }

    @Override
    @Transactional
    public DepositCompleteResponse completeDeposit(final DepositCompleteRequest request, final User seller) {
        log.info("{} 거래 체결 시도 - 예치금: {}, 판매자: {}, 최종가격: {}",
                DEPOSIT_PREFIX, request.depositId(), seller.getId(), request.finalPrice());

        // 1. 예치금 조회
        final Deposit deposit = getActiveDepositById(request.depositId());

        // 2. 상품 조회 및 판매자 권한 검증
        final Product product = getProductById(deposit.getProduct().getId());
        depositValidator.validateSellerAuthority(product, seller);

        // 3. 최종 가격 검증
        depositValidator.validateFinalPrice(request.finalPrice());

        // 4. 구매자  정보 조회
        final User buyer = getUserById(deposit.getUser().getId());

        // 5. 가격 차액 처리
        handlePriceDifference(buyer, seller, deposit.getPrice(), request.finalPrice());

        // 6. 판매자에게 쌀 지급
        transferSsalToSeller(seller, request.finalPrice());

        // 7. 예치금 처리 완료 표시
        deposit.processDeposit();
        depositRepository.save(deposit);

        // 8. 상품 판매 완료 처리
        product.markAsSold();
        productRepository.save(product);

        // 9. 거래 내역 생성
        tradeService.createItemTradeHistories(
                buyer.getId(),
                seller.getId(),
                request.finalPrice()
        );

        // 10. 나머지 예치금들 자동 반환
        refundRemainingDeposits(product.getId(), deposit.getId());

        log.info("{} 거래 체결 완료 - 예치금: {}", DEPOSIT_PREFIX, request.depositId());
        return depositMapper.toDepositCompleteResponse(deposit, product, buyer, seller, request.finalPrice());
    }

    private Product getProductById(final Integer productId) {
        return productRepository.findByIdAndBoolActiveTrue(productId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));
    }

    private User getUserById(final Integer userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
    }

    private Deposit getActiveDepositById(final Integer depositId) {
        return depositRepository.findByIdAndBoolProcessedFalse(depositId)
                .orElseThrow(() -> new BusinessException(ErrorCode.DEPOSIT_NOT_FOUND));
    }

    private void deductUserSsal(final User user, final int amount) {
        log.info("{} 사용자 {}의 쌀 {}개 차감 시작 - 현재 보유: {}", DEPOSIT_PREFIX, user.getId(), amount, user.getSsal());
        user.deductSsal(amount);
        userRepository.save(user);
        log.info("{} 사용자 {}의 쌀 {}개 차감 완료 - 잔여: {}", DEPOSIT_PREFIX, user.getId(), amount, user.getSsal());
    }

    private void refundUserSsal(final User user, final int amount) {
        log.info("{} 사용자 {}에게 쌀 {}개 반환 시작 - 현재 보유: {}", DEPOSIT_PREFIX, user.getId(), amount, user.getSsal());
        user.addSsal(amount);
        userRepository.save(user);
        log.info("{} 사용자 {}에게 쌀 {}개 반환 완료 - 현재 보유: {}", DEPOSIT_PREFIX, user.getId(), amount, user.getSsal());
    }

    private void transferSsalToSeller(final User seller, final int amount) {
        log.info("{} 판매자 {}에게 쌀 {}개 지급 시작 - 현재 보유: {}", DEPOSIT_PREFIX, seller.getId(), amount, seller.getSsal());
        seller.addSsal(amount);
        seller.updateAccumulatedSsal(amount);
        userRepository.save(seller);
        log.info("{} 판매자 {}에게 쌀 {}개 지급 완료 - 현재 보유: {}, 누적: {}",
                DEPOSIT_PREFIX, seller.getId(), amount, seller.getSsal(), seller.getAccumulatedSsal());
    }

    /**
     * 기능: User 엔티티의 쌀(ssal) 잔액이 변경되는 경우에 대한 처리
     * <p>
     * 시나리오 1. difference > 0 (최종 가격이 더 높음) => userRepository.save(buyer) 호출 o 2. difference < 0 (최종 가격이 더 낮음) =>
     * userRepository.save(buyer) 호출 o 3. difference = 0 (가격이 동일함) => userRepository.save(buyer) 호출 x - 가격이 똑같으면, 예치금
     * 처리하면서 기존에 소비된 user의 ssal값을 갱신 안해줘도 되기 때문
     *
     * @param buyer
     * @param seller
     * @param depositPrice
     * @param finalPrice
     */
    private void handlePriceDifference(final User buyer, final User seller, final int depositPrice,
                                       final int finalPrice) {
        final int difference = Integer.compare(finalPrice, depositPrice);
        if (difference > 0) {
            // 최종 가격이 더 높으면 구매자에게서 추가 차감
            log.info("{} 가격 차액 처리 - 구매자 {}에게서 추가 쌀 {}개 차감", DEPOSIT_PREFIX, buyer.getId(), difference);
            buyer.deductSsal(difference);
            userRepository.save(buyer);
        } else if (difference < 0) {
            // 최종 가격이 더 낮으면 구매자에게 차액 반환
            final int refundAmount = Math.abs(difference);
            log.info("{} 가격 차액 처리 - 구매자 {}에게 쌀 {}개 반환", DEPOSIT_PREFIX, buyer.getId(), refundAmount);
            buyer.addSsal(refundAmount);
            userRepository.save(buyer);
        }
        // difference == 0인 경우는 처리할 것이 없음
    }

    private void refundRemainingDeposits(final Integer productId, final Integer completedDepositId) {
        final List<Deposit> remainingDeposits = depositRepository.findRemainingDepositsByProductId(productId,
                completedDepositId);

        if (remainingDeposits.isEmpty()) {
            log.info("{} 상품 {}에 대한 나머지 예치금 없음", DEPOSIT_PREFIX, productId);
            return;
        }

        log.info("{} 상품 {}에 대한 나머지 예치금 {}개 자동 반환 시작", DEPOSIT_PREFIX, productId, remainingDeposits.size());

        for (final Deposit deposit : remainingDeposits) {
            final User depositUser = getUserById(deposit.getUser().getId());

            // 예치금 반환
            refundUserSsal(depositUser, deposit.getPrice());

            // 예치금 처리 완료 표시
            deposit.processDeposit();
            depositRepository.save(deposit);

            log.info("{} 예치금 자동 반환 완료 - 예치금 ID: {}, 사용자: {}, 금액: {}",
                    DEPOSIT_PREFIX, deposit.getId(), depositUser.getId(), deposit.getPrice());
        }

        log.info("{} 상품 {}에 대한 모든 나머지 예치금 반환 완료", DEPOSIT_PREFIX, productId);
    }
}
