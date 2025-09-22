package com.a306.osm.domain.news.controller;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.news.dto.request.NewsListRequest;
import com.a306.osm.domain.news.dto.response.NewsListResponse;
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
}
