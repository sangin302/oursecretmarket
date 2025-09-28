package com.a306.osm.domain.faq.service.impl;

import com.a306.osm.domain.faq.service.ChatbotService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class ChatbotServiceImpl implements ChatbotService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${llm.api.key}")
    private String apiKey;

    public ChatbotServiceImpl(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    private static final String GMS_ENDPOINT = "https://gms.ssafy.io/gmsapi/api.openai.com/v1/chat/completions";

    @Override
    public String generateAnswer(String question) {
        if (apiKey == null || apiKey.isBlank()) {
            log.error("[FAQ] GMS_KEY not configured");
            return "죄송합니다. 챗봇 서비스 설정에 문제가 있습니다. 관리자에게 문의해주세요.";
        }

        try {
            String faqData = loadFaqData();
            String systemPrompt = createSystemPrompt(faqData);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setAccept(List.of(MediaType.APPLICATION_JSON));
            headers.setBearerAuth(apiKey);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "gpt-4o-mini");
            requestBody.put("temperature", 0.7);
            requestBody.put("max_tokens", 500);
            requestBody.put("messages", List.of(
                    Map.of("role", "system", "content", systemPrompt),
                    Map.of("role", "user", "content", question)
            ));

            HttpEntity<String> entity = new HttpEntity<>(
                objectMapper.writeValueAsString(requestBody), headers);

            ResponseEntity<String> response = restTemplate.postForEntity(
                    GMS_ENDPOINT, entity, String.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return extractAnswerFromResponse(response.getBody());
            }

            log.error("[FAQ] GMS call failed: status={}, body={}",
                response.getStatusCode(), response.getBody());
            return "죄송합니다. 현재 챗봇 서비스에 문제가 발생했습니다. 잠시 후 다시 시도해주세요.";

        } catch (Exception e) {
            log.error("[FAQ] GMS error: {}", e.toString(), e);
            return "죄송합니다. 현재 챗봇 서비스에 문제가 발생했습니다. 잠시 후 다시 시도해주세요.";
        }
    }

    private String loadFaqData() {
        Map<String, String> faqMap = getHardcodedFaqData();

        StringBuilder faqData = new StringBuilder();
        for (Map.Entry<String, String> entry : faqMap.entrySet()) {
            faqData.append("Q: ").append(entry.getKey()).append("\n");
            faqData.append("A: ").append(entry.getValue()).append("\n\n");
        }

        return faqData.toString();
    }

    private Map<String, String> getHardcodedFaqData() {
        Map<String, String> faqMap = new LinkedHashMap<>();

        faqMap.put("우비장은 어떤 프로그램인가요?",
            "우비장은 중고등학생을 위한 금융 교육 플랫폼입니다. 실제 경제 활동과 유사한 환경에서 가상화폐 '쌀'을 이용해 거래, 투자, 소비 등을 체험하며 경제 원리를 자연스럽게 학습할 수 있습니다. 퀴즈 형태의 재미있는 학습을 통해 실생활에서 필요한 금융 지식을 쌓아보세요!");

        faqMap.put("퀴즈는 어떤 문제가 출제되고, 무슨 의도인가요?",
            "퀴즈는 금융, 경제, 투자에 관한 기초부터 심화까지 다양한 문제가 출제됩니다. 예금, 적금, 주식, 채권, 인플레이션, 환율 등 실생활과 밀접한 경제 개념들을 다룹니다. 퀴즈의 목적은 어려운 경제 용어를 재미있게 학습하고, 정답을 맞힐 때마다 쌀을 획득하여 학습 동기를 부여하는 것입니다.");

        faqMap.put("장터는 어떻게 사용하나요?",
            "장터에서는 쌀을 이용해 다른 학생들과 물건을 사고팔 수 있습니다. 1) 판매: 내 물건을 사진과 설명과 함께 등록하고 가격을 정합니다. 2) 구매: 마음에 드는 상품에 희망 가격을 제시합니다. 3) 거래 성사: 판매자가 희망가를 승낙하면 거래가 완료됩니다. 실제 중고거래의 경험을 통해 가격 협상과 시장 경제 원리를 배울 수 있어요!");

        faqMap.put("마니또는 어떻게 사용하나요?",
            "마니또는 도움이 필요한 일을 다른 학생들에게 요청하는 서비스입니다. 과제 도움, 멘토링, 스터디 메이트 찾기 등을 쌀을 지불하고 요청할 수 있습니다. 1) 요청자: 도움이 필요한 내용과 기간, 보상(쌀)을 설정해 등록합니다. 2) 도움 제공자: 관심 있는 마니또에 지원합니다. 3) 매칭: 요청자가 적합한 사람을 선택해 마니또 활동이 시작됩니다.");

        faqMap.put("경제 뉴스는 무엇이고 왜 만들어졌나요?",
            "경제 뉴스는 학생들이 이해하기 쉽게 가공된 실시간 경제 정보입니다. 복잡한 경제 기사를 학생 눈높이에 맞춰 핵심만 요약하고, 일상생활에 미치는 영향을 설명합니다. 이를 통해 경제 흐름을 파악하고, 뉴스에 등장하는 경제 용어에 친숙해지며, 시사 상식을 기를 수 있습니다.");

        faqMap.put("쌀은 어떻게 얻을 수 있나요?",
            "쌀은 우비장의 가상화폐로, 다양한 방법으로 획득할 수 있습니다. 1) 퀴즈 정답: 매일 퀴즈를 풀고 정답을 맞히면 쌀을 얻습니다. 2) 장터 판매: 내 물건을 팔면 가격만큼 쌀을 받습니다. 3) 마니또 활동: 다른 학생을 도와주면 보상으로 쌀을 받습니다.");

        faqMap.put("쌀은 무엇에 사용할 수 있나요?",
            "쌀은 우비장 내에서 다양하게 활용할 수 있습니다. 1) 장터에서 원하는 물건 구매 2) 마니또 서비스 이용 (도움 요청) 3) 광고 등록으로 내 상품을 더 많은 사람에게 노출 4) 향후 추가될 다양한 서비스 이용. 실제 돈처럼 계획적으로 사용하며 소비 습관을 기를 수 있어요!");

        faqMap.put("광고는 어떤 기능인가요?",
            "광고는 내가 등록한 상품이나 마니또를 더 많은 사람들에게 노출시키는 유료 서비스입니다. 쌀을 지불하면 상품이 목록 상단에 표시되거나 하이라이트 처리되어 판매 확률이 높아집니다. 프리미엄, 베이직, 라이트 3가지 등급이 있으며, 등급이 높을수록 더 많은 노출 효과를 얻을 수 있습니다.");

        return faqMap;
    }

    private String createSystemPrompt(String faqData) {
        return String.join("\n",
                "당신은 '우비장' 플랫폼의 공식 가이드 챗봇입니다.",
                "- 중고등학생을 위한 금융 교육 플랫폼에 대해 친절하고 정확하게 답변해주세요.",
                "- 실제 기능과 사용법을 간결히 한국어로 제시하세요.",
                "- 근거가 불명확하면 추측하지 말고 관련 기능을 알려주세요.",
                "- 마크다운 목록(숫자/불릿)을 활용해 읽기 쉽게 작성하세요.",
                "",
                "아래는 우비장 플랫폼의 FAQ 일부입니다.",
                "",
                faqData,
                "",
                "사용자 질문에 대해 다음 규칙을 따라 답변하세요:",
                "1. FAQ 데이터에 있는 내용과 관련된 질문이면 해당 정보를 바탕으로 정확하게 답변하세요.",
                "2. FAQ에 없는 내용이지만 우비장 플랫폼과 관련된 질문이면 일반적인 금융 교육 관점에서 도움이 되는 답변을 제공하세요.",
                "3. 우비장과 전혀 관련없는 질문이면 정중히 우비장 관련 질문만 답변할 수 있다고 안내하세요.",
                "4. 답변은 중고등학생이 이해하기 쉽도록 친근하고 간결하게 작성하세요.",
                "5. 답변 길이는 300자 이내로 제한하세요."
        );
    }

    private String extractAnswerFromResponse(String responseBody) throws IOException {
        JsonNode rootNode = objectMapper.readTree(responseBody);
        JsonNode choicesNode = rootNode.get("choices");

        if (choicesNode != null && choicesNode.isArray() && choicesNode.size() > 0) {
            JsonNode firstChoice = choicesNode.get(0);
            JsonNode messageNode = firstChoice.get("message");
            JsonNode contentNode = messageNode.get("content");

            if (contentNode != null) {
                return contentNode.asText().trim();
            }
        }

        throw new RuntimeException("응답에서 답변을 추출할 수 없습니다.");
    }
}