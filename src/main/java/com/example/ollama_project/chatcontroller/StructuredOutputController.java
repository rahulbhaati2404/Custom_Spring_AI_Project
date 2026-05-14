package com.example.ollama_project.chatcontroller;

import com.example.ollama_project.dto.FlightBooking;
import com.example.ollama_project.dto.UserInput;
import com.example.ollama_project.utils.CommonUtils;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.converter.MapOutputConverter;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class StructuredOutputController {

    private static final Logger log = LoggerFactory.getLogger(StructuredOutputController.class);

    private final ChatClient chatClient;
    private final OllamaChatModel ollamaChatModel;

    public StructuredOutputController(ChatClient.Builder chatClientBuilder, OllamaChatModel ollamaChatModel) {
        this.chatClient = chatClientBuilder.defaultAdvisors()
                .build();
        this.ollamaChatModel = ollamaChatModel;
    }

    @PostMapping("/v1/structured_outputs/jsontoentity")
    public FlightBooking jsontoentity(@RequestBody @Valid UserInput userInput) {
        log.info("Processing structured flight request: {}", userInput.prompt());
        var systemmsg=new SystemMessage("You are a specialized Flight Booking Assistant.");

        return chatClient.prompt()
                .system(systemmsg.toString())
                .user(u -> u.text("""
                        Extract flight details from the following input: {input}
                        
                        If the user didn't specify a date, assume it is for next Friday.
                        Use the following example as a format guide: {jsonexample}
                        """)
                        .param("input", userInput.prompt())
                        .param("jsonexample", CommonUtils.flightJson()))
                .call()
                .entity(FlightBooking.class);
    }

    @PostMapping("/v1/structured_outputs/list")
    public List<FlightBooking> listoutput(@RequestBody @Valid UserInput userInput) {
        log.info("Processing structured flight request List: {}", userInput.prompt());

        return chatClient.prompt()
                .system("You are a specialized Flight Booking Assistant.")
                .user(u -> u.text("""
                                Extract ALL flights mentioned into a structured list: {input}
                        
                                Rules:
                                1. Return a JSON array of objects.
                                2. If the user didn't specify a date, assume it is for next Friday.
                                3. Do not include any conversational text, only the JSON.
                        """)
                        .param("input", userInput.prompt()))
                .call()
                .entity(new ParameterizedTypeReference<List<FlightBooking>>(){});
    }

    @PostMapping("/v1/structured_outputs/map")
    public Object mapOutput(@RequestBody @Valid UserInput userInput) {
        log.info("Processing structured flight request Map: {}", userInput.prompt());

        return chatClient.prompt()
                .system("You are a specialized Flight Booking Assistant.")
                .user(u -> u.text("""
                                Extract ALL flights mentioned into a structured list: {input}
                        
                                Rules:
                                1. Return a JSON array of objects.
                                2. If the user didn't specify a date, assume it is for next Friday.
                                3. Do not include any conversational text, only the JSON.
                        """)
                        .param("input", userInput.prompt()))
                .call()
                .entity(new ParameterizedTypeReference<Map<String,Object>>(){});
    }


}
