package com.a306.osm.domain.manito.service.impl;

import com.a306.osm.domain.manito.dto.request.ManitoCreateRequest;
import com.a306.osm.domain.manito.dto.response.ManitoCreateResponse;
import com.a306.osm.domain.manito.mapper.ManitoMapper;
import com.a306.osm.domain.manito.service.ManitoService;
import com.a306.osm.domain.manito.validator.ManitoValidator;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.product.repository.ProductRepository;
import com.a306.osm.domain.product.validator.ProductValidator;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.domain.user.repository.UserRepository;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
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
    private final ProductValidator productValidator;
    private final ManitoValidator manitoValidator;
    private final UserRepository userRepository;
    private final ManitoMapper manitoMapper;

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
        ManitoCreateResponse response = manitoMapper.toManitoCreateResponse(savedManito);
        log.info("{} 마니토 응답 생성 완료. 응답: {}", LOG_PREFIX, response);
        return response;
    }
}
