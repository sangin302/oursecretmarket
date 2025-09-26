package com.a306.osm.domain.faq.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "챗봇 질문 요청")
public class ChatbotRequest {

    @NotBlank(message = "질문을 입력해주세요.")
    @Schema(description = "사용자 질문", example = "우비장은 어떤 프로그램인가요?", required = true)
    private String question;
}