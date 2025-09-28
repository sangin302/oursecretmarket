package com.a306.osm.domain.tax.validator;

import com.a306.osm.domain.tax.dto.request.TaxHistoryRequest;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import java.util.Objects;
import org.springframework.stereotype.Component;

@Component
public class TaxValidator {

    public void validateTaxHistoryRequest(TaxHistoryRequest request) {
        if (Objects.nonNull(request.page()) && request.page() < 1) {
            throw new BusinessException(ErrorCode.PAGE_TOO_SMALL);
        }
        if (Objects.nonNull(request.size()) && (request.size() < 1 || request.size() > 100)) {
            throw new BusinessException(ErrorCode.INVALID_PAGE);
        }
        if (Objects.nonNull(request.fromDate()) && Objects.nonNull(request.toDate()) && request.fromDate()
                .isAfter(request.toDate())) {
            throw new BusinessException(ErrorCode.INVALID_DATE_RANGE);
        }
    }
}
