package com.a306.osm.domain.trade.controller;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.trade.dto.request.TradeHistoryRequest;
import com.a306.osm.domain.trade.entity.TradeType;
import com.a306.osm.global.config.swagger.annotation.ApiInternalServerError;
import com.a306.osm.global.config.swagger.annotation.ApiUnauthorizedError;
import com.a306.osm.global.dto.response.BaseResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;

@ApiUnauthorizedError
@ApiInternalServerError
@Tag(name = "거래 API", description = "거래 내역 조회 API")
public interface TradeApi {

    @Operation(summary = "거래 내역 목록 조회", description = "사용자의 전체 거래 내역을 필터링하여 페이지네이션으로 조회합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "거래 내역 조회 성공",
                    content = @Content(schema = @Schema(implementation = BaseResponse.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "code": "TRADE_LIST_SUCCESS",
                                      "message": "거래 내역을 성공적으로 조회했습니다.",
                                      "status": 200,
                                      "data": {
                                        "trades": [
                                          {
                                            "tradeId": 101,
                                            "userId": 1001,
                                            "title": "허니버터칩",
                                            "price": 15000,
                                            "tradeType": "ITEM",
                                            "createdAt": "2025-01-10T12:30:00Z"
                                          }
                                        ],
                                        "pagination": {
                                          "currentPage": 1,
                                          "pageSize": 10,
                                          "totalElements": 45,
                                          "totalPages": 5,
                                          "hasNext": true,
                                          "hasPrevious": false
                                        }
                                      },
                                      "timestamp": "2025-01-15T00:00:00Z"
                                    }
                                    """
                            )))
    })
    @GetMapping
    ResponseEntity<? extends BaseResponse> getTradeHistory(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Parameter(description = "거래 내역 조회 조건") @ModelAttribute TradeHistoryRequest request
    );


    @Operation(summary = "특정 타입 거래 내역 목록 조회", description = "사용자의 특정 타입의 거래 내역을 필터링하여 페이지네이션으로 조회합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "거래 내역 조회 성공",
                    content = @Content(schema = @Schema(implementation = BaseResponse.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "code": "TRADE_LIST_SUCCESS",
                                      "message": "거래 내역을 성공적으로 조회했습니다.",
                                      "status": 200,
                                      "data": {
                                        "trades": [
                                          {
                                            "tradeId": 201,
                                            "userId": 1001,
                                            "title": "허니버터칩",
                                            "price": 20000,
                                            "tradeType": "ITEM",
                                            "createdAt": "2025-01-12T09:00:00Z"
                                          }
                                        ],
                                        "pagination": {
                                          "currentPage": 1,
                                          "pageSize": 10,
                                          "totalElements": 12,
                                          "totalPages": 2,
                                          "hasNext": true,
                                          "hasPrevious": false
                                        }
                                      },
                                      "timestamp": "2025-01-15T00:00:00Z"
                                    }
                                    """
                            ))),
            @ApiResponse(responseCode = "400", description = "잘못된 거래 타입",
                    content = @Content(schema = @Schema(implementation = BaseResponse.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "code": "INVALID_TRADE_TYPE",
                                      "message": "거래 타입은 ADVERTISEMENT, ITEM, MANITO, QUIZ 중 하나여야 합니다.",
                                      "status": 400,
                                      "timestamp": "2025-01-15T12:00:00Z"
                                    }
                                    """
                            )))
    })
    @GetMapping("/{tradeType}")
    ResponseEntity<? extends BaseResponse> getTradeHistoryByType(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Parameter(name = "tradeType", in = ParameterIn.PATH, required = true,
                    description = "거래 타입 (ADVERTISEMENT, ITEM, MANITO, QUIZ)") @PathVariable TradeType tradeType,
            @Parameter(description = "거래 내역 조회 조건") @ModelAttribute TradeHistoryRequest request
    );
}
