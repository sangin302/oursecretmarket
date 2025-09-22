package com.a306.osm.domain.advertisement.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;

import com.a306.osm.domain.advertisement.dto.response.AdvertisementListResponse;
import com.a306.osm.domain.advertisement.dto.response.AdvertisementSummary;
import com.a306.osm.domain.advertisement.entity.Advertisement;
import com.a306.osm.domain.advertisement.mapper.AdvertisementMapper;
import com.a306.osm.domain.advertisement.repository.AdvertisementRepository;
import com.a306.osm.domain.advertisement.validator.AdvertisementValidator;
import com.a306.osm.domain.school.entity.School;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.global.constants.AdTier;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.constants.TradeType;
import com.a306.osm.global.exception.BusinessException;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AdvertisementServiceImplTest {

    @Mock
    private AdvertisementRepository advertisementRepository;

    @Mock
    private AdvertisementMapper advertisementMapper;

    @Mock
    private AdvertisementValidator advertisementValidator;

    @InjectMocks
    private AdvertisementServiceImpl advertisementService;

    @Test
    void 광고_목록_조회_성공() {
        // given
        TradeType tradeType = TradeType.ITEM;
        User user = createMockUser();
        List<Advertisement> mockAds = List.of(createMockAdvertisement());
        List<AdvertisementSummary> mockSummaries = List.of(mock(AdvertisementSummary.class));

        doNothing().when(advertisementValidator).validateProductType(tradeType);
        given(advertisementRepository.findActiveAdvertisementsByProductType(
                eq(tradeType), any(LocalDateTime.class), eq(1)))
                .willReturn(mockAds);
        given(advertisementMapper.toAdvertisementSummary(mockAds))
                .willReturn(mockSummaries);

        // when
        AdvertisementListResponse response = advertisementService.getAdvertisementList(tradeType, user);

        // then
        assertThat(response.advertisements()).hasSize(1);
    }

    @Test
    void 유효하지_않은_타입으로_예외_발생() {
        // given
        TradeType invalidType = TradeType.QUIZ; // Not a valid advertisement type
        doThrow(new BusinessException(ErrorCode.ADVERTISEMENT_TYPE_INVALID))
                .when(advertisementValidator).validateProductType(invalidType);

        // when & then
        assertThatThrownBy(() -> advertisementService.getAdvertisementList(invalidType, mock(User.class)))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void 빈_광고_목록_처리() {
        // given
        TradeType tradeType = TradeType.ITEM;
        doNothing().when(advertisementValidator).validateProductType(tradeType);
        given(advertisementRepository.findActiveAdvertisementsByProductType(
                eq(tradeType), any(LocalDateTime.class), eq(1)))
                .willReturn(Collections.emptyList());
        given(advertisementMapper.toAdvertisementSummary(Collections.emptyList()))
                .willReturn(Collections.emptyList());

        // when
        AdvertisementListResponse response = advertisementService.getAdvertisementList(tradeType, createMockUser());

        // then
        assertThat(response.advertisements()).isEmpty();
    }

    private User createMockUser() {
        User user = mock(User.class);
        School school = mock(School.class);
        given(school.getId()).willReturn(1);
        given(user.getSchool()).willReturn(school);
        return user;
    }

    @Test
    void 가중치_랜덤_선택_중복_방지() throws Exception {
        // given
        List<Advertisement> ads = createMockAdvertisements(6);

        // when
        Method method = AdvertisementServiceImpl.class.getDeclaredMethod(
                "selectAdvertisementsWithWeightedRandom", List.class);
        method.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<Advertisement> selected = (List<Advertisement>) method.invoke(advertisementService, ads);

        // then
        assertThat(selected).hasSize(4); // 최대 4개
        assertThat(selected).doesNotHaveDuplicates(); // 선택된 광고 객체 중복 없음
        assertThat(ads).hasSize(6); // 원본 리스트는 변경되지 않음
    }

    @Test
    void 가중치_랜덤_선택_4개_미만일_때_모두_선택() throws Exception {
        // given
        List<Advertisement> ads = createMockAdvertisements(2);

        // when
        Method method = AdvertisementServiceImpl.class.getDeclaredMethod(
                "selectAdvertisementsWithWeightedRandom", List.class);
        method.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<Advertisement> selected = (List<Advertisement>) method.invoke(advertisementService, ads);

        // then
        assertThat(selected).hasSize(2);
    }

    @Test
    void 가중치_랜덤_선택_빈_목록_처리() throws Exception {
        // given
        List<Advertisement> emptyAds = Collections.emptyList();

        // when
        Method method = AdvertisementServiceImpl.class.getDeclaredMethod(
                "selectAdvertisementsWithWeightedRandom", List.class);
        method.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<Advertisement> selected = (List<Advertisement>) method.invoke(advertisementService, emptyAds);

        // then
        assertThat(selected).isEmpty();
    }

    private Advertisement createMockAdvertisement() {
        Advertisement ad = mock(Advertisement.class);
        given(ad.getId()).willReturn(1);
        given(ad.getAdTier()).willReturn(AdTier.PREMIUM);
        return ad;
    }

    private List<Advertisement> createMockAdvertisements(int count) {
        List<Advertisement> ads = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            Advertisement ad = mock(Advertisement.class);

            // AdTier 분배: PREMIUM, BASIC, LITE 순서로 반복
            AdTier tier = switch (i % 3) {
                case 1 -> AdTier.PREMIUM;
                case 2 -> AdTier.BASIC;
                default -> AdTier.LITE;
            };
            given(ad.getAdTier()).willReturn(tier);

            ads.add(ad);
        }
        return ads;
    }

}
