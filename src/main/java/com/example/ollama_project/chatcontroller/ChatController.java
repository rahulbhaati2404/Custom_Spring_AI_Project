package com.example.ollama_project.chatcontroller;

import com.example.ollama_project.dto.AIResponse;
import com.example.ollama_project.dto.UserInput;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jakarta.validation.Valid;
import reactor.core.publisher.Flux;

@RestController
public class ChatController {

    private static final Logger log = LoggerFactory.getLogger(ChatController.class);

    private final ChatClient chatClient;
    private final OllamaChatModel ollamaChatModel;

    public ChatController(ChatClient.Builder chatClientBuilder, OllamaChatModel ollamaChatModel) {
        this.chatClient = chatClientBuilder.defaultAdvisors()
                .build();
        this.ollamaChatModel = ollamaChatModel;
    }

    //@Hidden
    @PostMapping("/v1/chats")
    public String chat(@RequestBody @Valid UserInput userInput) {
        log.info("Incoming prompt: {}", userInput.prompt());

        try {
            String aiResponse = chatClient.prompt()
                    .advisors()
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

    @PostMapping("/v1/chats/entity")
    public AIResponse chatWithEntity(@RequestBody @Valid UserInput userInput) {
        log.info("Incoming prompt: {}", userInput.prompt());
        var response = chatClient.prompt()
                .advisors()
                .user(userInput.prompt())
                .call().content();

        var aiResponse=AIResponse.success(response, "llama3.2:1b");
        log.info("AI Response: {}", response);
        return aiResponse;
    }

    @PostMapping("/v1/chats/stream")
    public Flux<String> chatStream(@RequestBody @Valid UserInput userInput) {
        log.info("Incoming prompt: {}", userInput.prompt());
        return chatClient.prompt()
            .advisors()
            .user(userInput.prompt())
            .stream().content().doOnNext(s -> log.info("s : {}", s))
            .doOnComplete(() -> log.info("Data complete"))
            .onErrorResume(throwable -> {
                log.error("Error occurred in the stream", throwable);
                var error = """
                    Error occurred in the stream:
                    %s
                    """.formatted(throwable.getMessage());
                return Flux.error(new RuntimeException(error));
            });
    }


}
