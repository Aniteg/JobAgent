package com.acx.ai.chat.aiagentchat.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

@Service
public class DeepSeekChatService {

    private final WebClient webClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${deepseek.api.model}")
    private String model;

    @Value("${deepseek.api.temperature}")
    private double temperature;

    @Value("${deepseek.api.max_tokens}")
    private int maxTokens;

    public DeepSeekChatService(
            @Value("${deepseek.api.key}") String apiKey,
            @Value("${deepseek.api.url}") String apiUrl) {
        this.webClient = WebClient.builder()
                .baseUrl(apiUrl)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    public String chat(String userMessage) {
        return chat(userMessage, null);
    }

    public String chat(String userMessage, Consumer<Map<String, Object>> customizer) {
        Map<String, Object> requestBody = buildRequestBody(userMessage, false);
        if (customizer != null) {
            customizer.accept(requestBody);
        }

        try {
            String responseJson = webClient.post()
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

    public Flux<String> chatStream(String userMessage) {
        return chatStream(userMessage, null);
    }

    public Flux<String> chatStream(String userMessage, Consumer<Map<String, Object>> customizer) {
        Map<String, Object> requestBody = buildRequestBody(userMessage, true);
        if (customizer != null) {
            customizer.accept(requestBody);
        }

        return webClient.post()
                .bodyValue(requestBody)
                .retrieve()
                .bodyToFlux(String.class)
                .flatMap(chunk -> {
                    if (chunk.startsWith("data:")) {
                        String jsonStr = chunk.substring(5).trim();
                        if ("[DONE]".equals(jsonStr)) {
                            return Flux.empty();
                        }
                        try {
                            JsonNode json = objectMapper.readTree(jsonStr);
                            String content = json.path("choices").get(0).path("delta").path("content").asText();
                            if (!content.isEmpty()) {
                                return Flux.just(content);
                            }
                        } catch (Exception e) {
                        }
                    }
                    return Flux.empty();
                });
    }

    private Map<String, Object> buildRequestBody(String userMessage, boolean stream) {
        Map<String, Object> messages = new HashMap<>();
        messages.put("role", "user");
        messages.put("content", userMessage);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);
        requestBody.put("messages", List.of(messages));
        requestBody.put("stream", stream);
        requestBody.put("temperature", temperature);
        requestBody.put("max_tokens", maxTokens);
        return requestBody;
    }

    public String chatWithSystem(String systemPrompt, String userMessage) {
        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", systemPrompt));
        messages.add(Map.of("role", "user", "content", userMessage));

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);
        requestBody.put("messages", messages);
        requestBody.put("stream", false);
        requestBody.put("temperature", temperature);
        requestBody.put("max_tokens", maxTokens);

        try {
            String responseJson = webClient.post()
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
}