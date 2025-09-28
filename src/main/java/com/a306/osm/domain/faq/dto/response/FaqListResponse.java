package com.a306.osm.domain.faq.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "FAQ 목록 응답")
public class FaqListResponse {

    @Schema(description = "FAQ 목록")
    private List<FaqResponse> faqs;
}