package com.a306.osm.domain.manito.service;

import com.a306.osm.domain.manito.dto.request.ManitoCreateRequest;
import com.a306.osm.domain.manito.dto.response.ManitoCreateResponse;

public interface ManitoService {

    public ManitoCreateResponse createManito(final ManitoCreateRequest request, final Integer userId);
}
