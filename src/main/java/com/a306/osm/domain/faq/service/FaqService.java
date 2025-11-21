package com.a306.osm.domain.faq.service;

import com.a306.osm.domain.faq.dto.response.ChatbotResponse;

public interface FaqService {

    ChatbotResponse askChatbot(String question);
}