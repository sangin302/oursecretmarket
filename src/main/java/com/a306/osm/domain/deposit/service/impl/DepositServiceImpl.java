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
import com.a306.osm.domain.notification.service.NotificationService;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.product.repository.ProductRepository;
import com.a306.osm.domain.trade.service.TradeService;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.domain.user.repository.UserRepository;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.constants.TradeType;
import com.a306.osm.global.exception.BusinessException;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class DepositServiceImpl implements DepositService {

    private static final String LOG_PREFIX = "[DepositService] ";

    private final DepositRepository depositRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final DepositValidator depositValidator;
    private final DepositMapper depositMapper;
    private final TradeService tradeService;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public DepositCreateResponse createDeposit(final DepositCreateRequest request, final Integer userId) {
        // 1. 상품 조회 및 검증
        final Product product = getProductById(request.productId());
        depositValidator.validateProductForDeposit(product);

        // 2. 본인 상품 검증
        depositValidator.validateNotSelfProduct(product, userId);

        // 3. 사용자 조회
        final User user = getUserById(userId);
        log.info("{} 예치금 등록 시도 - 사용자: {}, 상품: {}, 금액: {}",
                LOG_PREFIX, user.getId(), product.getId(), request.price());

        // 4. 중복 예치금 검증
        depositValidator.validateDuplicateDeposit(userId, request.productId());

        // 5. 가격 유효성 검증
        depositValidator.validateDepositPrice(request.price());

        if (Objects.equals(product.getType(), TradeType.ITEM)) {
            // ITEM: 사용자 쌀 잔액 검증 및 차감
            depositValidator.validateUserForDeposit(user, request.price());
            // 6. 사용자 쌀 차감
            deductUserSsal(user, request.price());
        } else if (Objects.equals(product.getType(), TradeType.MANITO)) {
            // MANITO: 사용자가 차단되었는지만 검증. 쌀은 차감하지 않음.
            if (user.isBoolBlocked()) {
                log.warn("{} 차단된 사용자입니다. - 사용자 ID: {}", LOG_PREFIX, user.getId());
                throw new BusinessException(ErrorCode.USER_BLOCKED);
            }
        }

        // 7. 예치금 생성
        final Deposit deposit = Deposit.builder()
                .product(product)
                .user(user)
                .price(request.price())
                .build();

        final Deposit savedDeposit = depositRepository.save(deposit);

        log.info("{} 예치금 등록 완료 - ID: {}", LOG_PREFIX, savedDeposit.getId());

        // 8. 예치금 등록 알림 발송 (판매자에게)
        if (!Objects.equals(user.getId(), product.getUser().getId())) {
            String notificationTitle = String.format("%s님이 '%s'에 예치금을 등록하였습니다.",
                user.getNickname(), product.getName());
            try {
                notificationService.createTradeNotification(user, product.getUser(), product, notificationTitle);
                log.info("{} 예치금 등록 알림 발송 완료 - 판매자: {}", LOG_PREFIX, product.getUser().getId());
            } catch (Exception e) {
                log.error("{} 예치금 등록 알림 발송 실패 - 판매자: {}, error: {}",
                    LOG_PREFIX, product.getUser().getId(), e.getMessage());
                // 알림 발송 실패해도 예치금 등록은 성공으로 처리
            }
        }

        return depositMapper.toDepositCreateResponse(savedDeposit, user);
    }

    @Override
    @Transactional
    public void cancelDeposit(final Integer depositId, final Integer userId) {
        log.info("{} 예치금 취소 시도 - 예치금: {}, 사용자: {}", LOG_PREFIX, depositId, userId);

        // 1. 예치금 조회 및 검증
        final Deposit deposit = getActiveDepositById(depositId);
        depositValidator.validateDepositOwner(deposit, userId);

        if (Objects.equals(deposit.getProduct().getType(), TradeType.ITEM)) {
            // 2. 사용자 쌀 반환
            final User user = getUserById(userId);
            refundUserSsal(user, deposit.getPrice());
        }
        // MANITO의 경우 쌀이 차감되지 않았으므로 반환 로직 없음

        // 3. 예치금 삭제
        depositRepository.delete(deposit);

        log.info("{} 예치금 취소 완료 - ID: {}", LOG_PREFIX, depositId);
    }

    @Override
    @Transactional
    public DepositCompleteResponse completeDeposit(final DepositCompleteRequest request, final User seller) {
        log.info("{} 거래 체결 시도 - 예치금: {}, 판매자: {}",
                LOG_PREFIX, request.depositId(), seller.getId());

        // 1. 예치금 조회
        final Deposit deposit = getActiveDepositById(request.depositId());

        // 2. 상품 조회 및 판매자 권한 검증
        final Product product = getProductById(deposit.getProduct().getId());
        depositValidator.validateSellerAuthority(product, seller);

        // 3. 구매자 정보 조회
        final User buyer = getUserById(deposit.getUser().getId());

        if (Objects.equals(product.getType(), TradeType.ITEM)) {
            // 4. 판매자에게 쌀 지급
            transferSsalToSeller(seller, deposit.getPrice());
        } else if (Objects.equals(product.getType(), TradeType.MANITO)) {
            // 4. MANITO: 판매자가 구매자에게 쌀 지급
            transferSsalFromSellerToBuyer(seller, buyer, deposit.getPrice());
        }

        // 5. 예치금 처리 완료 표시
        deposit.processDeposit();
        depositRepository.save(deposit);

        // 6. 상품 판매 완료 처리
        if (Objects.equals(product.getType(), TradeType.ITEM)) {
            product.markAsSold();
            productRepository.save(product);
        }

        // 7. 거래 내역 생성
        tradeService.createTradeHistories(buyer.getId(), seller.getId(), product.getName(), deposit.getPrice(),
                product.getType());

        // 8. 거래 체결 알림 발송 (구매자에게)
        String notificationTitle = String.format("'%s' 거래가 체결되었습니다.", product.getName());
        try {
            notificationService.createTradeNotification(seller, buyer, product, notificationTitle);
            log.info("{} 거래 체결 알림 발송 완료 - 구매자: {}", LOG_PREFIX, buyer.getId());
        } catch (Exception e) {
            log.error("{} 거래 체결 알림 발송 실패 - 구매자: {}, error: {}", LOG_PREFIX, buyer.getId(), e.getMessage());
        }

        // 9. 나머지 예치금들 자동 반환
        if (Objects.equals(product.getType(), TradeType.ITEM)) {
            refundRemainingDeposits(product.getId(), deposit.getId());
        }

        log.info("{} 거래 체결 완료 - 예치금: {}", LOG_PREFIX, request.depositId());
        return depositMapper.toDepositCompleteResponse(deposit, product, buyer, seller, deposit.getPrice());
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
        log.info("{} 사용자 {}의 쌀 {}개 차감 시작 - 현재 보유: {}", LOG_PREFIX, user.getId(), amount, user.getSsal());
        user.deductSsal(amount);
        userRepository.save(user);
        log.info("{} 사용자 {}의 쌀 {}개 차감 완료 - 잔여: {}", LOG_PREFIX, user.getId(), amount, user.getSsal());
    }

    private void refundUserSsal(final User user, final int amount) {
        log.info("{} 사용자 {}에게 쌀 {}개 반환 시작 - 현재 보유: {}", LOG_PREFIX, user.getId(), amount, user.getSsal());
        user.addSsal(amount);
        userRepository.save(user);
        log.info("{} 사용자 {}에게 쌀 {}개 반환 완료 - 현재 보유: {}", LOG_PREFIX, user.getId(), amount, user.getSsal());
    }

    private void transferSsalToSeller(final User seller, final int amount) {
        log.info("{} 판매자 {}에게 쌀 {}개 지급 시작 - 현재 보유: {}", LOG_PREFIX, seller.getId(), amount, seller.getSsal());
        seller.addSsal(amount);
        seller.updateAccumulatedSsal(amount);
        userRepository.save(seller);
        log.info("{} 판매자 {}에게 쌀 {}개 지급 완료 - 현재 보유: {}, 누적: {}",
                LOG_PREFIX, seller.getId(), amount, seller.getSsal(), seller.getAccumulatedSsal());
    }

    private void transferSsalFromSellerToBuyer(final User seller, final User buyer, final int amount) {
        log.info("{} 판매자 {}에서 구매자 {}에게 쌀 {}개 이전 시작 - 판매자 보유: {}, 구매자 보유: {}",
                LOG_PREFIX, seller.getId(), buyer.getId(), amount, seller.getSsal(), buyer.getSsal());

        // 판매자 쌀 잔액 검증
        if (seller.getSsal() < amount) {
            log.warn("{} 판매자의 쌀이 부족합니다. - 판매자 ID: {}, 보유 쌀: {}, 필요 쌀: {}",
                    LOG_PREFIX, seller.getId(), seller.getSsal(), amount);
            throw new BusinessException(ErrorCode.INSUFFICIENT_SSAL);
        }

        seller.deductSsal(amount);
        buyer.addSsal(amount);

        userRepository.save(seller);
        userRepository.save(buyer);

        log.info("{} 판매자 {}에서 구매자 {}에게 쌀 {}개 이전 완료 - 판매자 잔여: {}, 구매자 잔여: {}",
                LOG_PREFIX, seller.getId(), buyer.getId(), amount, seller.getSsal(), buyer.getSsal());
    }

    private void refundRemainingDeposits(final Integer productId, final Integer completedDepositId) {
        final List<Deposit> remainingDeposits = depositRepository.findRemainingDepositsByProductId(productId,
                completedDepositId);

        if (remainingDeposits.isEmpty()) {
            log.info("{} 상품 {}에 대한 나머지 예치금 없음", LOG_PREFIX, productId);
            return;
        }

        log.info("{} 상품 {}에 대한 나머지 예치금 {}개 자동 반환 시작", LOG_PREFIX, productId, remainingDeposits.size());

        for (final Deposit deposit : remainingDeposits) {
            final User depositUser = getUserById(deposit.getUser().getId());

            // 예치금 반환
            refundUserSsal(depositUser, deposit.getPrice());

            // 예치금 처리 완료 표시
            deposit.processDeposit();
            depositRepository.save(deposit);

            log.info("{} 예치금 자동 반환 완료 - 예치금 ID: {}, 사용자: {}, 금액: {}",
                    LOG_PREFIX, deposit.getId(), depositUser.getId(), deposit.getPrice());
        }

        log.info("{} 상품 {}에 대한 모든 나머지 예치금 반환 완료", LOG_PREFIX, productId);
    }
}
