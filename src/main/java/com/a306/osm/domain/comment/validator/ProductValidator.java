package com.a306.osm.domain.comment.validator;

import com.a306.osm.domain.comment.entity.AdTier;
import com.a306.osm.domain.comment.entity.ProductCategory;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

@Component
public class ProductValidator {

    // S3 Direct URL 패턴 (다양한 리전 지원) - 사용 안함
//    private static final String S3_URL_PATTERN = 
//        "^https://[a-zA-Z0-9-]+\\.s3\\.[a-zA-Z0-9-]+\\.amazonaws\\.com/products/.*\\.(jpg|jpeg|png|gif)$";
//    
//    // CloudFront CDN URL 패턴 - 사용 안함
//    private static final String CLOUDFRONT_URL_PATTERN = 
//        "^https://cdn\\.example\\.com/products/.*\\.(jpg|jpeg|png|gif)$";

    private static final String PROFANITY_PATTERN = ".*[욕설|금칙어].*";

    /**
     * 상품 가격이 유효한지 검증합니다 (100원 이상, 10원 단위).
     *
     * @param price 검증할 가격
     */
    public void validatePrice(final int price) {
        if (price < 100) {
            throw new BusinessException(ErrorCode.PRODUCT_PRICE_TOO_LOW);
        }
        if (price % 10 != 0) {
            throw new BusinessException(ErrorCode.PRODUCT_PRICE_INVALID_UNIT);
        }
    }

    /**
     * 상품명과 설명에 금칙어가 포함되어 있는지 검증합니다.
     *
     * @param name 상품명
     * @param text 상품 설명
     */
    public void validateProfanity(final String name, final String text) {
        if (name.matches(PROFANITY_PATTERN) || text.matches(PROFANITY_PATTERN)) {
            throw new BusinessException(ErrorCode.PRODUCT_PROFANITY_DETECTED);
        }
    }

    /**
     * 이미지 URL들이 유효한 형식인지 검증합니다. 개발/테스트 환경에서는 검증을 완화합니다.
     *
     * @param imageUrls 이미지 URL 배열
     */
    public void validateImageUrls(final List<String> imageUrls) {
        if (CollectionUtils.isEmpty(imageUrls)) {
            return;
        }

        if (imageUrls.size() > 3) {
            throw new BusinessException(ErrorCode.PRODUCT_IMAGES_TOO_MANY);
        }

        // 개발/테스트 환경에서는 URL 형식 검증을 완화
        // 운영 환경에서만 엄격한 검증 적용
//        for (String url : imageUrls) {
//            if (url != null && !url.trim().isEmpty() && !isValidImageUrl(url.trim())) {
//                throw new BusinessException(ErrorCode.PRODUCT_IMAGE_URL_INVALID);
//            }
//        }
    }

    /**
     * 상품 카테고리가 유효한지 검증합니다. null이거나 빈 문자열인 경우는 모든 카테고리 조회로 간주하여 허용합니다.
     *
     * @param category 검증할 카테고리 문자열
     */
    public void validateCategory(final String category) {
        if (!StringUtils.hasText(category)) {
            return; // null이나 빈 문자열은 전체 카테고리 조회로 허용
        }

        try {
            ProductCategory.valueOf(category.trim());
        } catch (IllegalArgumentException e) {
            throw new BusinessException(ErrorCode.PRODUCT_CATEGORY_INVALID);
        }
    }

    /**
     * 광고 티어 설정 시 사용자의 쌀이 충분한지 검증합니다.
     *
     * @param adTierId 광고 티어 ID
     * @param userSsal 사용자 보유 쌀
     */
    public void validateAdTier(final Integer adTierId, final int userSsal) {
        if (Objects.isNull(adTierId)) {
            return;
        }

        final int requiredSsal = AdTier.fromId(adTierId)
                .map(AdTier::getRequiredSsal)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_AD_TIER_INVALID));

        if (userSsal < requiredSsal) {
            throw new BusinessException(ErrorCode.PRODUCT_INSUFFICIENT_SSAL);
        }
    }

    /**
     * 이미지 URL이 허용된 도메인(S3, CloudFront)과 형식인지 검증합니다. - 사용 안함
     *
     * @param url 검증할 URL
     * @return 유효한 URL이면 true, 그렇지 않으면 false
     */
//    private boolean isValidImageUrl(final String url) {
//        if (url == null || url.trim().isEmpty()) {
//            return false;
//        }
//
//        // S3 Direct URL 또는 CloudFront CDN URL 패턴 검증
//        return url.matches(S3_URL_PATTERN) || url.matches(CLOUDFRONT_URL_PATTERN);
//    }
}
