package org.example.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class AiSupportService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AiSupportService.class);

    private final boolean enabled;
    private final String apiKey;
    private final String model;
    private final String baseUrl;
    private final WebClient webClient;

    public AiSupportService(
            @Value("${ai.enabled:false}") boolean enabled,
            @Value("${ai.apiKey:}") String apiKey,
            @Value("${ai.model:gemini-2.5-flash}") String model,
            @Value("${ai.baseUrl:https://generativelanguage.googleapis.com/v1beta}") String baseUrl
    ) {
        this.enabled = enabled && apiKey != null && !apiKey.isBlank();
        this.apiKey = apiKey;
        this.model = model;
        this.baseUrl = baseUrl;
        this.webClient = WebClient.builder().baseUrl(baseUrl).build();

        if (this.enabled) {
            LOGGER.info("AI Support enabled: model={}, baseUrl={}", model, baseUrl);
        } else {
            LOGGER.warn("AI Support disabled (enabled={}, apiKey={})", enabled, apiKey != null && !apiKey.isBlank() ? "present" : "missing");
        }
    }

    public Optional<String> generateReply(String userMessage) {
        if (!enabled) {
            LOGGER.debug("AI is disabled, skipping generation");
            return Optional.empty();
        }

        try {
            // Gemini generateContent payload
            Map<String, Object> payload = Map.of(
                    "contents", List.of(
                            Map.of("parts", List.of(Map.of("text", userMessage)), "role", "user")
                    )
            );

            // FIXED: Correct endpoint construction
            // baseUrl already contains /v1beta, so we only append /models/...
            String endpoint = String.format("/models/%s:generateContent?key=%s", model, apiKey);

            LOGGER.debug("Calling Gemini API: {} with model: {}", baseUrl + endpoint, model);

            Map<?, ?> response = webClient.post()
                    .uri(endpoint)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(BodyInserters.fromValue(payload))
                    .retrieve()
                    .bodyToMono(Map.class)
                    .onErrorResume(WebClientResponseException.class, ex -> {
                        LOGGER.error("AI call failed: status={} body={}", ex.getStatusCode(), ex.getResponseBodyAsString());
                        return Mono.empty();
                    })
                    .onErrorResume(ex -> {
                        LOGGER.error("AI call failed", ex);
                        return Mono.empty();
                    })
                    .block();

            if (response == null) {
                LOGGER.warn("AI response was null");
                return Optional.empty();
            }

            // Extract first candidate text
            try {
                List<?> candidates = (List<?>) response.get("candidates");
                if (candidates != null && !candidates.isEmpty()) {
                    Map<?, ?> cand = (Map<?, ?>) candidates.get(0);
                    Map<?, ?> content = (Map<?, ?>) cand.get("content");
                    if (content != null) {
                        List<?> contentParts = (List<?>) content.get("parts");
                        if (contentParts != null && !contentParts.isEmpty()) {
                            Object text = ((Map<?, ?>) contentParts.get(0)).get("text");
                            if (text != null) {
                                LOGGER.info("AI generated response: {}", text.toString().substring(0, Math.min(50, text.toString().length())) + "...");
                                return Optional.of(text.toString());
                            }
                        }
                    }
                }
            } catch (Exception e) {
                LOGGER.warn("Failed to parse AI response: {}", response, e);
            }

            return Optional.empty();
        } catch (Exception e) {
            LOGGER.error("AI generation error", e);
            return Optional.empty();
        }
    }
}
