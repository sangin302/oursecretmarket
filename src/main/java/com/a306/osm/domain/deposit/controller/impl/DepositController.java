package com.a306.osm.domain.deposit.controller.impl;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.deposit.controller.DepositApi;
import com.a306.osm.domain.deposit.dto.request.DepositCompleteRequest;
import com.a306.osm.domain.deposit.dto.request.DepositCreateRequest;
import com.a306.osm.domain.deposit.dto.response.DepositCompleteResponse;
import com.a306.osm.domain.deposit.dto.response.DepositCreateResponse;
import com.a306.osm.domain.deposit.service.DepositService;
import com.a306.osm.global.constants.SuccessCode;
import com.a306.osm.global.dto.response.ApiResponseFactory;
import com.a306.osm.global.dto.response.BaseResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/deposits")
@RequiredArgsConstructor
public class DepositController implements DepositApi {

    private final DepositService depositService;

    @Override
    @PostMapping
    public ResponseEntity<? extends BaseResponse> createDeposit(
            @Valid @RequestBody final DepositCreateRequest request,
            @AuthenticationPrincipal final CustomUserDetails userDetails) {
        final DepositCreateResponse response = depositService.createDeposit(request, userDetails.getUserId().intValue());
        return ApiResponseFactory.success(SuccessCode.DEPOSIT_CREATE_SUCCESS, response);
    }

    @Override
    @DeleteMapping("/{depositId}")
    public ResponseEntity<? extends BaseResponse> cancelDeposit(
            @PathVariable final Long depositId,
            @AuthenticationPrincipal final CustomUserDetails userDetails) {
        depositService.cancelDeposit(depositId, userDetails.getUserId().intValue());
        return ApiResponseFactory.success(SuccessCode.DEPOSIT_CANCEL_SUCCESS);
    }

    @Override
    @PostMapping("/complete")
    public ResponseEntity<? extends BaseResponse> completeDeposit(
            @Valid @RequestBody final DepositCompleteRequest request,
            @AuthenticationPrincipal final CustomUserDetails userDetails) {
        final DepositCompleteResponse response = depositService.completeDeposit(request, userDetails.getUserId().intValue());
        return ApiResponseFactory.success(SuccessCode.DEPOSIT_COMPLETE_SUCCESS, response);
    }
}