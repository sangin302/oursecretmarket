package com.a306.osm.domain.product.validator;

import com.a306.osm.global.client.service.FastApiClient;
import com.a306.osm.global.client.service.ProfanityDetectionService;
import com.a306.osm.global.client.dto.ProfanityDetectionResult;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.school.entity.School;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.global.constants.AdTier;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.constants.ProductCategory;
import com.a306.osm.global.exception.BusinessException;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductValidator {

    private static final String LOG_PREFIX = "[ProductValidator] ";

    private final ProfanityDetectionService profanityDetectionService;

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
        log.debug("{} 가격 검증 시작: price={}", LOG_PREFIX, price);
        if (price < 100) {
            log.warn("{} 가격이 최소 금액 미만: price={}", LOG_PREFIX, price);
            throw new BusinessException(ErrorCode.PRODUCT_PRICE_TOO_LOW);
        }
        if (price % 10 != 0) {
            log.warn("{} 가격 단위가 유효하지 않음(10원 단위 아님): price={}", LOG_PREFIX, price);
            throw new BusinessException(ErrorCode.PRODUCT_PRICE_INVALID_UNIT);
        }
        log.debug("{} 가격 검증 통과: price={}", LOG_PREFIX, price);
    }

    /**
     * 상품명과 설명에 금칙어가 포함되어 있는지 FastAPI 서버를 통해 검증합니다.
     *
     * @param name 상품명
     * @param text 상품 설명
     */
    public void validateProfanity(final String name, final String text) {
        log.debug("{} 욕설/금칙어 검증 시작: name='{}'", LOG_PREFIX, name);

        ProfanityDetectionResult result = profanityDetectionService.detectProfanity(name, text);

        if (result.isProfane()) {
            log.warn("{} 욕설/금칙어 감지됨: reason={}, category={}", LOG_PREFIX,
                    result.profaneReason(), result.profaneCategory());
            throw new BusinessException(ErrorCode.PRODUCT_PROFANITY_DETECTED);
        }

        log.debug("{} 욕설/금칙어 검증 통과", LOG_PREFIX);
    }

    /**
     * 이미지 URL들이 유효한 형식인지 검증합니다. 개발/테스트 환경에서는 검증을 완화합니다.
     *
     * @param imageUrls 이미지 URL 배열
     */
    public void validateImageUrls(final List<String> imageUrls) {
        log.debug("{} 이미지 URL 검증 시작: size={} (null이면 0 처리)", LOG_PREFIX,
                imageUrls == null ? 0 : imageUrls.size());
        if (CollectionUtils.isEmpty(imageUrls)) {
            log.debug("{} 이미지 URL 없음: 검증 생략", LOG_PREFIX);
            return;
        }

        if (imageUrls.size() > 3) {
            log.warn("{} 이미지 수가 허용 범위를 초과: size={}", LOG_PREFIX, imageUrls.size());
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
        log.debug("{} 카테고리 검증 시작: category='{}'", LOG_PREFIX, category);
        if (!StringUtils.hasText(category)) {
            log.debug("{} 카테고리 미지정: 전체 카테고리 허용", LOG_PREFIX);
            return; // null이나 빈 문자열은 전체 카테고리 조회로 허용
        }

        try {
            ProductCategory.valueOf(category.trim());
        } catch (IllegalArgumentException e) {
            log.warn("{} 유효하지 않은 카테고리: category='{}'", LOG_PREFIX, category);
            throw new BusinessException(ErrorCode.PRODUCT_CATEGORY_INVALID);
        }
        log.debug("{} 카테고리 검증 통과: category='{}'", LOG_PREFIX, category);
    }

    /**
     * 광고 티어 설정 시 사용자의 쌀이 충분한지 검증합니다.
     *
     * @param adTierId 광고 티어 ID
     * @param userSsal 사용자 보유 쌀
     */
    public void validateAdTier(final Integer adTierId, final int userSsal) {
        log.debug("{} 광고 티어 검증 시작: adTierId={}, userSsal={}", LOG_PREFIX, adTierId, userSsal);
        if (Objects.isNull(adTierId)) {
            log.debug("{} 광고 티어 미선택: 검증 생략", LOG_PREFIX);
            return;
        }

        final int requiredSsal = AdTier.fromId(adTierId)
                .map(AdTier::getRequiredSsal)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_AD_TIER_INVALID));

        if (userSsal < requiredSsal) {
            log.warn("{} 광고 티어 설정 불가: 보유쌀부족 userSsal={}, requiredSsal={}", LOG_PREFIX, userSsal, requiredSsal);
            throw new BusinessException(ErrorCode.PRODUCT_INSUFFICIENT_SSAL);
        }
        log.debug("{} 광고 티어 검증 통과: adTierId={}, requiredSsal={}", LOG_PREFIX, adTierId, requiredSsal);
    }

    /**
     * 판매자의 학교와 구매자의 학교가 같은지 검증합니다.
     *
     * @param seller      판매자 유저 객체
     * @param buyerSchool 구매자 학교 객체
     */
    public void validateSellerAndBuyerSchool(final User seller, final School buyerSchool) {
        log.debug("{} 학교 검증 시작: sellerSchoolId={}, buyerSchoolId={}", LOG_PREFIX,
                seller.getSchool() == null ? null : seller.getSchool().getId(),
                buyerSchool == null ? null : buyerSchool.getId());
        if (!seller.getSchool().getId().equals(buyerSchool.getId())) {
            log.warn("{} 다른 학교 상품 조회 시도: sellerSchoolId={}, buyerSchoolId={}", LOG_PREFIX,
                    seller.getSchool().getId(), buyerSchool.getId());
            throw new BusinessException(ErrorCode.PRODUCT_ACCESS_DENIED);
        }
        log.debug("{} 학교 검증 통과: sellerSchoolId={}, buyerSchoolId={}", LOG_PREFIX,
                seller.getSchool().getId(), buyerSchool.getId());
    }

    /**
     * 판매자와 유저의 학교가 같은지 검증합니다.
     */
    public void validateSellerAndUserSchool(final User seller, final User buyer) {
        log.debug("{} 판매자, 유저의 학교 검증 시작: sellerId={}, buyserId={}", LOG_PREFIX,
                seller.getId(), buyer.getId());
        if (!seller.getSchool().getId().equals(buyer.getSchool().getId())) {
            log.warn("{} 다른 학교 상품의 예치금 조회 시도: sellerSchoolId={}, buyerSchoolId={}", LOG_PREFIX,
                    seller.getSchool().getId(), buyer.getSchool().getId());
            throw new BusinessException(ErrorCode.PRODUCT_ACCESS_DENIED);
        }
        log.debug("{} 판매자, 유저의 학교 검증 통과: sellerId={}, buyserId={}", LOG_PREFIX,
                seller.getId(), buyer.getId());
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
    public void validateProductUpdate(Product product, User user, String name, String text, List<String> images,
                                      Integer price, Integer adTierId) {
        log.info(LOG_PREFIX + "상품 수정 전체 유효성 검증 시작: productId={}", product.getId());
        // 권한 검증
        if (!product.isOwner(user)) {
            log.warn(LOG_PREFIX + "수정 권한 없음: productId={}, userId={}", product.getId(), user.getId());
            throw new BusinessException(ErrorCode.PRODUCT_ACCESS_DENIED);
        }

        // 수정 가능 여부 검증
        if (!product.canBeModified()) {
            log.warn(LOG_PREFIX + "수정 불가 상태: productId={}", product.getId());
            throw new BusinessException(ErrorCode.PRODUCT_CANNOT_MODIFY);
        }

        // 유효성 검증
        validatePrice(price);
        validateProfanity(name, text);
        validateImageUrls(images);
        validateAdTier(adTierId, user.getSsal());
        log.debug(LOG_PREFIX + "상품 수정 유효성 검증 통과: productId={}", product.getId());
    }
}
