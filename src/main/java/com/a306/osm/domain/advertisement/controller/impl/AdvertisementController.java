package com.a306.osm.domain.advertisement.controller.impl;

import com.a306.osm.domain.advertisement.controller.AdvertisementApi;
import com.a306.osm.domain.advertisement.dto.response.AdvertisementListResponse;
import com.a306.osm.domain.advertisement.service.AdvertisementService;
import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.global.constants.SuccessCode;
import com.a306.osm.global.constants.TradeType;
import com.a306.osm.global.dto.response.ApiResponseFactory;
import com.a306.osm.global.dto.response.BaseResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/advertisements")
@RequiredArgsConstructor
@Slf4j
public class AdvertisementController implements AdvertisementApi {

    private static final String LOG_PREFIX = "[AdvertisementController] ";

    private final AdvertisementService advertisementService;

    @GetMapping("/products/{type}")
    @Override
    public ResponseEntity<? extends BaseResponse> getAdvertisementList(
            @PathVariable final String type,
            @AuthenticationPrincipal final CustomUserDetails userDetails) {

        log.info("{}광고 목록 조회 요청 - 타입: {}, 사용자 ID: {}",
                LOG_PREFIX, type, userDetails.getUser().getId());

        TradeType tradeType = TradeType.valueOf(type.toUpperCase());
        AdvertisementListResponse response = advertisementService.getAdvertisementList(tradeType,
                userDetails.getUser());

        log.info("{}광고 목록 조회 응답 - 광고 개수: {}",
                LOG_PREFIX, response.advertisements().size());

        return ApiResponseFactory.success(SuccessCode.ADVERTISEMENT_PRODUCT_LIST_SUCCESS, response);
    }
}
