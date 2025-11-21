package com.a306.osm.domain.trade.service.impl;

import com.a306.osm.domain.trade.dto.request.TradeHistoryRequest;
import com.a306.osm.domain.trade.dto.response.TradeListResponse;
import com.a306.osm.domain.trade.entity.TradeHistory;
import com.a306.osm.domain.trade.mapper.TradeMapper;
import com.a306.osm.domain.trade.repository.TradeHistoryRepository;
import com.a306.osm.domain.trade.service.TradeService;
import com.a306.osm.domain.trade.validator.TradeValidator;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.domain.user.repository.UserRepository;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.constants.TradeType;
import com.a306.osm.global.exception.BusinessException;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class TradeServiceImpl implements TradeService {

    private static final String LOG_PREFIX = "[TradeService]";

    private final TradeHistoryRepository tradeHistoryRepository;
    private final UserRepository userRepository;
    private final TradeMapper tradeMapper;
    private final TradeValidator tradeValidator;

    @Override
    public TradeListResponse getTradeHistories(final Integer userId,
                                               final TradeType tradeType,
                                               final TradeHistoryRequest request) {
        log.info("{} 거래 내역 조회 요청 - userId={}, tradeType={}, page={}, pageSize={}",
                LOG_PREFIX, userId, tradeType, request.page(), request.pageSize());

        LocalDateTime startDateTime = (request.fromDate() != null)
                ? request.fromDate().atStartOfDay() : null;
        LocalDateTime endDateTime = (request.toDate() != null)
                ? request.toDate().atTime(23, 59, 59, 999999999) : null;

        log.debug("{} 필터 파싱 - fromDate={}, toDate={}", LOG_PREFIX, startDateTime, endDateTime);

        Pageable pageable = PageRequest.of(request.page() - 1, request.pageSize());
        log.debug("{} 페이지네이션 설정 - page={}, size={}", LOG_PREFIX, request.page(), request.pageSize());

        Page<TradeHistory> tradeHistoryPage = tradeHistoryRepository.findTrades(
                userId,
                tradeType,
                startDateTime,
                endDateTime,
                pageable
        );

        log.info("{} 거래 내역 조회 완료 - totalElements={}, totalPages={}", LOG_PREFIX,
                tradeHistoryPage.getTotalElements(), tradeHistoryPage.getTotalPages());

        return tradeMapper.toTradeListResponse(tradeHistoryPage);
    }

    @Override
    @Transactional
    public void createTradeHistory(final Integer userId, final String title, final int price,
                                   final TradeType tradeType) {
        log.info("{} 거래 내역 생성 요청 - userId={}, title={}, price={}, tradeType={}",
                LOG_PREFIX, userId, title, price, tradeType);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.warn("{} 사용자를 찾을 수 없음 - userId={}", LOG_PREFIX, userId);
                    return new BusinessException(ErrorCode.USER_NOT_FOUND);
                });

        TradeHistory tradeHistory = TradeHistory.builder()
                .user(user)
                .title(title)
                .price(price)
                .totalSsal(user.getSsal())
                .tradeType(tradeType)
                .build();

        tradeHistoryRepository.save(tradeHistory);
        log.info("{} 거래 내역 생성 완료 - tradeHistoryId={}", LOG_PREFIX, tradeHistory.getId());
    }

    @Override
    @Transactional
    public void createTradeHistories(final Integer buyerId, final Integer sellerId, final String productName,
                                     final int price,
                                     TradeType tradeType) {
        tradeValidator.validateSameUser(buyerId, sellerId);
        createTradeHistory(buyerId, productName, -price, tradeType);
        createTradeHistory(sellerId, productName, price, tradeType);
    }
}
