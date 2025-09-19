package com.a306.osm.domain.trade.controller;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.trade.dto.response.PurchasesHistoryResponse;
import com.a306.osm.domain.trade.dto.response.SalesHistoryResponse;
import com.a306.osm.domain.trade.dto.response.TradeDetailResponse;
import com.a306.osm.domain.trade.dto.response.TradeStatisticsApiResponse;
import com.a306.osm.global.config.swagger.annotation.ApiInternalServerError;
import com.a306.osm.global.config.swagger.annotation.ApiUnauthorizedError;
import com.a306.osm.global.dto.response.BaseResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@ApiUnauthorizedError
@ApiInternalServerError
@Tag(name = "거래 API", description = "판매/구매 내역 및 거래 통계 관련 API")
public interface TradeApi {

    @Operation(summary = "판매 내역 조회", description = "사용자의 판매 내역을 페이지네이션으로 조회합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "판매 내역 조회 성공",
                    content = @Content(schema = @Schema(implementation = SalesHistoryResponse.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "code": "SALES_HISTORY_SUCCESS",
                                      "message": "판매 내역 조회가 완료되었습니다.",
                                      "status": 200,
                                      "data": {
                                        "sales": [
                                          {
                                            "productId": 5001,
                                            "productName": "거래 내역 #5001",
                                            "productPrice": 15000,
                                            "productImageUrl": [],
                                            "completedAt": "2025-01-01T10:00:00Z",
                                            "deposits": []
                                          }
                                        ],
                                        "pagination": {
                                          "currentPage": 1,
                                          "pageSize": 20,
                                          "totalElements": 150,
                                          "totalPages": 8,
                                          "hasNext": true,
                                          "hasPrevious": false
                                        }
                                      },
                                      "timestamp": "2025-01-01T00:00:00Z"
                                    }
                                    """))),
    })

    @GetMapping("/sales")
    ResponseEntity<? extends BaseResponse> getSalesHistory(
            @Parameter(description = "페이지 번호", example = "1") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "페이지 크기", example = "20") @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal CustomUserDetails userDetails
    );

    @Operation(summary = "구매 내역 조회", description = "사용자의 구매 내역을 페이지네이션으로 조회합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "구매 내역 조회 성공",
                    content = @Content(schema = @Schema(implementation = PurchasesHistoryResponse.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "code": "PURCHASES_HISTORY_SUCCESS",
                                      "message": "구매 내역 조회가 완료되었습니다.",
                                      "status": 200,
                                      "data": {
                                        "purchases": [
                                          {
                                            "depositId": 5002,
                                            "price": 15000,
                                            "boolProcessed": true,
                                            "createdAt": "2024-12-31T15:00:00Z",
                                            "processedAt": "2025-01-01T10:00:00Z",
                                            "productId": 5002,
                                            "productName": "거래 내역 #5002",
                                            "productImageUrl": [],
                                            "sellerId": 0
                                          }
                                        ],
                                        "pagination": {
                                          "currentPage": 1,
                                          "pageSize": 20,
                                          "totalElements": 75,
                                          "totalPages": 4,
                                          "hasNext": true,
                                          "hasPrevious": false
                                        }
                                      },
                                      "timestamp": "2025-01-01T00:00:00Z"
                                    }
                                    """))),
    })

    @GetMapping("/purchases")
    ResponseEntity<? extends BaseResponse> getPurchasesHistory(
            @Parameter(description = "페이지 번호", example = "1") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "페이지 크기", example = "20") @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal CustomUserDetails userDetails
    );

    @Operation(summary = "거래 상세 조회", description = "특정 거래의 상세 정보를 조회합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "거래 상세 조회 성공",
                    content = @Content(schema = @Schema(implementation = TradeDetailResponse.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "code": "TRADE_DETAIL_SUCCESS",
                                      "message": "거래 상세 조회가 완료되었습니다.",
                                      "status": 200,
                                      "data": {
                                        "id": 5001,
                                        "price": 15000,
                                        "type": "상품 거래",
                                        "createdAt": "2024-12-31T15:00:00Z",
                                        "updatedAt": "2025-01-01T10:00:00Z",
                                        "userId": 1002,
                                        "product": null,
                                        "deposit": null,
                                        "participants": null
                                      },
                                      "timestamp": "2025-01-01T00:00:00Z"
                                    }
                                    """))),
            @ApiResponse(responseCode = "403", description = "접근 권한 없음",
                    content = @Content(schema = @Schema(implementation = BaseResponse.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "code": "TRADE_ACCESS_DENIED",
                                      "message": "해당 거래에 대한 권한이 없습니다."
                                    }
                                    """))),
            @ApiResponse(responseCode = "404", description = "거래를 찾을 수 없음",
                    content = @Content(schema = @Schema(implementation = BaseResponse.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "code": "TRADE_NOT_FOUND",
                                      "message": "요청한 거래를 찾을 수 없습니다."
                                    }
                                    """)))
    })

    @GetMapping("/{tradeId}")
    ResponseEntity<? extends BaseResponse> getTradeDetail(
            @Parameter(description = "거래 ID", example = "1") @PathVariable Integer tradeId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    );

    @Operation(summary = "거래 통계 조회", description = "사용자의 거래 통계 정보를 조회합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "거래 통계 조회 성공",
                    content = @Content(schema = @Schema(implementation = TradeStatisticsApiResponse.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "code": "TRADE_STATISTICS_API_SUCCESS",
                                      "message": "거래 통계 조회가 완료되었습니다.",
                                      "status": 200,
                                      "data": {
                                        "summary": {
                                          "totalTrades": 48,
                                          "totalVolume": 720000,
                                          "averagePrice": 15000,
                                          "completionRate": 85.4
                                        },
                                        "byType": [
                                          {
                                            "type": "ITEM",
                                            "count": 35,
                                            "volume": 525000,
                                            "averagePrice": 15000
                                          },
                                          {
                                            "type": "MANITO",
                                            "count": 13,
                                            "volume": 195000,
                                            "averagePrice": 15000
                                          }
                                        ],
                                        "byCategory": [
                                          {
                                            "category": "BOOKS",
                                            "count": 18,
                                            "volume": 270000,
                                            "averagePrice": 15000
                                          },
                                          {
                                            "category": "STATIONERY",
                                            "count": 12,
                                            "volume": 180000,
                                            "averagePrice": 15000
                                          },
                                          {
                                            "category": "CLOTHING",
                                            "count": 8,
                                            "volume": 120000,
                                            "averagePrice": 15000
                                          },
                                          {
                                            "category": "OTHERS",
                                            "count": 10,
                                            "volume": 150000,
                                            "averagePrice": 15000
                                          }
                                        ],
                                        "timeline": [
                                          {
                                            "date": "2024-12-25",
                                            "count": 8,
                                            "volume": 120000
                                          },
                                          {
                                            "date": "2024-12-26",
                                            "count": 12,
                                            "volume": 180000
                                          },
                                          {
                                            "date": "2024-12-27",
                                            "count": 15,
                                            "volume": 225000
                                          },
                                          {
                                            "date": "2024-12-28",
                                            "count": 13,
                                            "volume": 195000
                                          }
                                        ],
                                        "priceDistribution": [
                                          {
                                            "range": "10,000원 미만",
                                            "count": 8,
                                            "percentage": 16.7
                                          },
                                          {
                                            "range": "10,000원 ~ 20,000원",
                                            "count": 28,
                                            "percentage": 58.3
                                          },
                                          {
                                            "range": "20,000원 ~ 30,000원",
                                            "count": 10,
                                            "percentage": 20.8
                                          },
                                          {
                                            "range": "30,000원 이상",
                                            "count": 2,
                                            "percentage": 4.2
                                          }
                                        ]
                                      },
                                      "timestamp": "2025-01-01T00:00:00Z"
                                    }
                                    """))),
            @ApiResponse(responseCode = "400", description = "잘못된 요청",
                    content = @Content(schema = @Schema(implementation = BaseResponse.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "code": "INVALID_PERIOD",
                                      "message": "유효하지 않은 조회 기간입니다. (DAILY, WEEKLY, MONTHLY, ALL)"
                                    }
                                    """)))
    })

    @GetMapping("/statistics")
    ResponseEntity<? extends BaseResponse> getTradeStatistics(
            @Parameter(description = "조회 기간", example = "MONTHLY") @RequestParam(required = false) String period,
            @Parameter(description = "거래 타입", example = "ITEM") @RequestParam(required = false) String type,
            @Parameter(description = "상품 카테고리", example = "BOOKS") @RequestParam(required = false) String category,
            @AuthenticationPrincipal CustomUserDetails userDetails
    );
}
