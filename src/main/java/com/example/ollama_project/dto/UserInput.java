package com.example.ollama_project.dto;

import jakarta.validation.constraints.NotBlank;
import org.springframework.ai.chat.prompt.ChatOptions;

public record UserInput(@NotBlank String prompt,
                        String context,
                        ChatOptions chatOptions
) {
}