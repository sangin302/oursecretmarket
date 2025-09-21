package com.a306.osm.domain.advertisement.service.impl;

import com.a306.osm.domain.advertisement.dto.response.AdvertisementListResponse;
import com.a306.osm.domain.advertisement.dto.response.AdvertisementSummary;
import com.a306.osm.domain.advertisement.entity.Advertisement;
import com.a306.osm.domain.advertisement.mapper.AdvertisementMapper;
import com.a306.osm.domain.advertisement.repository.AdvertisementRepository;
import com.a306.osm.domain.advertisement.service.AdvertisementService;
import com.a306.osm.domain.advertisement.validator.AdvertisementValidator;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.global.constants.TradeType;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class AdvertisementServiceImpl implements AdvertisementService {

    private static final String LOG_PREFIX = "[AdvertisementService] ";
    private static final int MAX_ADVERTISEMENT_COUNT = 4;

    private final AdvertisementRepository advertisementRepository;
    private final AdvertisementMapper advertisementMapper;
    private final AdvertisementValidator advertisementValidator;
    private final Random random = new Random();

    @Override
    public AdvertisementListResponse getAdvertisementList(final String type, final User user) {
        log.info("{}광고 목록 조회 시작 - 타입: {}, 사용자 ID: {}", LOG_PREFIX, type, user.getId());

        advertisementValidator.validateProductType(type);

        // type 문자열을 JPA 쿼리용 TradeType enum으로 변환
        TradeType tradeType = TradeType.valueOf(type);
        LocalDateTime now = LocalDateTime.now();
        Integer userSchoolId = user.getSchool().getId();

        log.debug("{}사용자 학교 ID: {}", LOG_PREFIX, userSchoolId);

        List<Advertisement> activeAdvertisements = advertisementRepository
                .findActiveAdvertisementsByProductType(tradeType, now, userSchoolId);

        log.info("{}활성 광고 조회 완료 - 총 {}개", LOG_PREFIX, activeAdvertisements.size());

        List<Advertisement> selectedAdvertisements = selectAdvertisementsWithWeightedRandom(activeAdvertisements);

        log.info("{}가중치 기반 랜덤 선택 완료 - 선택된 광고 {}개", LOG_PREFIX, selectedAdvertisements.size());

        return new AdvertisementListResponse(advertisementMapper.toAdvertisementSummary(selectedAdvertisements));
    }

    /**
     * 가중치 기반 랜덤 선택 알고리즘
     *
     * 알고리즘: Weighted Random Sampling without Replacement
     * 자료구조: ArrayList (동적 크기 조정)
     *
     * 1. 각 광고의 AdTier별 가중치를 누적하여 총 가중치 계산
     * 2. 0부터 총 가중치 범위에서 랜덤값 생성
     * 3. 누적 가중치를 순회하며 랜덤값이 포함되는 구간의 광고 선택
     * 4. 선택된 광고를 제거하고 위 과정을 반복 (최대 4개까지)
     *
     * 시간복잡도: O(n * m) (n: 광고 개수, m: 선택할 개수)
     * 공간복잡도: O(n)
     */
    private List<Advertisement> selectAdvertisementsWithWeightedRandom(final List<Advertisement> advertisements) {
        if (advertisements.isEmpty()) {
            log.info("{}선택할 광고가 없습니다", LOG_PREFIX);
            return Collections.emptyList();
        }

        List<Advertisement> availableAds = new ArrayList<>(advertisements);
        List<Advertisement> selectedAds = new ArrayList<>();
        int selectionCount = Math.min(MAX_ADVERTISEMENT_COUNT, availableAds.size());

        log.debug("{}가중치 랜덤 선택 시작 - 대상 광고: {}개, 선택할 개수: {}개",
                 LOG_PREFIX, availableAds.size(), selectionCount);

        for (int i = 0; i < selectionCount; i++) {
            int totalWeight = availableAds.stream()
                    .mapToInt(ad -> ad.getAdTier().getWeight())
                    .sum();

            int randomValue = random.nextInt(totalWeight);
            int cumulativeWeight = 0;

            for (int j = 0; j < availableAds.size(); j++) {
                Advertisement ad = availableAds.get(j);
                cumulativeWeight += ad.getAdTier().getWeight();

                if (randomValue < cumulativeWeight) {
                    selectedAds.add(ad);
                    availableAds.remove(j);

                    log.debug("{}광고 선택 - ID: {}, 티어: {}, 가중치: {}",
                             LOG_PREFIX, ad.getId(), ad.getAdTier().name(), ad.getAdTier().getWeight());
                    break;
                }
            }
        }

        return selectedAds;
    }
}
