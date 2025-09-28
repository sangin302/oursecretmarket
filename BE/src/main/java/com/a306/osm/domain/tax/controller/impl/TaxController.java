package com.a306.osm.domain.tax.controller.impl;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.tax.controller.TaxApi;
import com.a306.osm.domain.tax.dto.request.TaxHistoryRequest;
import com.a306.osm.domain.tax.dto.response.TaxHistoryResponse;
import com.a306.osm.domain.tax.service.TaxService;
import com.a306.osm.global.constants.SuccessCode;
import com.a306.osm.global.dto.response.ApiResponseFactory;
import com.a306.osm.global.dto.response.BaseResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/taxes")
@RequiredArgsConstructor
public class TaxController implements TaxApi {

    private final TaxService taxService;

    @GetMapping
    public ResponseEntity<? extends BaseResponse> getTaxHistory(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @ModelAttribute TaxHistoryRequest request
    ) {
        TaxHistoryResponse response = taxService.getTaxHistory(userDetails.getUser(), request);
        return ApiResponseFactory.success(SuccessCode.TAX_HISTORY_SUCCESS, response);
    }
}
