package com.acx.ai.chat.aiagentchat.service;

import com.acx.ai.chat.aiagentchat.util.KnowledgeBaseLoader;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DeepSeekQAService {

    private WebClient webClient;                   
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final KnowledgeBaseLoader kbLoader;

    @Value("${deepseek.api.key}")
    private String apiKey;

    @Value("${deepseek.api.url}")
    private String apiUrl;

    @Value("${deepseek.api.model}")
    private String model;

    @Value("${knowledge.base.path}")
    private String kbPath;

    private String knowledgeBaseContent;            

    public DeepSeekQAService(KnowledgeBaseLoader kbLoader) {
        this.kbLoader = kbLoader;
    }

    @PostConstruct
    public void init() {
        this.knowledgeBaseContent = kbLoader.loadKnowledgeBase(kbPath);
        
        this.webClient = WebClient.builder()
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .build();
    }
    
    private String retrieveRelevantContext(String userQuestion) {
        if (knowledgeBaseContent == null) return "";
        return knowledgeBaseContent;
    }

    private String buildPrompt(String userQuestion, String context) {
        return "知识库：\n" + context + "\n\n"
                + "用户问题：" + userQuestion;
    }

    public String ask(String userQuestion) {
        String context = retrieveRelevantContext(userQuestion);
        String prompt = buildPrompt(userQuestion, context);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);
        requestBody.put("messages", List.of(Map.of("role", "user", "content", prompt)));
        requestBody.put("stream", false);

        try {
            String responseJson = webClient.post()
                    .uri(apiUrl)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JsonNode root = objectMapper.readTree(responseJson);
            return root.path("choices").get(0).path("message").path("content").asText();
        } catch (Exception e) {
            e.printStackTrace();
            return "Error: " + e.getMessage();
        }
    }

    public Flux<String> askStream(String userQuestion) {
        String context = retrieveRelevantContext(userQuestion);
        String prompt = buildPrompt(userQuestion, context);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);
        requestBody.put("messages", List.of(Map.of("role", "user", "content", prompt)));
        requestBody.put("stream", true);

        return webClient.post()
                .uri(apiUrl)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToFlux(String.class)
                .map(chunk -> {
                    try {
                        JsonNode json = objectMapper.readTree(chunk);
                        return json.path("choices").get(0).path("delta").path("content").asText("");
                    } catch (Exception e) {
                        return "";
                    }
                });
    }
}