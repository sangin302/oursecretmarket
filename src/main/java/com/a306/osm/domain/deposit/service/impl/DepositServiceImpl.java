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
import com.a306.osm.domain.trade.service.TradeHistoryService;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.domain.user.repository.UserRepository;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class DepositServiceImpl implements DepositService {

    private final DepositRepository depositRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final DepositValidator depositValidator;
    private final DepositMapper depositMapper;
    private final TradeHistoryService tradeHistoryService;

    @Override
    @Transactional
    public DepositCreateResponse createDeposit(final DepositCreateRequest request, final int userId) {
        log.info("예치금 등록 시도 - 사용자: {}, 상품: {}, 금액: {}", userId, request.productId(), request.price());

        // 1. 상품 조회 및 검증
        final Product product = getProductById(request.productId());
        depositValidator.validateProductForDeposit(product);

        // 2. 사용자 조회 및 쌀 잔액 검증
        final User user = getUserById(userId);
        depositValidator.validateUserForDeposit(user, request.price());

        // 3. 중복 예치금 검증
        depositValidator.validateDuplicateDeposit(userId, request.productId().intValue());

        // 4. 가격 유효성 검증
        depositValidator.validateDepositPrice(request.price());

        // 5. 사용자 쌀 차감
        deductUserSsal(user, request.price());

        // 6. 예치금 생성
        final Deposit deposit = Deposit.builder()
                .productId(request.productId().intValue())
                .userId(userId)
                .price(request.price())
                .build();

        final Deposit savedDeposit = depositRepository.save(deposit);

        log.info("예치금 등록 완료 - ID: {}", savedDeposit.getId());
        return depositMapper.toDepositCreateResponse(savedDeposit, user);
    }

    @Override
    @Transactional
    public void cancelDeposit(final Long depositId, final int userId) {
        log.info("예치금 취소 시도 - 예치금: {}, 사용자: {}", depositId, userId);

        // 1. 예치금 조회 및 검증
        final Deposit deposit = getActiveDepositById(depositId);
        depositValidator.validateDepositOwner(deposit, userId);

        // 2. 사용자 쌀 반환
        final User user = getUserById(userId);
        refundUserSsal(user, deposit.getPrice());

        // 3. 예치금 삭제
        depositRepository.delete(deposit);

        log.info("예치금 취소 완료 - ID: {}", depositId);
    }

    @Override
    @Transactional
    public DepositCompleteResponse completeDeposit(final DepositCompleteRequest request, final int userId) {
        log.info("거래 체결 시도 - 예치금: {}, 판매자: {}, 최종가격: {}", request.depositId(), userId, request.finalPrice());

        // 1. 예치금 조회
        final Deposit deposit = getActiveDepositById(request.depositId());

        // 2. 상품 조회 및 판매자 권한 검증
        final Product product = getProductById((long) deposit.getProductId());
        depositValidator.validateSellerAuthority(product, userId);

        // 3. 최종 가격 검증
        depositValidator.validateFinalPrice(request.finalPrice());

        // 4. 구매자, 판매자 정보 조회
        final User buyer = getUserById(deposit.getUserId());
        final User seller = getUserById(userId);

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
        tradeHistoryService.createItemTradeHistories(
                deposit.getProductId(),
                deposit.getUserId(),
                userId,
                request.finalPrice(),
                deposit.getId().intValue()
        );

        log.info("거래 체결 완료 - 예치금: {}", request.depositId());
        return depositMapper.toDepositCompleteResponse(deposit, product, buyer, seller, request.finalPrice());
    }

    private Product getProductById(final Long productId) {
        return productRepository.findByIdAndBoolActiveTrue(productId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));
    }

    private User getUserById(final int userId) {
        return userRepository.findById((long) userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
    }

    private Deposit getActiveDepositById(final Long depositId) {
        return depositRepository.findByIdAndBoolProcessedFalse(depositId)
                .orElseThrow(() -> new BusinessException(ErrorCode.DEPOSIT_NOT_FOUND));
    }

    private void deductUserSsal(final User user, final int amount) {
        // TODO: User 엔티티에 쌀 차감 메서드 추가 필요
        log.info("사용자 {}의 쌀 {}개 차감", user.getId(), amount);
    }

    private void refundUserSsal(final User user, final int amount) {
        // TODO: User 엔티티에 쌀 반환 메서드 추가 필요
        log.info("사용자 {}에게 쌀 {}개 반환", user.getId(), amount);
    }

    private void transferSsalToSeller(final User seller, final int amount) {
        // TODO: User 엔티티에 쌀 지급 메서드 추가 필요
        log.info("판매자 {}에게 쌀 {}개 지급", seller.getId(), amount);
    }

    private void handlePriceDifference(final User buyer, final User seller, final int depositPrice,
                                       final int finalPrice) {
        final int difference = finalPrice - depositPrice;
        if (difference > 0) {
            // 최종 가격이 더 높으면 구매자에게서 추가 차감
            log.info("구매자 {}에게서 추가 쌀 {}개 차감", buyer.getId(), difference);
        } else if (difference < 0) {
            // 최종 가격이 더 낮으면 구매자에게 차액 반환
            log.info("구매자 {}에게 쌀 {}개 반환", buyer.getId(), Math.abs(difference));
        }
    }
}
