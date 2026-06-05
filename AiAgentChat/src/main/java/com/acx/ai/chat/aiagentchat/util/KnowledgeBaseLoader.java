package com.acx.ai.chat.aiagentchat.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.Map;

@Component
public class KnowledgeBaseLoader {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private Map<String, Object> knowledgeMap;

    public String loadKnowledgeBase(String fileName) {
        try (InputStream is = new ClassPathResource(fileName).getInputStream()) {
            byte[] bytes = is.readAllBytes();
            String jsonContent = new String(bytes);
            knowledgeMap = objectMapper.readValue(jsonContent, Map.class);
            return jsonContent;
        } catch (Exception e) {
            throw new RuntimeException("Failed to load knowledge base: " + fileName, e);
        }
    }

    public Map<String, Object> getKnowledgeMap() {
        return knowledgeMap;
    }
}