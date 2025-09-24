package com.a306.osm.domain.manito.validator;

import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ManitoValidator {
    private static final int SEVEN_DAYS = 7;

    public void validateManitoDate(final LocalDate fromDate, final LocalDate toDate) {
        log.info("마니또 날짜 유효성 검사: fromDate={}, toDate={}", fromDate, toDate);

        if (fromDate.isAfter(toDate)) {
            log.error("유효하지 않은 날짜 범위: INVALID_DATE_RANGE");
            throw new BusinessException(ErrorCode.INVALID_DATE_RANGE);
        }

        long daysBetween = ChronoUnit.DAYS.between(fromDate, toDate);

        if (daysBetween > SEVEN_DAYS) {
            log.error("마니또 기간 초과: MANITO_PERIOD_EXCEEDED");
            throw new BusinessException(ErrorCode.MANITO_PERIOD_EXCEEDED);
        }

        log.info("마니또 날짜 유효성 검사: 오류 없음");
    }
}
