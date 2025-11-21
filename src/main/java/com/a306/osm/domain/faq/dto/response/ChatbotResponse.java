package com.a306.osm.domain.faq.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "챗봇 응답")
public class ChatbotResponse {

    @Schema(description = "사용자 질문", example = "우비장은 어떤 프로그램인가요?")
    private String question;

    @Schema(description = "챗봇 답변", example = "우비장은 중고등학생을 위한 금융 교육 플랫폼입니다. 실제 경제 활동과 유사한 환경에서 가상화폐 '쌀'을 이용해 거래, 투자, 소비 등을 체험하며 경제 원리를 자연스럽게 학습할 수 있습니다.")
    private String answer;
}