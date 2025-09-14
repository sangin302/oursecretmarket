package com.a306.osm.domain.product.validator;

import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import org.springframework.stereotype.Component;

@Component
public class ProductValidator {

    // S3 Direct URL 패턴 (다양한 리전 지원)
    private static final String S3_URL_PATTERN = 
        "^https://[a-zA-Z0-9-]+\\.s3\\.[a-zA-Z0-9-]+\\.amazonaws\\.com/products/.*\\.(jpg|jpeg|png|gif)$";
    
    // CloudFront CDN URL 패턴
    private static final String CLOUDFRONT_URL_PATTERN = 
        "^https://cdn\\.example\\.com/products/.*\\.(jpg|jpeg|png|gif)$";
    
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
     * 이미지 URL들이 유효한 S3 또는 CloudFront URL인지 검증합니다.
     * Frontend에서 이미 업로드된 이미지 URL의 유효성을 검사합니다.
     *
     * @param imageUrls 쉼표로 구분된 이미지 URL 문자열
     */
    public void validateImageUrls(final String imageUrls) {
        if (imageUrls == null || imageUrls.trim().isEmpty()) {
            return;
        }

        String[] urls = imageUrls.split(",");

        if (urls.length > 3) {
            throw new BusinessException(ErrorCode.PRODUCT_IMAGES_TOO_MANY);
        }

        for (String url : urls) {
            String trimmedUrl = url.trim();
            if (!trimmedUrl.isEmpty() && !isValidImageUrl(trimmedUrl)) {
                throw new BusinessException(ErrorCode.PRODUCT_IMAGE_URL_INVALID);
            }
        }
    }

    /**
     * 광고 티어 설정 시 사용자의 쌀이 충분한지 검증합니다.
     *
     * @param adTierId   광고 티어 ID
     * @param userSsal   사용자 보유 쌀
     */
    public void validateAdTier(final Integer adTierId, final int userSsal) {
        if (adTierId == null) {
            return;
        }

        int requiredSsal = switch (adTierId) {
            case 1 -> 100; // Premium
            case 2 -> 50;  // Basic
            case 3 -> 20;  // Light
            default -> throw new BusinessException(ErrorCode.PRODUCT_AD_TIER_INVALID);
        };

        if (userSsal < requiredSsal) {
            throw new BusinessException(ErrorCode.PRODUCT_INSUFFICIENT_SSAL);
        }
    }

    /**
     * 이미지 URL이 허용된 도메인(S3, CloudFront)과 형식인지 검증합니다.
     *
     * @param url 검증할 URL
     * @return 유효한 URL이면 true, 그렇지 않으면 false
     */
    private boolean isValidImageUrl(final String url) {
        if (url == null || url.trim().isEmpty()) {
            return false;
        }

        // S3 Direct URL 또는 CloudFront CDN URL 패턴 검증
        return url.matches(S3_URL_PATTERN) || url.matches(CLOUDFRONT_URL_PATTERN);
    }
}