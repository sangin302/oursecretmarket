package com.a306.osm.domain.trade.controller;

import com.a306.osm.domain.trade.dto.response.TradeHistoryListResponse;
import com.a306.osm.domain.trade.dto.response.TradeHistoryResponse;
import com.a306.osm.domain.trade.dto.response.TradeStatisticsResponse;
import com.a306.osm.domain.trade.entity.TradeType;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Tag(name = "거래 내역 API", description = "거래 내역 조회 및 통계 관련 API")
public interface TradeHistoryApi {

    @Operation(summary = "내 거래 내역 조회", description = "사용자의 거래 내역을 페이지네이션으로 조회합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "거래 내역 조회 성공",
                    content = @Content(schema = @Schema(implementation = TradeHistoryListResponse.class),
                    examples = @ExampleObject(value = """
                        {
                          "code": "SUCCESS",
                          "message": "요청이 성공적으로 처리되었습니다.",
                          "data": {
                            "tradeHistories": [
                              {
                                "id": 1,
                                "price": 50000,
                                "tradeType": "ITEM",
                                "tradeTypeDescription": "아이템",
                                "userId": 1,
                                "productId": 1,
                                "depositId": 1,
                                "createdAt": "2024-01-15T10:30:00Z",
                                "productInfo": {
                                  "productId": 1,
                                  "name": "아이폰 13",
                                  "imageUrl": "https://example.com/image.jpg"
                                }
                              }
                            ],
                            "pagination": {
                              "currentPage": 1,
                              "pageSize": 20,
                              "totalElements": 1,
                              "totalPages": 1,
                              "hasPrevious": false,
                              "hasNext": false
                            }
                          }
                        }
                        """))),
            @ApiResponse(responseCode = "400", description = "잘못된 요청",
                    content = @Content(schema = @Schema(implementation = BaseResponse.class),
                    examples = @ExampleObject(value = """
                        {
                          "code": "INVALID_DATE_RANGE",
                          "message": "시작 일시는 종료 일시보다 이전이어야 합니다."
                        }
                        """))),
    })
    @ApiUnauthorizedError
    @ApiInternalServerError
    @GetMapping("/my")
    ResponseEntity<BaseResponse<TradeHistoryListResponse>> getMyTradeHistories(
            @Parameter(description = "페이지 번호", example = "1") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "페이지 크기", example = "20") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "거래 타입 필터", example = "ITEM") @RequestParam(required = false) TradeType type,
            @Parameter(description = "시작 일시 (yyyy-MM-dd)", example = "2024-01-01") @RequestParam(required = false) String startDate,
            @Parameter(description = "종료 일시 (yyyy-MM-dd)", example = "2024-12-31") @RequestParam(required = false) String endDate
    );

    @Operation(summary = "거래 내역 상세 조회", description = "특정 거래 내역의 상세 정보를 조회합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "거래 내역 상세 조회 성공",
                    content = @Content(schema = @Schema(implementation = TradeHistoryResponse.class),
                    examples = @ExampleObject(value = """
                        {
                          "code": "SUCCESS",
                          "message": "요청이 성공적으로 처리되었습니다.",
                          "data": {
                            "id": 1,
                            "price": 50000,
                            "tradeType": "ITEM",
                            "tradeTypeDescription": "아이템",
                            "userId": 1,
                            "productId": 1,
                            "depositId": 1,
                            "createdAt": "2024-01-15T10:30:00Z",
                            "productInfo": {
                              "productId": 1,
                              "name": "아이폰 13",
                              "imageUrl": "https://example.com/image.jpg"
                            }
                          }
                        }
                        """))),
            @ApiResponse(responseCode = "403", description = "접근 권한 없음",
                    content = @Content(schema = @Schema(implementation = BaseResponse.class),
                    examples = @ExampleObject(value = """
                        {
                          "code": "TRADE_HISTORY_ACCESS_DENIED",
                          "message": "해당 거래 내역에 대한 권한이 없습니다."
                        }
                        """))),
            @ApiResponse(responseCode = "404", description = "거래 내역을 찾을 수 없음",
                    content = @Content(schema = @Schema(implementation = BaseResponse.class),
                    examples = @ExampleObject(value = """
                        {
                          "code": "TRADE_HISTORY_NOT_FOUND",
                          "message": "요청한 거래 내역을 찾을 수 없습니다."
                        }
                        """)))
    })
    @ApiUnauthorizedError
    @ApiInternalServerError
    @GetMapping("/{tradeHistoryId}")
    ResponseEntity<BaseResponse<TradeHistoryResponse>> getTradeHistoryDetail(
            @Parameter(description = "거래 내역 ID", example = "1") @PathVariable Long tradeHistoryId
    );

    @Operation(summary = "거래 통계 조회", description = "사용자의 거래 통계 정보를 조회합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "거래 통계 조회 성공",
                    content = @Content(schema = @Schema(implementation = TradeStatisticsResponse.class),
                    examples = @ExampleObject(value = """
                        {
                          "code": "SUCCESS",
                          "message": "요청이 성공적으로 처리되었습니다.",
                          "data": {
                            "totalIncome": 150000,
                            "totalExpense": 80000,
                            "netAmount": 70000,
                            "totalTransactions": 25,
                            "period": "month",
                            "tradeTypeStatistics": [
                              {
                                "tradeType": "ITEM",
                                "description": "아이템",
                                "income": 100000,
                                "expense": 50000,
                                "transactionCount": 15
                              }
                            ]
                          }
                        }
                        """))),
            @ApiResponse(responseCode = "400", description = "잘못된 요청",
                    content = @Content(schema = @Schema(implementation = BaseResponse.class),
                    examples = @ExampleObject(value = """
                        {
                          "code": "INVALID_PERIOD_FORMAT",
                          "message": "올바르지 않은 조회 기간입니다. (day, week, month, year)"
                        }
                        """)))
    })
    @ApiUnauthorizedError
    @ApiInternalServerError
    @GetMapping("/statistics")
    ResponseEntity<BaseResponse<TradeStatisticsResponse>> getTradeStatistics(
            @Parameter(description = "조회 기간", example = "month") @RequestParam(required = false) String period,
            @Parameter(description = "거래 타입 필터", example = "ITEM") @RequestParam(required = false) TradeType type,
            @Parameter(description = "시작 일시 (yyyy-MM-dd)", example = "2024-01-01") @RequestParam(required = false) String startDate,
            @Parameter(description = "종료 일시 (yyyy-MM-dd)", example = "2024-12-31") @RequestParam(required = false) String endDate
    );
}