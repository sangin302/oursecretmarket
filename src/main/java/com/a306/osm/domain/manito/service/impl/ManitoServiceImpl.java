package com.a306.osm.domain.manito.service.impl;

import com.a306.osm.domain.advertisement.entity.Advertisement;
import com.a306.osm.domain.advertisement.repository.AdvertisementRepository;
import com.a306.osm.domain.manito.dto.request.ManitoCreateRequest;
import com.a306.osm.domain.manito.dto.request.ManitoUpdateRequest;
import com.a306.osm.domain.manito.dto.response.ManitoCreateResponse;
import com.a306.osm.domain.manito.mapper.ManitoMapper;
import com.a306.osm.domain.manito.service.ManitoService;
import com.a306.osm.domain.manito.validator.ManitoValidator;
import com.a306.osm.domain.product.dto.response.ProductDetailResponse;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.product.mapper.ProductMapper;
import com.a306.osm.domain.product.repository.ProductRepository;
import com.a306.osm.domain.product.validator.ProductValidator;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.domain.user.repository.UserRepository;
import com.a306.osm.global.constants.AdTier;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.constants.ProductCategory;
import com.a306.osm.global.exception.BusinessException;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class ManitoServiceImpl implements ManitoService {
    private static final String LOG_PREFIX = "[ManitoServiceImpl]";

    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final AdvertisementRepository advertisementRepository;
    private final ProductValidator productValidator;
    private final ManitoValidator manitoValidator;
    private final ManitoMapper manitoMapper;
    private final ProductMapper productMapper;

    @Override
    @Transactional
    public ManitoCreateResponse createManito(final ManitoCreateRequest request, final Integer userId) {
        log.info("{} 마니토 서비스 구현체에서 createManito 메소드 실행됨. request = {}, userId = {}", LOG_PREFIX, request, userId);
        manitoValidator.validateManitoDate(request.fromDate(), request.toDate());

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        // 유효성 검증
        productValidator.validatePrice(request.price());
        productValidator.validateProfanity(request.name(), request.text());
        productValidator.validateImageUrls(request.images());
        productValidator.validateAdTier(request.adTierId(), user.getSsal());
        log.debug("{} 상품 생성 유효성 검증 통과: name={}", LOG_PREFIX, request.name());

        Product manito = manitoMapper.toManito(request, user);

        Product savedManito = productRepository.save(manito);
        log.info("{} 마니토 저장 완료. 저장된 마니토 정보: {}", LOG_PREFIX, savedManito);

        if (!Objects.isNull(request.adTierId())) {
            log.info(LOG_PREFIX + "광고 티어 설정 감지: adTierId={}", request.adTierId());
            processAdvertisement(user, request.adTierId(), savedManito);
        }

        ManitoCreateResponse response = manitoMapper.toManitoCreateResponse(savedManito);
        log.info("{} 마니토 응답 생성 완료. 응답: {}", LOG_PREFIX, response);
        return response;
    }

    @Override
    @Transactional
    public ProductDetailResponse updateManito(final Integer productId, final ManitoUpdateRequest request,
                                              final Integer userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));

        log.info(LOG_PREFIX + "마니또 수정 시도: productId={}, userId={}", productId, user.getId());
        // 권한 검증
        if (!product.isOwner(user)) {
            log.warn(LOG_PREFIX + "수정 권한 없음: productId={}, userId={}", productId, user.getId());
            throw new BusinessException(ErrorCode.PRODUCT_ACCESS_DENIED);
        }

        // 수정 가능 여부 검증
        if (!product.canBeModified()) {
            log.warn(LOG_PREFIX + "수정 불가 상태: productId={}", productId);
            throw new BusinessException(ErrorCode.PRODUCT_CANNOT_MODIFY);
        }

        // 유효성 검증
        productValidator.validatePrice(request.price());
        productValidator.validateProfanity(request.name(), request.text());
        productValidator.validateImageUrls(request.images());
        productValidator.validateAdTier(request.adTierId(), user.getSsal());
        log.debug(LOG_PREFIX + "상품 수정 유효성 검증 통과: productId={}", productId);

        // 광고 티어 변경 시 쌀 차감 (기존 티어와 다를 때만)
        if (!Objects.isNull(request.adTierId()) && !request.adTierId().equals(product.getAdTierId())) {
            log.info(LOG_PREFIX + "광고 티어 변경 감지: productId={}, from={}, to={}", productId, product.getAdTierId(),
                    request.adTierId());
            processAdvertisement(user, request.adTierId(), product);
        }

        // 상품 수정
        product.updateProduct(
                request.name(),
                request.text(),
                request.images(),
                ProductCategory.OTHERS,
                request.price(),
                request.adTierId()
        );

        final Product updatedProduct = productRepository.save(product);
        log.info(LOG_PREFIX + "상품 수정 성공: productId={}", updatedProduct.getId());

        return productMapper.toProductDetailResponse(updatedProduct, user);
    }

    private void processAdvertisement(final User user, final int adTierId, final Product product) {
        final AdTier adTier = AdTier.fromId(adTierId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_AD_TIER_INVALID));
        final int requiredSsal = adTier.getRequiredSsal();

        // 쌀 차감
        if (requiredSsal > 0) {
            log.info(LOG_PREFIX + "사용자 {}의 쌀 {}개 차감 (광고 티어 {})", user.getId(), requiredSsal, adTierId);
            user.deductSsal(requiredSsal);
            userRepository.save(user);
        }

        // 광고 생성 또는 업데이트
        Optional<Advertisement> existingAdOpt = advertisementRepository.findByProduct(product);

        if (existingAdOpt.isPresent()) {
            // Update existing ad
            Advertisement advertisement = existingAdOpt.get();
            log.info(LOG_PREFIX + "기존 광고 업데이트 시도: adId={}", advertisement.getId());

            // 7일 쿨다운 체크
            if (java.time.temporal.ChronoUnit.DAYS.between(advertisement.getUpdatedAt(), java.time.LocalDateTime.now()) <= 7) {
                throw new BusinessException(ErrorCode.ADVERTISEMENT_UPDATE_COOLDOWN);
            }

            advertisement.updateAd(adTier);
            advertisementRepository.save(advertisement);
            log.info(LOG_PREFIX + "기존 광고 업데이트 완료: adId={}, newTier={}", advertisement.getId(), adTier);
        } else {
            // Create new ad
            log.info(LOG_PREFIX + "기존 광고 없음. 새로 생성: productId={}", product.getId());
            Advertisement advertisement = Advertisement.builder()
                    .product(product)
                    .adTier(adTier)
                    .build();
            advertisementRepository.save(advertisement);
        }

        log.info(LOG_PREFIX + "광고 생성/수정 성공: productId={}, adTierId={}", product.getId(), adTierId);
    }
}