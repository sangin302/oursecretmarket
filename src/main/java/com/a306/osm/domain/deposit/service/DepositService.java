package com.a306.osm.domain.deposit.service;

import com.a306.osm.domain.deposit.dto.request.DepositCompleteRequest;
import com.a306.osm.domain.deposit.dto.request.DepositCreateRequest;
import com.a306.osm.domain.deposit.dto.response.DepositCompleteResponse;
import com.a306.osm.domain.deposit.dto.response.DepositCreateResponse;
import com.a306.osm.domain.user.entity.User;

public interface DepositService {

    /**
     * 예치금을 등록합니다.
     *
     * @param request 예치금 등록 요청 DTO
     * @param userId  등록하는 사용자 ID
     * @return 등록된 예치금 정보가 담긴 응답 DTO
     */
    DepositCreateResponse createDeposit(DepositCreateRequest request, Integer userId);

    /**
     * 예치금을 취소합니다.
     *
     * @param depositId 취소할 예치금 ID
     * @param userId    취소하는 사용자 ID
     */
    void cancelDeposit(Integer depositId, Integer userId);

    /**
     * 거래를 체결합니다.
     *
     * @param request 거래 체결 요청 DTO
     * @param user  체결하는 사용자 (상품 판매자)
     * @return 체결된 거래 정보가 담긴 응답 DTO
     */
    DepositCompleteResponse completeDeposit(DepositCompleteRequest request, User user);
}
