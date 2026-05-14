package com.example.ollama_project.chatcontroller;

import com.example.ollama_project.dto.AIResponse;
import com.example.ollama_project.dto.UserInput;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

@RestController
public class PromptController {

    private static final Logger log = LoggerFactory.getLogger(PromptController.class);

    private final ChatClient chatClient;
    private final OllamaChatModel ollamaChatModel;

    public PromptController(ChatClient.Builder chatClientBuilder, OllamaChatModel ollamaChatModel) {
        this.chatClient = chatClientBuilder.defaultAdvisors()
                .build();
        this.ollamaChatModel = ollamaChatModel;
    }

    @PostMapping("/v1/prompt")
    public String chat(@RequestBody @Valid UserInput userInput) {
        log.info("Incoming prompt: {}", userInput.prompt());

        var systemMessage = " You are a helpful assistant, who can content java based questions. For any other questions, please respond with I don't know in a funny way! ";

        try {
            String aiResponse = chatClient.prompt()
                    .system(systemMessage)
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

    @PostMapping("/v1/prompts/{language}")
    public String promptsByLanguage_V1(
            @PathVariable String language,
            @RequestBody UserInput userInput) {
        log.info("userInput : {} , language : {} ", userInput, language);

        SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate("Translate This text in {language} language ");
        var systemMessage = systemPromptTemplate.createMessage(Map.of("language", language));

        log.info("systemMessage : {} ", systemMessage);

        var promptMessage = new Prompt(
                List.of(systemMessage,
                        new UserMessage(userInput.prompt())));

        var requestSpec = chatClient.prompt(promptMessage);

        var responseSpec = requestSpec.call();
        log.info("responseSpec : {} ", responseSpec.chatResponse());
        return responseSpec.content();
    }

    @PostMapping("/v2/travel_advisor")
    public String promptEngineering(@RequestBody UserInput userInput) {
        log.info("userInput : {} ", userInput);

        var systemMessage = """
            You are a professional travel planner with extensive knowledge of worldwide destinations.
            Include lodging options suitable for a family.
            """;

        var travelContext = "I am a single person, will prefer to travel by Train.";

        return chatClient.prompt()
                .system(systemMessage)
                .user(prompt -> prompt.text("{context}. User Request: {input}")
                        .param("context", travelContext)
                        .param("input", userInput.prompt()))
                .call()
                .content();
    }

    @PostMapping("/v2/few-shot")
    public String promptFewShot(@RequestBody UserInput userInput) {
        log.info("userInput : {} ", userInput);

        var systemMessage = """
                Prompt : "The product arrived quickly, worked perfectly, and exceeded my expectations!"
                Answer : happy
            
                Prompt : "Great quality, fast shipping, and exactly as described—highly recommend!"
                Answer : happy
            
                Prompt : "The item arrived broken and didn’t function at all—very disappointing!"
                Answer : unhappy
            
                Prompt : "Poor packaging led to a damaged product that was completely useless."
                Answer : unhappy
            """;

        var travelContext = "You need to Provide The Mood of User according to The News, User will Provide the News";

        return chatClient.prompt()
                .system(systemMessage)
                .user(prompt -> prompt.text("{context}. User Request: {input}")
                        .param("context", travelContext)
                        .param("input", userInput.prompt()))
                .call()
                .content();
    }




}
