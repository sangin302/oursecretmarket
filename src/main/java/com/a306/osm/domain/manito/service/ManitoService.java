package com.a306.osm.domain.manito.service;

import com.a306.osm.domain.manito.dto.request.ManitoCreateRequest;
import com.a306.osm.domain.manito.dto.request.ManitoUpdateRequest;
import com.a306.osm.domain.manito.dto.response.ManitoCreateResponse;
import com.a306.osm.domain.product.dto.response.ProductDetailResponse;

public interface ManitoService {

    public ManitoCreateResponse createManito(final ManitoCreateRequest request, final Integer userId);

    public ProductDetailResponse updateManito(final Integer productId, final ManitoUpdateRequest request,
                                              final Integer userId);
}
