package com.a306.osm.domain.faq.controller.impl;

import com.a306.osm.domain.faq.controller.FaqApi;
import com.a306.osm.domain.faq.dto.request.ChatbotRequest;
import com.a306.osm.domain.faq.dto.response.ChatbotResponse;
import com.a306.osm.domain.faq.service.FaqService;
import com.a306.osm.global.constants.SuccessCode;
import com.a306.osm.global.dto.response.ApiResponseFactory;
import com.a306.osm.global.dto.response.BaseResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/faq")
@RequiredArgsConstructor
public class FaqController implements FaqApi {

    private final FaqService faqService;


    @Override
    @PostMapping("/chatbot")
    public ResponseEntity<? extends BaseResponse> askChatbot(@Valid @RequestBody ChatbotRequest request) {
        ChatbotResponse response = faqService.askChatbot(request.getQuestion());
        return ApiResponseFactory.success(SuccessCode.CHATBOT_RESPONSE_SUCCESS, response);
    }

}