package com.a306.osm.domain.tax.service;

import com.a306.osm.domain.tax.dto.request.TaxHistoryRequest;
import com.a306.osm.domain.tax.dto.response.TaxHistoryResponse;
import com.a306.osm.domain.user.entity.User;

public interface TaxService {
    TaxHistoryResponse getTaxHistory(User user, TaxHistoryRequest request);
}
