package com.a306.osm.domain.trade.validator;

import com.a306.osm.domain.trade.entity.TradeHistory;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import org.springframework.stereotype.Component;

@Component
public class TradeHistoryValidator {

    public void validateTradeHistoryAccess(int tradeHistoryUserId, int requesterId) {
        if (tradeHistoryUserId != requesterId) {
            throw new BusinessException(ErrorCode.TRADE_HISTORY_ACCESS_DENIED);
        }
    }

    public void validateDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new BusinessException(ErrorCode.INVALID_DATE_RANGE);
        }
    }

    public LocalDateTime parseDate(String dateString) {
        if (dateString == null || dateString.trim().isEmpty()) {
            return null;
        }

        try {
            LocalDate date = LocalDate.parse(dateString, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            return date.atStartOfDay();
        } catch (DateTimeParseException e) {
            throw new BusinessException(ErrorCode.INVALID_DATE_FORMAT);
        }
    }

    public LocalDateTime parseEndDate(String dateString) {
        if (dateString == null || dateString.trim().isEmpty()) {
            return null;
        }

        try {
            LocalDate date = LocalDate.parse(dateString, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            return date.atTime(23, 59, 59);
        } catch (DateTimeParseException e) {
            throw new BusinessException(ErrorCode.INVALID_DATE_FORMAT);
        }
    }

    public void validatePeriod(String period) {
        if (period != null && !period.matches("^(day|week|month|year)$")) {
            throw new BusinessException(ErrorCode.INVALID_PERIOD_FORMAT);
        }
    }

    public void validateTradeHistoryOwnership(TradeHistory tradeHistory, int userId) {
        if (!tradeHistory.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.TRADE_HISTORY_ACCESS_DENIED);
        }
    }

    public void validatePrice(int price) {
        if (price == 0) {
            throw new BusinessException(ErrorCode.INVALID_TRADE_PRICE);
        }
    }
}