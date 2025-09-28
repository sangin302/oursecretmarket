package com.a306.osm.domain.school.controller;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.school.dto.response.SchoolRankResponse;
import com.a306.osm.global.config.swagger.annotation.ApiInternalServerError;
import com.a306.osm.global.config.swagger.annotation.ApiUnauthorizedError;
import com.a306.osm.global.dto.response.BaseResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;

@Tag(name = "School", description = "학교 관련 API")
public interface SchoolApi {

    @Operation(
            summary = "학교 순위 조회",
            description = "총 세금 기준으로 상위 10개 학교 순위를 조회합니다.",
            security = @SecurityRequirement(name = "BearerAuthentication")
    )
    @ApiResponse(
            responseCode = "200",
            description = "학교 순위 조회 성공",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = SchoolRankResponse.class),
                    examples = @ExampleObject(
                            name = "학교 순위 조회 성공",
                            value = """
                                    {
                                      "code": "SCHOOL_RANK_SEARCH_SUCCESS",
                                      "message": "검색된 학교 순위 목록입니다",
                                      "status": 200,
                                      "timestamp": "2025-09-07T12:20:00Z",
                                      "data": {
                                        "items": [
                                          {
                                            "schoolId": 1,
                                            "name": "가락고등학교",
                                            "city": "서울특별시",
                                            "totalTax": 67300
                                          },
                                          {
                                            "schoolId": 202,
                                            "name": "영일고등학교",
                                            "city": "서울특별시",
                                            "totalTax": 25300
                                          },
                                          {
                                            "schoolId": 301,
                                            "name": "영일중학교",
                                            "city": "서울특별시",
                                            "totalTax": 17300
                                          }
                                        ]
                                      }
                                    }
                                    """)
            )
    )
    @ApiUnauthorizedError
    @ApiInternalServerError
    @GetMapping("/rank")
    ResponseEntity<? extends BaseResponse> getSchoolRanking(
            @AuthenticationPrincipal CustomUserDetails userDetails
    );
}
