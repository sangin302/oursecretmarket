package com.a306.osm.domain.manito.validator;

import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ManitoValidator {
    private static final int SEVEN_DAYS = 7;
    private static final String LOG_PREFIX = "[ManitoValidator]";

    public void validateManitoDate(final LocalDate fromDate, final LocalDate toDate) {
        log.info("{} 마니또 날짜 유효성 검사: fromDate={}, toDate={}", LOG_PREFIX, fromDate, toDate);

        if (fromDate.isAfter(toDate)) {
            log.error("{} 유효하지 않은 날짜 범위: INVALID_DATE_RANGE", LOG_PREFIX);
            throw new BusinessException(ErrorCode.INVALID_DATE_RANGE);
        }

        long daysBetween = ChronoUnit.DAYS.between(fromDate, toDate);

        if (daysBetween > SEVEN_DAYS) {
            log.error("{} 마니또 기간 초과: MANITO_PERIOD_EXCEEDED", LOG_PREFIX);
            throw new BusinessException(ErrorCode.MANITO_PERIOD_EXCEEDED);
        }

        log.info("{} 마니또 날짜 유효성 검사: 오류 없음", LOG_PREFIX);
    }

    public void validateManitoIsEditable(final Product manito) {
        if (!Objects.isNull(manito.getToDate()) && manito.getToDate().isBefore(LocalDate.now())) {
            log.error("{} 종료된 마니또 수정 시도: MANITO_ALREADY_ENDED", LOG_PREFIX);
            throw new BusinessException(ErrorCode.MANITO_ALREADY_ENDED);
        }
    }
}
