package com.a306.osm.domain.tax.service.impl;

import com.a306.osm.domain.tax.dto.request.TaxHistoryRequest;
import com.a306.osm.domain.tax.dto.response.TaxHistoryResponse;
import com.a306.osm.domain.tax.entity.Tax;
import com.a306.osm.domain.tax.mapper.TaxMapper;
import com.a306.osm.domain.tax.repository.TaxRepository;
import com.a306.osm.domain.tax.service.TaxService;
import com.a306.osm.domain.tax.validator.TaxValidator;
import com.a306.osm.domain.user.entity.User;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TaxServiceImpl implements TaxService {

    private static final int MIN_PAGE = 1;
    private static final int DEFAULT_SIZE = 10;

    private final TaxRepository taxRepository;
    private final TaxMapper taxMapper;
    private final TaxValidator taxValidator;

    @Override
    public TaxHistoryResponse getTaxHistory(User user, TaxHistoryRequest request) {
        taxValidator.validateTaxHistoryRequest(request);

        int page = Objects.isNull(request.page()) ? MIN_PAGE : request.page();
        int size = Objects.isNull(request.size()) ? DEFAULT_SIZE : request.size();
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        LocalDateTime fromDateTime = Objects.nonNull(request.fromDate()) ? request.fromDate().atStartOfDay() : null;
        LocalDateTime toDateTime = Objects.nonNull(request.toDate()) ? request.toDate().atTime(LocalTime.MAX) : null;

        Page<Tax> taxPage = taxRepository.findByUserWithFilter(user, fromDateTime, toDateTime, pageable);

        return taxMapper.toTaxHistoryResponse(taxPage, page);
    }
}
