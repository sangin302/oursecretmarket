package com.a306.osm.domain.faq.controller;

import com.a306.osm.domain.faq.dto.request.ChatbotRequest;
import com.a306.osm.global.dto.response.BaseResponse;
import com.a306.osm.global.dto.response.SuccessResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

@Tag(name = "FAQ", description = "FAQ 관련 API")
public interface FaqApi {


    @Operation(summary = "챗봇 질문", description = "사용자의 질문에 대해 GPT-4o-mini 모델을 활용한 AI 챗봇이 우비장 플랫폼 관련 답변을 제공합니다. 인증 없이 사용 가능합니다.")
    @SecurityRequirement(name = "")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "챗봇 응답 성공",
                    content = @Content(schema = @Schema(implementation = SuccessResponse.class))),
            @ApiResponse(responseCode = "400", description = "잘못된 요청"),
            @ApiResponse(responseCode = "500", description = "챗봇 서비스 오류")
    })
    ResponseEntity<? extends BaseResponse> askChatbot(ChatbotRequest request);
}