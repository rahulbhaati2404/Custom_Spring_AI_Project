package com.example.ollama_project.tools;

import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestClient;
import org.springframework.ai.tool.annotation.Tool;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;

@Service
public class CurrencyTools {
    private static final Logger log = LoggerFactory.getLogger(CurrencyTools.class);

    private final RestClient restClient;
    private final String apiKey;
    private final String baseUrl;

    public CurrencyTools(
            RestClient.Builder restClientBuilder,
            @Value("${app.currency.base-url}") String baseUrl,
            @Value("${app.currency.api-key}") String apiKey
    ) {
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
        this.restClient = restClientBuilder.baseUrl(baseUrl).build();
    }


    @Tool(description = "Get the latest exchange rate for currencies (e.g., convert USD to EUR)")
    public String getExchangeRate(String baseCurrency, String targetCurrency) {
        log.info("Fetching rate for {} to {}", baseCurrency, targetCurrency);

        try {
            Map<String, Object> response = restClient.get()
                                        .uri(uriBuilder -> uriBuilder
                                        .path("/latest")
                                        .queryParam("apikey", apiKey)
                                        .queryParam("base_currency", baseCurrency.toUpperCase())
                                        .queryParam("currencies", targetCurrency.toUpperCase())
                                        .build())
                                        .retrieve()
                                        .body(Map.class);

            if (response != null && response.containsKey("data")) {
                Map<String, Object> data = (Map<String, Object>) response.get("data");
                Object rate = data.get(targetCurrency.toUpperCase());
                return "1 " + baseCurrency + " is currently " + rate + " " + targetCurrency;
            }
            return "Could not retrieve the rate for " + targetCurrency;
        } catch (Exception e) {
            log.error("Currency Tool Error: ", e);
            return "Error: Unable to fetch live currency data at this moment.";
        }
    }
}
