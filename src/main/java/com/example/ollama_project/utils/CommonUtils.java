package com.example.ollama_project.utils;

import com.fasterxml.jackson.databind.ObjectMapper; // Correct for stable Spring Boot 3.x.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.DeserializationFeature;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CommonUtils {

    private static final ObjectMapper objectMapper = JsonMapper.builder()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .build();

    public static <T> T fromJsonToType(String json, Class<T> type) {
        try {
            String cleanedJson = json.replace("```json", "").replace("```", "").trim();
            return objectMapper.readValue(cleanedJson, type);
        } catch (Exception e) {
            log.error("Failed to parse AI response: {}", json);
            throw new RuntimeException("Mapping error: " + e.getMessage());
        }
    }

    public static String flightJson() {
        return """
                {
                  "origin": "London",
                  "destination": "Paris",
                  "departureDate": "2026-06-20"
                }
                """;
    }
}