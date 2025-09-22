package com.a306.osm.domain.advertisement.mapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import com.a306.osm.domain.advertisement.dto.response.AdvertisementSummary;
import com.a306.osm.domain.advertisement.entity.Advertisement;
import com.a306.osm.domain.product.entity.AdTier;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.product.entity.ProductCategory;
import com.a306.osm.global.constants.TradeType;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class AdvertisementMapperTest {

    private AdvertisementMapper advertisementMapper;

    @BeforeEach
    void setUp() {
        advertisementMapper = Mappers.getMapper(AdvertisementMapper.class);
    }

    @Test
    void 광고_Summary_변환_성공() {
        // given
        Advertisement advertisement = createMockAdvertisement();
        LocalDateTime now = LocalDateTime.now();
        given(advertisement.getCreatedAt()).willReturn(now);

        // when
        AdvertisementSummary summary = advertisementMapper.toSummary(advertisement);

        // then
        assertThat(summary.productId()).isEqualTo(1);
        assertThat(summary.name()).isEqualTo("테스트 상품");
        assertThat(summary.adTierId()).isEqualTo(1);
        assertThat(summary.type()).isEqualTo(TradeType.ITEM);
        assertThat(summary.category()).isEqualTo(ProductCategory.BOOKS);
        assertThat(summary.createdAt()).isEqualTo(now);
    }

    @Test
    void AdTier_ID_매핑_테스트() {
        // given
        Advertisement advertisement = createMockAdvertisement();
        given(advertisement.getAdTier()).willReturn(AdTier.BASIC);

        // when
        AdvertisementSummary summary = advertisementMapper.toSummary(advertisement);

        // then
        assertThat(summary.adTierId()).isEqualTo(2);
    }

    @Test
    void 썸네일_이미지_첫번째_이미지_반환() {
        // given
        Advertisement advertisement = createMockAdvertisement();
        Product product = advertisement.getProduct();
        given(product.getImageUrls()).willReturn(Arrays.asList("image1.jpg", "image2.jpg"));

        // when
        AdvertisementSummary summary = advertisementMapper.toSummary(advertisement);

        // then
        assertThat(summary.thumbnailImage()).isEqualTo("image1.jpg");
    }

    @Test
    void 빈_이미지_목록에서_null_썸네일() {
        // given
        Advertisement advertisement = createMockAdvertisement();
        Product product = advertisement.getProduct();
        given(product.getImageUrls()).willReturn(Collections.emptyList());

        // when
        AdvertisementSummary summary = advertisementMapper.toSummary(advertisement);

        // then
        assertThat(summary.thumbnailImage()).isNull();
    }

    @Test
    void 광고_목록_Summary_변환_성공() {
        // given
        List<Advertisement> advertisements = Arrays.asList(createMockAdvertisement());

        // when
        List<AdvertisementSummary> summaries = advertisementMapper.toAdvertisementSummary(advertisements);

        // then
        assertThat(summaries).hasSize(1);
    }

    @Test
    void getThumbnail_메서드_테스트() {
        // given
        List<String> imageUrls = Arrays.asList("thumbnail.jpg", "detail1.jpg");

        // when
        String thumbnail = advertisementMapper.getThumbnail(imageUrls);

        // then
        assertThat(thumbnail).isEqualTo("thumbnail.jpg");
    }

    @Test
    void getThumbnail_빈_목록_테스트() {
        // when
        String thumbnail = advertisementMapper.getThumbnail(Collections.emptyList());

        // then
        assertThat(thumbnail).isNull();
    }

    private Advertisement createMockAdvertisement() {
        Advertisement advertisement = mock(Advertisement.class);
        Product product = mock(Product.class);

        given(advertisement.getProduct()).willReturn(product);
        given(advertisement.getAdTier()).willReturn(AdTier.PREMIUM);
        given(advertisement.getCreatedAt()).willReturn(LocalDateTime.now());

        given(product.getId()).willReturn(1);
        given(product.getName()).willReturn("테스트 상품");
        given(product.getPrice()).willReturn(10000);
        given(product.getType()).willReturn(TradeType.ITEM);
        given(product.getCategory()).willReturn(ProductCategory.BOOKS);
        given(product.getImageUrls()).willReturn(Arrays.asList("default.jpg"));

        return advertisement;
    }
}