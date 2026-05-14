package com.example.ollama_project.chatcontroller;

import com.example.ollama_project.dto.UserInput;
import org.springframework.http.HttpEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@RestController
public class ImageController {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String OLLAMA_IMG_URL = "http://localhost:11434/api/generate";

    //PULL this model in cmd first "ollama pull llava"

    @GetMapping("/api/generate-image")
    public Map<String, Object> generate(@RequestBody UserInput userInput) {

        Map<String, Object> request = new HashMap<>();
        request.put("model", "z-image-turbo");
        request.put("prompt", userInput.prompt());
        request.put("stream", false);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request);

        return restTemplate.postForObject(OLLAMA_IMG_URL, entity, Map.class);
    }
}
