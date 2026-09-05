package gov.in.ncpor.polaris.services.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import gov.in.ncpor.polaris.domain.enums.SocialPlatform;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Groq AI Provider utilizing high-throughput LPU inference with rotating API key failover.
 */
@Component("groqAiProvider")
public class GroqAiProvider implements AiService {

    private static final Logger log = LoggerFactory.getLogger(GroqAiProvider.class);

    private final AiProperties aiProperties;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final AtomicInteger keyIndex = new AtomicInteger(0);

    public GroqAiProvider(AiProperties aiProperties, ObjectMapper objectMapper) {
        this.aiProperties = aiProperties;
        this.objectMapper = objectMapper;

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(10));
        requestFactory.setReadTimeout(Duration.ofSeconds(20));

        this.restClient = RestClient.builder()
                .requestFactory(requestFactory)
                .baseUrl(aiProperties.getGroq().getBaseUrl())
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    @Override
    public String getProviderName() {
        return "groq";
    }

    @Override
    public boolean isAvailable() {
        return !aiProperties.getGroq().getApiKeyList().isEmpty();
    }

    @Override
    public String generateContent(String systemPrompt, String userPrompt, SocialPlatform platform, String sourceContent) {
        List<String> keys = aiProperties.getGroq().getApiKeyList();
        if (keys.isEmpty()) {
            throw new IllegalStateException("Groq AI provider has no configured API keys");
        }

        String prompt = buildPrompt(userPrompt, platform, sourceContent);
        String sysPrompt = (systemPrompt != null && !systemPrompt.isBlank())
                ? systemPrompt
                : "You are the expert scientific communicator for the National Centre for Polar and Ocean Research (NCPOR), India.";

        String model = aiProperties.getGroq().getModel();

        Map<String, Object> requestPayload = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system", "content", sysPrompt),
                        Map.of("role", "user", "content", prompt)
                ),
                "temperature", 0.7,
                "max_tokens", 1024
        );

        int totalAttempts = Math.max(1, keys.size());
        for (int attempt = 0; attempt < totalAttempts; attempt++) {
            String currentKey = getNextApiKey(keys);
            try {
                log.info("Invoking Groq model '{}' using key index: {}", model, attempt);

                String responseBody = restClient.post()
                        .uri("/chat/completions")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + currentKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(requestPayload)
                        .retrieve()
                        .body(String.class);

                return extractContentFromResponse(responseBody);

            } catch (RestClientResponseException e) {
                int status = e.getStatusCode().value();
                if (status == 429 || status == 401 || status == 403) {
                    log.warn("Groq API error (HTTP {}) with key. Rotating to next key...", status);
                    continue;
                }
                log.error("Groq API call failed with status: {}", status, e);
                throw e;
            } catch (Exception e) {
                log.warn("Groq request encountered error (attempt {}/{}): {}", attempt + 1, totalAttempts, e.getMessage());
                if (attempt == totalAttempts - 1) {
                    throw new RuntimeException("All Groq API keys exhausted or service unavailable: " + e.getMessage(), e);
                }
            }
        }

        throw new RuntimeException("Failed to generate content via Groq after exhausting key pool");
    }

    private String getNextApiKey(List<String> keys) {
        int index = Math.abs(keyIndex.getAndIncrement() % keys.size());
        return keys.get(index);
    }

    private String extractContentFromResponse(String responseJson) {
        try {
            JsonNode root = objectMapper.readTree(responseJson);
            JsonNode choices = root.path("choices");
            if (choices.isArray() && !choices.isEmpty()) {
                JsonNode message = choices.get(0).path("message");
                return message.path("content").asText();
            }
            throw new RuntimeException("Unexpected Groq response format: " + responseJson);
        } catch (Exception e) {
            throw new RuntimeException("Failed parsing Groq response JSON: " + e.getMessage(), e);
        }
    }

    private String buildPrompt(String userPrompt, SocialPlatform platform, String sourceContent) {
        StringBuilder sb = new StringBuilder();
        if (platform != null) {
            sb.append("Format this content specifically for ").append(platform.name()).append(".\n\n");
        }
        if (sourceContent != null && !sourceContent.isBlank()) {
            sb.append("Reference Scientific Context:\n").append(sourceContent).append("\n\n");
        }
        if (userPrompt != null && !userPrompt.isBlank()) {
            sb.append("Directive:\n").append(userPrompt);
        }
        return sb.toString();
    }
}
