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
 * Google Gemini AI Provider utilizing Google Generative AI API (gemini-1.5-flash)
 * with rotating API key failover.
 */
@Component("geminiAiProvider")
public class GeminiAiProvider implements AiService {

    private static final Logger log = LoggerFactory.getLogger(GeminiAiProvider.class);

    private final AiProperties aiProperties;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final AtomicInteger keyIndex = new AtomicInteger(0);

    public GeminiAiProvider(AiProperties aiProperties, ObjectMapper objectMapper) {
        this.aiProperties = aiProperties;
        this.objectMapper = objectMapper;

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(10));
        requestFactory.setReadTimeout(Duration.ofSeconds(20));

        this.restClient = RestClient.builder()
                .requestFactory(requestFactory)
                .baseUrl(aiProperties.getGemini().getBaseUrl())
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    @Override
    public String getProviderName() {
        return "gemini";
    }

    @Override
    public boolean isAvailable() {
        return !aiProperties.getGemini().getApiKeyList().isEmpty();
    }

    @Override
    public String generateContent(String systemPrompt, String userPrompt, SocialPlatform platform, String sourceContent) {
        List<String> keys = aiProperties.getGemini().getApiKeyList();
        if (keys.isEmpty()) {
            throw new IllegalStateException("Gemini AI provider has no configured API keys");
        }

        String prompt = buildPrompt(userPrompt, platform, sourceContent);
        String sysPrompt = (systemPrompt != null && !systemPrompt.isBlank())
                ? systemPrompt
                : "You are an expert science communicator for the National Centre for Polar and Ocean Research (NCPOR).";

        String model = aiProperties.getGemini().getModel();

        Map<String, Object> requestPayload = Map.of(
                "systemInstruction", Map.of(
                        "parts", List.of(Map.of("text", sysPrompt))
                ),
                "contents", List.of(
                        Map.of("parts", List.of(Map.of("text", prompt)))
                ),
                "generationConfig", Map.of(
                        "temperature", 0.7,
                        "maxOutputTokens", 1024
                )
        );

        int totalAttempts = Math.max(1, keys.size());
        for (int attempt = 0; attempt < totalAttempts; attempt++) {
            String currentKey = getNextApiKey(keys);
            try {
                log.info("Invoking Gemini model '{}' using key index: {}", model, attempt);

                String uri = String.format("/models/%s:generateContent?key=%s", model, currentKey);

                String responseBody = restClient.post()
                        .uri(uri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(requestPayload)
                        .retrieve()
                        .body(String.class);

                return extractContentFromResponse(responseBody);

            } catch (RestClientResponseException e) {
                int status = e.getStatusCode().value();
                if (status == 429 || status == 401 || status == 403) {
                    log.warn("Gemini API error (HTTP {}). Rotating to next key in pool...", status);
                    continue;
                }
                log.error("Gemini API call failed with status: {}", status, e);
                throw e;
            } catch (Exception e) {
                log.warn("Gemini request encountered error (attempt {}/{}): {}", attempt + 1, totalAttempts, e.getMessage());
                if (attempt == totalAttempts - 1) {
                    throw new RuntimeException("All Gemini API keys exhausted or service unavailable: " + e.getMessage(), e);
                }
            }
        }

        throw new RuntimeException("Failed to generate content via Gemini after exhausting key pool");
    }

    private String getNextApiKey(List<String> keys) {
        int index = Math.abs(keyIndex.getAndIncrement() % keys.size());
        return keys.get(index);
    }

    private String extractContentFromResponse(String responseJson) {
        try {
            JsonNode root = objectMapper.readTree(responseJson);
            JsonNode candidates = root.path("candidates");
            if (candidates.isArray() && !candidates.isEmpty()) {
                JsonNode parts = candidates.get(0).path("content").path("parts");
                if (parts.isArray() && !parts.isEmpty()) {
                    return parts.get(0).path("text").asText();
                }
            }
            throw new RuntimeException("Unexpected Gemini response format: " + responseJson);
        } catch (Exception e) {
            throw new RuntimeException("Failed parsing Gemini response JSON: " + e.getMessage(), e);
        }
    }

    private String buildPrompt(String userPrompt, SocialPlatform platform, String sourceContent) {
        StringBuilder sb = new StringBuilder();
        if (platform != null) {
            sb.append("Target Platform: ").append(platform.name()).append(".\n\n");
        }
        if (sourceContent != null && !sourceContent.isBlank()) {
            sb.append("Context Data:\n").append(sourceContent).append("\n\n");
        }
        if (userPrompt != null && !userPrompt.isBlank()) {
            sb.append("Instruction:\n").append(userPrompt);
        }
        return sb.toString();
    }
}
