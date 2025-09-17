package com.a306.osm.domain.contenttest.controller;

import com.a306.osm.domain.contenttest.dto.request.ContentTestRequest;
import com.a306.osm.domain.contenttest.dto.response.ContentTestResponse;
import com.a306.osm.global.config.swagger.annotation.ApiInternalServerError;
import com.a306.osm.global.dto.response.BaseResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;

@Tag(name = "ContentTest API", description = "콘텐츠 필터링 테스트 API")
public interface ContentTestApi {

    @Operation(
            summary = "콘텐츠 필터링 테스트",
            description = "FastAPI 서버와의 통신을 테스트하기 위한 임시 엔드포인트입니다.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "필터링 테스트 성공",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = ContentTestResponse.class)))
            }
    )
    @ApiInternalServerError
    ResponseEntity<? extends BaseResponse> filterContent(@Valid @RequestBody ContentTestRequest request);
}