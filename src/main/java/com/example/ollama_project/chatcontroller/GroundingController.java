package com.example.ollama_project.chatcontroller;

import com.example.ollama_project.dto.UserInput;
import com.example.ollama_project.service.GroundingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GroundingController {

    private final GroundingService groundingService;

    public GroundingController(GroundingService groundingService) {
        this.groundingService = groundingService;
    }

    @PostMapping("/v1/rag")
    public Object getGrounding(@RequestBody @Valid UserInput userInput) {
        return groundingService.rag(userInput);
    }
}
