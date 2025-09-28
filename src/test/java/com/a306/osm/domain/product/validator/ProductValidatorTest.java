package com.a306.osm.domain.product.validator;

import static com.a306.osm.global.constants.ErrorCode.PRODUCT_AD_TIER_INVALID;
import static com.a306.osm.global.constants.ErrorCode.PRODUCT_CATEGORY_INVALID;
import static com.a306.osm.global.constants.ErrorCode.PRODUCT_IMAGE_URL_INVALID;
import static com.a306.osm.global.constants.ErrorCode.PRODUCT_INSUFFICIENT_SSAL;
import static com.a306.osm.global.constants.ErrorCode.PRODUCT_PRICE_INVALID_UNIT;
import static com.a306.osm.global.constants.ErrorCode.PRODUCT_PRICE_TOO_LOW;
import static com.a306.osm.global.constants.ErrorCode.PRODUCT_PROFANITY_DETECTED;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.a306.osm.global.exception.BusinessException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProductValidatorTest {

    @InjectMocks
    private ProductValidator productValidator;

    @Test
    void 유효한_가격이면_성공한다() {
        // given
        int validPrice = 10000;

        // when & then
        assertThatNoException().isThrownBy(() -> productValidator.validatePrice(validPrice));
    }

    @Test
    void 가격이_100원_미만이면_예외발생() {
        // given
        int lowPrice = 50;

        // when & then
        assertThatThrownBy(() -> productValidator.validatePrice(lowPrice))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", PRODUCT_PRICE_TOO_LOW);
    }

    @Test
    void 가격이_10원_단위가_아니면_예외발생() {
        // given
        int invalidPrice = 1005;

        // when & then
        assertThatThrownBy(() -> productValidator.validatePrice(invalidPrice))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", PRODUCT_PRICE_INVALID_UNIT);
    }

//    @Test
//    void 금칙어가_없으면_성공한다() {
//        // given
//        String name = "깨끗한 아이폰";
//        String text = "정말 좋은 상품입니다";
//
//        // when & then
//        assertThatNoException().isThrownBy(() -> productValidator.validateProfanity(name, text));
//    }

//    @Test
//    void 상품명에_금칙어가_있으면_예외발생() {
//        // given
//        String name = "욕설이 포함된 상품";
//        String text = "좋은 상품입니다";
//
//        // when & then
//        assertThatThrownBy(() -> productValidator.validateProfanity(name, text))
//                .isInstanceOf(BusinessException.class)
//                .hasFieldOrPropertyWithValue("errorCode", PRODUCT_PROFANITY_DETECTED);
//    }

//    @Test
//    void 상품설명에_금칙어가_있으면_예외발생() {
//        // given
//        String name = "좋은 상품";
//        String text = "욕설이 포함된 설명";
//
//        // when & then
//        assertThatThrownBy(() -> productValidator.validateProfanity(name, text))
//                .isInstanceOf(BusinessException.class)
//                .hasFieldOrPropertyWithValue("errorCode", PRODUCT_PROFANITY_DETECTED);
//    }

    @Test
    void 유효한_S3_URL이면_성공한다() {
        // given
        List<String> validUrls = List.of("https://your-bucket.s3.ap-northeast-2.amazonaws.com/products/image1.jpg", "https://another-bucket.s3.us-east-1.amazonaws.com/products/image2.png");

        // when & then
        assertThatNoException().isThrownBy(() -> productValidator.validateImageUrls(validUrls));
    }

    @Test
    void 유효한_CloudFront_URL이면_성공한다() {
        // given
        List<String> validUrls = List.of("https://cdn.example.com/products/image1.jpg", "https://cdn.example.com/products/image2.png");

        // when & then
        assertThatNoException().isThrownBy(() -> productValidator.validateImageUrls(validUrls));
    }

    @Test
    void 이미지_URL이_null이면_성공한다() {
        // given
        List<String> nullUrls = null;

        // when & then
        assertThatNoException().isThrownBy(() -> productValidator.validateImageUrls(nullUrls));
    }

    @Test
    void 이미지_URL이_빈리스트면_성공한다() {
        // given
        List<String> emptyUrls = List.of();

        // when & then
        assertThatNoException().isThrownBy(() -> productValidator.validateImageUrls(emptyUrls));
    }

    // 이미지 URL 검증 비활성화로 인해 테스트 주석 처리
//    @Test
//    void 유효하지않은_도메인_URL이면_예외발생() {
//        // given
//        List<String> invalidUrls = List.of("https://invalid-domain.com/products/image.jpg");
//
//        // when & then
//        assertThatThrownBy(() -> productValidator.validateImageUrls(invalidUrls))
//                .isInstanceOf(BusinessException.class)
//                .hasFieldOrPropertyWithValue("errorCode", PRODUCT_IMAGE_URL_INVALID);
//    }

    // 이미지 URL 검증 비활성화로 인해 테스트 주석 처리
//    @Test
//    void 유효하지않은_파일_확장자면_예외발생() {
//        // given
//        List<String> invalidUrls = List.of("https://cdn.example.com/products/image.pdf");
//
//        // when & then
//        assertThatThrownBy(() -> productValidator.validateImageUrls(invalidUrls))
//                .isInstanceOf(BusinessException.class)
//                .hasFieldOrPropertyWithValue("errorCode", PRODUCT_IMAGE_URL_INVALID);
//    }

    @Test
    void 광고티어가_null이면_성공한다() {
        // given
        Integer adTierId = null;
        int userSsal = 1000;

        // when & then
        assertThatNoException().isThrownBy(() -> productValidator.validateAdTier(adTierId, userSsal));
    }

    @Test
    void Premium_광고티어에_충분한_쌀이_있으면_성공한다() {
        // given
        Integer adTierId = 1; // PREMIUM
        int userSsal = 200_000;

        // when & then
        assertThatNoException().isThrownBy(() -> productValidator.validateAdTier(adTierId, userSsal));
    }

    @Test
    void Lite_광고티어에_충분한_쌀이_있으면_성공한다() {
        // given
        Integer adTierId = 2; // LITE
        int userSsal = 140_000;

        // when & then
        assertThatNoException().isThrownBy(() -> productValidator.validateAdTier(adTierId, userSsal));
    }

    @Test
    void Basic_광고티어에_충분한_쌀이_있으면_성공한다() {
        // given
        Integer adTierId = 3; // BASIC
        int userSsal = 100_000;

        // when & then
        assertThatNoException().isThrownBy(() -> productValidator.validateAdTier(adTierId, userSsal));
    }

    @Test
    void 유효하지않은_광고티어면_예외발생() {
        // given
        Integer adTierId = 99; // Invalid tier
        int userSsal = 1000;

        // when & then
        assertThatThrownBy(() -> productValidator.validateAdTier(adTierId, userSsal))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", PRODUCT_AD_TIER_INVALID);
    }

    @Test
    void Premium_광고티어에_쌀이_부족하면_예외발생() {
        // given
        Integer adTierId = 1; // PREMIUM (requires 100000)
        int userSsal = 50000;

        // when & then
        assertThatThrownBy(() -> productValidator.validateAdTier(adTierId, userSsal))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", PRODUCT_INSUFFICIENT_SSAL);
    }

    @Test
    void Lite_광고티어에_쌀이_부족하면_예외발생() {
        // given
        Integer adTierId = 2; // LITE (requires 70000)
        int userSsal = 30000;

        // when & then
        assertThatThrownBy(() -> productValidator.validateAdTier(adTierId, userSsal))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", PRODUCT_INSUFFICIENT_SSAL);
    }

    @Test
    void Basic_광고티어에_쌀이_부족하면_예외발생() {
        // given
        Integer adTierId = 3; // BASIC (requires 50000)
        int userSsal = 10000;

        // when & then
        assertThatThrownBy(() -> productValidator.validateAdTier(adTierId, userSsal))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", PRODUCT_INSUFFICIENT_SSAL);
    }

    @Test
    void 카테고리가_null이면_성공한다() {
        // given
        String category = null;

        // when & then
        assertThatNoException().isThrownBy(() -> productValidator.validateCategory(category));
    }

    @Test
    void 카테고리가_빈문자열이면_성공한다() {
        // given
        String category = "";

        // when & then
        assertThatNoException().isThrownBy(() -> productValidator.validateCategory(category));
    }

    @Test
    void 카테고리가_공백문자열이면_성공한다() {
        // given
        String category = "   ";

        // when & then
        assertThatNoException().isThrownBy(() -> productValidator.validateCategory(category));
    }

    @Test
    void 유효한_카테고리면_성공한다() {
        // given
        String category = "STATIONERY";

        // when & then
        assertThatNoException().isThrownBy(() -> productValidator.validateCategory(category));
    }

    @Test
    void 공백포함_유효한_카테고리면_성공한다() {
        // given
        String category = "  CLOTHING  ";

        // when & then
        assertThatNoException().isThrownBy(() -> productValidator.validateCategory(category));
    }

    @Test
    void 유효하지않은_카테고리면_예외발생() {
        // given
        String category = "INVALID_CATEGORY";

        // when & then
        assertThatThrownBy(() -> productValidator.validateCategory(category))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", PRODUCT_CATEGORY_INVALID);
    }

    @Test
    void 소문자_카테고리면_예외발생() {
        // given
        String category = "stationery";

        // when & then
        assertThatThrownBy(() -> productValidator.validateCategory(category))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", PRODUCT_CATEGORY_INVALID);
    }
}
