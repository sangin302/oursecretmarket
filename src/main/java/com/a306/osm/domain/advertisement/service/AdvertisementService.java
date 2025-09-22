package com.a306.osm.domain.advertisement.service;

import com.a306.osm.domain.advertisement.dto.response.AdvertisementListResponse;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.global.constants.TradeType;

public interface AdvertisementService {

    /**
     * 광고 상품 조회
     *
     * @param tradeType 상품 타입 (ITME, MANITO)
     * @param user      현재 로그인한 사용자
     * @return 조회된 광고 목록 응답
     */
    AdvertisementListResponse getAdvertisementList(TradeType tradeType, User user);
}
