package com.a306.osm.domain.faq.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "FAQ 응답")
public class FaqResponse {

    @Schema(description = "질문", example = "우비장은 어떤 프로그램인가요?")
    private String question;

    @Schema(description = "답변", example = "우비장은 중고등학생을 위한 금융 교육 플랫폼입니다...")
    private String answer;
}