package com.example.ollama_project.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class DateTimeTool {
    private static final Logger log = LoggerFactory.getLogger(DateTimeTool.class);

    private final RestClient restClient;
    private final String baseUrl;

    public DateTimeTool(
            RestClient.Builder restClientBuilder,
            @Value("${app.currency.base-url}") String baseUrl,
            @Value("${app.currency.api-key}") String apiKey
    ) {
        this.baseUrl = baseUrl;
        this.restClient = restClientBuilder.baseUrl(baseUrl).build();
    }


    @Tool(description = "Get the latest exchange rate for currencies (e.g., convert USD to EUR)")
    public String getDateTime() {

        log.info("Fetching current date and time from TimeAPI");
        try {
            Map<String, Object> response = restClient.get().retrieve().body(Map.class);

            if (response != null) {
                return String.format("Current Date: %s, Time: %s, Day: %s",
                        response.get("date"),
                        response.get("time"),
                        response.get("dayOfWeek"));
            }
            return "Could not retrieve current time.";
        } catch (Exception e) {
            log.error("Time API error: {}", e.getMessage());
            return "Error: Unable to fetch live time data.";
        }
    }
}
