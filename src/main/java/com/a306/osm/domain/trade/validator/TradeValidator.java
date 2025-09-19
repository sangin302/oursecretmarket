package com.a306.osm.domain.trade.validator;

import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class TradeValidator {

    private static final String LOG_PREFIX = "[TradeValidator]";

    public LocalDateTime parseDateTime(final String dateTimeStr) {
        log.debug("{} 날짜 문자열 파싱 시작: input='{}'", LOG_PREFIX, dateTimeStr);
        if (Objects.isNull(dateTimeStr) || dateTimeStr.isBlank()) {
            log.debug("{} 입력이 비어있어 null 반환", LOG_PREFIX);
            return null;
        }

        try {
            final LocalDateTime parsed = LocalDateTime.parse(dateTimeStr);
            log.debug("{} 날짜 문자열 파싱 성공: parsed={}", LOG_PREFIX, parsed);
            return parsed;
        } catch (DateTimeParseException e) {
            log.warn("{} 날짜 문자열 파싱 실패: input='{}'", LOG_PREFIX, dateTimeStr);
            throw new BusinessException(
                    ErrorCode.INVALID_INPUT_VALUE,
                    "날짜 형식이 올바르지 않습니다: " + dateTimeStr
            );
        }
    }
}
