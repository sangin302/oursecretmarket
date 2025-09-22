package com.a306.osm.domain.news.controller;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.news.dto.request.NewsListRequest;
import com.a306.osm.domain.news.dto.response.FavoritesNewsResponse;
import com.a306.osm.domain.news.dto.response.NewsListResponse;
import com.a306.osm.domain.news.dto.response.RecentNewsResponse;
import com.a306.osm.global.config.swagger.annotation.ApiInternalServerError;
import com.a306.osm.global.config.swagger.annotation.ApiUnauthorizedError;
import com.a306.osm.global.dto.response.BaseResponse;
import com.a306.osm.global.dto.response.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;

@ApiUnauthorizedError // 401 에러 처리
@ApiInternalServerError // 500 에러 처리
@Tag(name = "News API", description = "뉴스 관련 API")
public interface NewsApi {

    @Operation(
            summary = "전체 뉴스 목록 조회",
            description = "전체 뉴스 목록을 페이지네이션으로 조회합니다.",
            security = @SecurityRequirement(name = "BearerAuthentication"),
            responses = {
                    @ApiResponse(responseCode = "200", description = "뉴스 목록 조회 성공",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = NewsListResponse.class),
                                    examples = @ExampleObject(name = "NewsListSuccess",
                                            summary = "뉴스 목록 조회 성공 예시", value = """
                                            {
                                              "code": "NEWS_SEARCH_SUCCESS",
                                              "message": "뉴스 제공이 완료되었습니다.",
                                              "status": 200,
                                              "data": {
                                                "content": [
                                                  {
                                                    "id": 101,
                                                    "title": "2025년 경제 성장률 전망 발표",
                                                    "summary": "올해 경제 성장률이 3.2%로 예상된다고 정부가 발표했습니다.",
                                                    "category": "ECONOMIES",
                                                    "newsDate": "2025-01-01T00:00:00Z",
                                                    "newsUrl": "https://news.example.com/article/101",
                                                    "imageUrl": "https://news.image.com/as12V5Fza",
                                                    "createdAt": "2025-01-01T09:00:00Z"
                                                  }
                                                ],
                                                "pageable": {
                                                  "pageNumber": 0,
                                                  "pageSize": 20,
                                                  "sort": {
                                                    "empty": true,
                                                    "sorted": false,
                                                    "unsorted": true
                                                  },
                                                  "offset": 0,
                                                  "paged": true,
                                                  "unpaged": false
                                                },
                                                "last": false,
                                                "totalPages": 10,
                                                "totalElements": 200,
                                                "first": true,
                                                "size": 20,
                                                "number": 0,
                                                "sort": {
                                                  "empty": true,
                                                  "sorted": false,
                                                  "unsorted": true
                                                },
                                                "numberOfElements": 20,
                                                "empty": false
                                              },
                                              "timestamp": "2025-01-01T10:00:00Z"
                                            }
                                            """))),
                    @ApiResponse(responseCode = "400", description = "입력값 유효성 검증 실패",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = ErrorResponse.class),
                                    examples = @ExampleObject(name = "NewsListValidationFail",
                                            summary = "뉴스 목록 조회 유효성 검증 실패 예시", value = """
                                            {
                                              "code": "VALIDATION_FAILED",
                                              "message": "입력값이 유효하지 않습니다.",
                                              "status": 400,
                                              "timestamp": "2025-01-01T00:00:00Z",
                                              "data": {
                                                "path": "/api/news",
                                                "errors": [
                                                  {
                                                    "field": "page",
                                                    "code": "PAGE_TOO_SMALL",
                                                    "reason": "페이지 번호는 1보다 작을 수 없습니다.",
                                                    "rejectedValue": 0
                                                  }
                                                ]
                                              }
                                            }
                                            """)))
            }
    )
    ResponseEntity<? extends BaseResponse> getAllNewsList(
            @Parameter(description = "뉴스 목록 조회 조건 (페이지, 크기)")
            @Valid NewsListRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    );

    @Operation(
            summary = "카테고리별 뉴스 목록 조회",
            description = "특정 카테고리의 뉴스 목록을 페이지네이션으로 조회합니다.",
            security = @SecurityRequirement(name = "BearerAuthentication"),
            responses = {
                    @ApiResponse(responseCode = "200", description = "뉴스 목록 조회 성공",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = NewsListResponse.class),
                                    examples = @ExampleObject(name = "NewsListCategorySuccess",
                                            summary = "카테고리별 뉴스 목록 조회 성공 예시", value = """
                                            {
                                              "code": "NEWS_SEARCH_SUCCESS",
                                              "message": "카테고리에 대한 뉴스 제공이 완료되었습니다.",
                                              "status": 200,
                                              "data": {
                                                "content": [
                                                  {
                                                    "id": 101,
                                                    "title": "2025년 경제 성장률 전망 발표",
                                                    "summary": "올해 경제 성장률이 3.2%로 예상된다고 정부가 발표했습니다.",
                                                    "category": "ECONOMIES",
                                                    "newsDate": "2025-01-01T00:00:00Z",
                                                    "newsUrl": "https://news.example.com/article/101",
                                                    "imageUrl": "https://news.image.com/as12V5Fza",
                                                    "createdAt": "2025-01-01T09:00:00Z"
                                                  }
                                                ],
                                                "pageable": {
                                                  "pageNumber": 0,
                                                  "pageSize": 20,
                                                  "sort": {
                                                    "empty": true,
                                                    "sorted": false,
                                                    "unsorted": true
                                                  },
                                                  "offset": 0,
                                                  "paged": true,
                                                  "unpaged": false
                                                },
                                                "last": false,
                                                "totalPages": 10,
                                                "totalElements": 200,
                                                "first": true,
                                                "size": 20,
                                                "number": 0,
                                                "sort": {
                                                  "empty": true,
                                                  "sorted": false,
                                                  "unsorted": true
                                                },
                                                "numberOfElements": 20,
                                                "empty": false
                                              },
                                              "timestamp": "2025-01-01T10:00:00Z"
                                            }
                                            """))),
                    @ApiResponse(responseCode = "400", description = "입력값 유효성 검증 실패",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = ErrorResponse.class),
                                    examples = @ExampleObject(name = "NewsListCategoryValidationFail",
                                            summary = "카테고리별 뉴스 목록 조회 유효성 검증 실패 예시", value = """
                                            {
                                              "code": "VALIDATION_FAILED",
                                              "message": "입력값이 유효하지 않습니다.",
                                              "status": 400,
                                              "timestamp": "2025-01-01T00:00:00Z",
                                              "data": {
                                                "path": "/api/news/INVALID_CATEGORY",
                                                "errors": [
                                                  {
                                                    "field": "category",
                                                    "code": "NEWS_CATEGORY_INVALID",
                                                    "reason": "유효하지 않은 카테고리입니다.",
                                                    "rejectedValue": "INVALID_CATEGORY"
                                                  }
                                                ]
                                              }
                                            }
                                            """)))
            }
    )
    ResponseEntity<? extends BaseResponse> getNewsListByCategory(
            @Parameter(description = "뉴스 카테고리", required = true,
                    examples = {
                            @ExampleObject(name = "SECURITIES", value = "SECURITIES"),
                            @ExampleObject(name = "REAL_ESTATES", value = "REAL_ESTATES"),
                            @ExampleObject(name = "ECONOMIES", value = "ECONOMIES")
                    })
            String category,
            @Parameter(description = "뉴스 목록 조회 조건 (페이지, 크기)")
            @Valid NewsListRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    );

    @Operation(
            summary = "최근 뉴스 조회",
            description = "오늘 날짜의 최근 뉴스를 조회합니다. 카테고리 미지정시 각 카테고리별 2개씩, 카테고리 지정시 해당 카테고리 6개를 조회합니다.",
            security = @SecurityRequirement(name = "BearerAuthentication"),
            responses = {
                    @ApiResponse(responseCode = "200", description = "최근 뉴스 조회 성공",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = RecentNewsResponse.class),
                                    examples = @ExampleObject(name = "RecentNewsSuccess",
                                            summary = "최근 뉴스 조회 성공 예시", value = """
                                            {
                                              "code": "RECENT_NEWS_SUCCESS",
                                              "message": "6개의 오늘 경제/금융 뉴스 제공이 완료되었습니다.",
                                              "status": 200,
                                              "data": [
                                                {
                                                  "id": 105,
                                                  "title": "디지털 화폐 도입 논의 본격화",
                                                  "summary": "정부가 중앙은행 디지털화폐(CBDC) 도입을 위한 본격적인 연구에 착수했습니다.",
                                                  "category": "SECURITIES",
                                                  "newsDate": "2025-01-01T00:00:00",
                                                  "newsUrl": "https://news.example.com/article/105",
                                                  "imageUrl": "https://news.image.com/as12V5Fza",
                                                  "createdAt": "2025-01-01T11:00:00Z"
                                                },
                                                {
                                                  "id": 108,
                                                  "title": "부동산 시장 안정화 정책 발표",
                                                  "summary": "정부가 부동산 시장 안정을 위한 새로운 정책을 발표했습니다.",
                                                  "category": "SECURITIES",
                                                  "newsDate": "2025-01-01T00:00:00",
                                                  "newsUrl": "https://news.example.com/article/108",
                                                  "imageUrl": "https://news.image.com/as12V5Fzadfs2",
                                                  "createdAt": "2025-01-01T11:00:00Z"
                                                },
                                                {
                                                  "id": 112,
                                                  "title": "신재생에너지 투자 확대",
                                                  "summary": "올해 신재생에너지 분야 투자가 크게 늘어날 전망입니다.",
                                                  "category": "ECONOMIES",
                                                  "newsDate": "2025-01-01T00:00:00",
                                                  "newsUrl": "https://news.example.com/article/112",
                                                  "imageUrl": "https://news.image.com/as12V5Fzfxa",
                                                  "createdAt": "2024-12-29T10:30:00Z"
                                                },
                                                {
                                                  "id": 114,
                                                  "title": "경제 지수 급등",
                                                  "summary": "올해 경제가 급격하게 좋아질 전망입니다.",
                                                  "category": "ECONOMIES",
                                                  "newsDate": "2025-01-01T00:00:00",
                                                  "newsUrl": "https://news.example.com/article/114",
                                                  "imageUrl": "https://news.image.com/as12sdgV5Fza",
                                                  "createdAt": "2025-01-01T11:00:00Z"
                                                },
                                                {
                                                  "id": 116,
                                                  "title": "부동산 시장 안정화 정책 발표",
                                                  "summary": "정부가 부동산 시장 안정화를 위한 새로운 정책을 발표했습니다.",
                                                  "category": "REAL_ESTATES",
                                                  "newsDate": "2025-01-01T00:00:00",
                                                  "newsUrl": "https://news.example.com/article/116",
                                                  "imageUrl": "https://news.image.com/as12V5h43Fza",
                                                  "createdAt": "2025-01-01T11:00:00Z"
                                                },
                                                {
                                                  "id": 118,
                                                  "title": "강남구 비롯한 5개 구, 토지매각 규제 해제..",
                                                  "summary": "올해 5개의 구에 토지 매각 규제가 대대적으로 해제됩니다.",
                                                  "category": "REAL_ESTATES",
                                                  "newsDate": "2025-01-01T00:00:00",
                                                  "newsUrl": "https://news.example.com/article/118",
                                                  "imageUrl": "https://news.image.com/as12V2537j5Fza",
                                                  "createdAt": "2025-01-01T11:00:00Z"
                                                }
                                              ],
                                              "timestamp": "2025-01-01T00:00:00Z"
                                            }
                                            """))),
                    @ApiResponse(responseCode = "404", description = "뉴스가 존재하지 않음",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = ErrorResponse.class),
                                    examples = @ExampleObject(name = "NewsNotFound",
                                            summary = "뉴스 없음 예시", value = """
                                            {
                                              "code": "NEWS_NOT_FOUND",
                                              "message": "뉴스가 존재하지 않습니다.",
                                              "status": 404,
                                              "timestamp": "2025-01-01T00:00:00Z"
                                            }
                                            """))),
                    @ApiResponse(responseCode = "400", description = "유효하지 않은 카테고리",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = ErrorResponse.class),
                                    examples = @ExampleObject(name = "InvalidCategory",
                                            summary = "유효하지 않은 카테고리 예시", value = """
                                            {
                                              "code": "CATEGORY_INVALID",
                                              "message": "유효하지 않은 카테고리입니다.",
                                              "status": 400,
                                              "timestamp": "2025-01-01T00:00:00Z"
                                            }
                                            """)))
            }
    )
    ResponseEntity<? extends BaseResponse> getRecentNews(
            @Parameter(description = "뉴스 카테고리 (선택사항)", required = false,
                    examples = {
                            @ExampleObject(name = "SECURITIES", value = "SECURITIES"),
                            @ExampleObject(name = "REAL_ESTATES", value = "REAL_ESTATES"),
                            @ExampleObject(name = "ECONOMIES", value = "ECONOMIES")
                    })
            String category,
            @AuthenticationPrincipal CustomUserDetails userDetails
    );

    @Operation(
            summary = "즐겨찾기 뉴스 조회",
            description = "즐겨찾기 뉴스 목록을 조회합니다.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(
            responseCode = "200",
            description = "즐겨찾기 뉴스 조회 성공",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = FavoritesNewsResponse.class),
                    examples = @ExampleObject(
                            name = "즐겨찾기 뉴스 조회 성공",
                            value = """
                                    {
                                      "code": "FAVORITES_SEARCH_SUCCESS",
                                      "message": "뉴스 즐겨찾기 목록 조회가 완료되었습니다.",
                                      "status": 200,
                                      "data": [
                                        {
                                          "id": 105,
                                          "title": "디지털 화폐 도입 논의 본격화",
                                          "newsDate": "2025-01-01T00:00:00",
                                          "newsUrl": "https://news.example.com/article/105",
                                          "imageUrl": "https://news.image.com/as12V5Fza"
                                        },
                                        {
                                          "id": 108,
                                          "title": "부동산 시장 안정화 정책 발표",
                                          "newsDate": "2024-12-30T00:00:00",
                                          "newsUrl": "https://news.example.com/article/108",
                                          "imageUrl": "https://news.image.com/as12V5Fza"
                                        }
                                      ],
                                      "timestamp": "2025-01-01T00:00:00Z"
                                    }
                                    """)
            )
    )
    @GetMapping("/favorites")
    ResponseEntity<? extends BaseResponse> getFavoriteNews(
            @Parameter(description = "조회할 뉴스 ID 목록 (선택사항)", required = false)
            @RequestParam(required = false) List<Integer> ids,
            @AuthenticationPrincipal CustomUserDetails userDetails
    );
}
