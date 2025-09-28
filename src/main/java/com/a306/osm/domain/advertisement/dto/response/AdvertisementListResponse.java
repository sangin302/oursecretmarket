package com.a306.osm.domain.advertisement.dto.response;

import java.util.List;

public record AdvertisementListResponse(
        List<AdvertisementSummary> advertisements
) {
}
