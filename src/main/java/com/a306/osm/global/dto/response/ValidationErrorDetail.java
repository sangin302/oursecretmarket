package com.a306.osm.global.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ValidationErrorDetail(
    String field,
    String rejectedValue,
    String code,
    String reason
) {
}
