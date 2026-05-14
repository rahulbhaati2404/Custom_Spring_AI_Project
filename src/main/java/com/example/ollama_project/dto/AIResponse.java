package com.example.ollama_project.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AIResponse {

    private String content;
    private String status; // e.g., "SUCCESS" or "ERROR"
    private String model;  // e.g., "llama3.2:1b"
    private LocalDateTime timestamp;
    private String errorMessage;

    public static AIResponse success(String content, String model) {
        return AIResponse.builder()
                .content(content)
                .status("SUCCESS")
                .model(model)
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static AIResponse error(String message) {
        return AIResponse.builder()
                .status("ERROR")
                .errorMessage(message)
                .timestamp(LocalDateTime.now())
                .build();
    }
}