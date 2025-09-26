package com.a306.osm.domain.faq.service.impl;

import com.a306.osm.domain.faq.dto.response.ChatbotResponse;
import com.a306.osm.domain.faq.service.ChatbotService;
import com.a306.osm.domain.faq.service.FaqService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
@Slf4j
public class FaqServiceImpl implements FaqService {

    private final ChatbotService chatbotService;

    @Autowired
    public FaqServiceImpl(ChatbotService chatbotService) {
        this.chatbotService = chatbotService;
    }


    @Override
    public ChatbotResponse askChatbot(String question) {
        String answer = chatbotService.generateAnswer(question);
        return new ChatbotResponse(question, answer);
    }
}