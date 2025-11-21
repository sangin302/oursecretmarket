package com.a306.osm.domain.manito.controller.impl;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.manito.controller.ManitoApi;
import com.a306.osm.domain.manito.dto.request.ManitoCreateRequest;
import com.a306.osm.domain.manito.dto.request.ManitoUpdateRequest;
import com.a306.osm.domain.manito.dto.response.ManitoCreateResponse;
import com.a306.osm.domain.manito.service.ManitoService;
import com.a306.osm.domain.product.dto.response.ProductDetailResponse;
import com.a306.osm.global.constants.SuccessCode;
import com.a306.osm.global.dto.response.ApiResponseFactory;
import com.a306.osm.global.dto.response.BaseResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/manitos")
@RequiredArgsConstructor
public class ManitoController implements ManitoApi {

    private final ManitoService manitoService;

    @Override
    @PostMapping
    public ResponseEntity<? extends BaseResponse> createManito(
            @Valid @RequestBody final ManitoCreateRequest request,
            @AuthenticationPrincipal final CustomUserDetails userDetails) {
        final ManitoCreateResponse response = manitoService.createManito(request, userDetails.getUser().getId());
        return ApiResponseFactory.success(SuccessCode.MANITO_CREATE_SUCCESS, response);
    }

    @Override
    @PutMapping("/{manitoId}")
    public ResponseEntity<? extends BaseResponse> updateManito(
            @PathVariable final Integer manitoId,
            @Valid @RequestBody final ManitoUpdateRequest request,
            @AuthenticationPrincipal final CustomUserDetails userDetails) {
        final ProductDetailResponse response = manitoService.updateManito(manitoId, request,
                userDetails.getUser().getId());
        return ApiResponseFactory.success(SuccessCode.PRODUCT_UPDATE_SUCCESS, response);
    }
}
