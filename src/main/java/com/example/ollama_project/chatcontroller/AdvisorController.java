package com.example.ollama_project.chatcontroller;

import com.example.ollama_project.dto.UserInput;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class AdvisorController {

    private static final Logger log = LoggerFactory.getLogger(AdvisorController.class);

    private final ChatClient chatClient;
    private final OllamaChatModel ollamaChatModel;

    public AdvisorController(ChatClient.Builder chatClientBuilder, OllamaChatModel ollamaChatModel) {
        this.chatClient = chatClientBuilder.defaultAdvisors()
                .build();
        this.ollamaChatModel = ollamaChatModel;
    }

    @PostMapping("/v1/prompt/advisor")
    public String chat(@RequestBody @Valid UserInput userInput) {
        log.info("Incoming prompt: {}", userInput.prompt());

        try {
            String aiResponse = chatClient.prompt()
                    .advisors(new SimpleLoggerAdvisor())
                    .user(userInput.prompt())
                    .call()
                    .content();

            log.info("AI Response: {}", aiResponse);
            return aiResponse;

        } catch (Exception e) {
            log.error("Error during AI chat execution: ", e);
            return "An error occurred while processing your request: " + e.getMessage();
        }
    }






}
