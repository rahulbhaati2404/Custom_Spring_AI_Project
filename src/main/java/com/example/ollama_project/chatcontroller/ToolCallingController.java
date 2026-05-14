package com.example.ollama_project.chatcontroller;

import com.example.ollama_project.dto.UserInput;
import com.example.ollama_project.tools.CurrencyTools;
import com.example.ollama_project.tools.DateTimeTool;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ToolCallingController {

    private static final Logger log = LoggerFactory.getLogger(ToolCallingController.class);

    private final ChatClient chatClient;
    private final OllamaChatModel ollamaChatModel;
    private final CurrencyTools currencyTools;
    private final DateTimeTool dateTimeTool;

    public ToolCallingController(ChatClient.Builder chatClientBuilder,
                                 OllamaChatModel ollamaChatModel,
                                 CurrencyTools currencyTools,
                                 DateTimeTool dateTimeTool) {
        this.dateTimeTool=dateTimeTool;
        this.chatClient = chatClientBuilder.defaultAdvisors().defaultTools(dateTimeTool)
                .build();
        this.ollamaChatModel = ollamaChatModel;
        this.currencyTools=currencyTools;
    }


    @PostMapping("/v1/tool/currency")
    public String chat(@RequestBody @Valid UserInput userInput) {
        log.info("Incoming prompt: {}", userInput.prompt());
            String aiResponse = chatClient.prompt()
                    .advisors()
                    .user(userInput.prompt())
                    .tools(currencyTools)
                    .call()
                    .content();

            log.info("AI Response: {}", aiResponse);
            return aiResponse;
    }
}
