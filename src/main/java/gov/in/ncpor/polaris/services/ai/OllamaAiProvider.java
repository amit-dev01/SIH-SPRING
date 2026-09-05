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

import java.time.Duration;
import java.util.Map;

/**
 * Ollama AI Provider for local, on-premises LLM inference (e.g. llama3.2).
 */
@Component("ollamaAiProvider")
public class OllamaAiProvider implements AiService {

    private static final Logger log = LoggerFactory.getLogger(OllamaAiProvider.class);

    private final AiProperties aiProperties;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public OllamaAiProvider(AiProperties aiProperties, ObjectMapper objectMapper) {
        this.aiProperties = aiProperties;
        this.objectMapper = objectMapper;

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(10));
        requestFactory.setReadTimeout(Duration.ofSeconds(30));

        this.restClient = RestClient.builder()
                .requestFactory(requestFactory)
                .baseUrl(aiProperties.getOllama().getUrl())
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    @Override
    public String getProviderName() {
        return "ollama";
    }

    @Override
    public String generateContent(String systemPrompt, String userPrompt, SocialPlatform platform, String sourceContent) {
        String model = aiProperties.getOllama().getModel();
        String prompt = buildPrompt(userPrompt, platform, sourceContent);
        String sysPrompt = (systemPrompt != null && !systemPrompt.isBlank())
                ? systemPrompt
                : "You are the polar science communicator for NCPOR India.";

        log.info("Invoking Ollama at '{}' with model '{}'", aiProperties.getOllama().getUrl(), model);

        Map<String, Object> payload = Map.of(
                "model", model,
                "system", sysPrompt,
                "prompt", prompt,
                "stream", false
        );

        try {
            String responseBody = restClient.post()
                    .uri("/api/generate")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .body(String.class);

            JsonNode root = objectMapper.readTree(responseBody);
            String text = root.path("response").asText();
            if (text != null && !text.isBlank()) {
                return text;
            }
            throw new RuntimeException("Ollama response contained empty content: " + responseBody);

        } catch (Exception e) {
            log.warn("Ollama inference failed: {}", e.getMessage());
            throw new RuntimeException("Ollama local inference failed: " + e.getMessage(), e);
        }
    }

    private String buildPrompt(String userPrompt, SocialPlatform platform, String sourceContent) {
        StringBuilder sb = new StringBuilder();
        if (platform != null) {
            sb.append("Target Platform: ").append(platform.name()).append(".\n\n");
        }
        if (sourceContent != null && !sourceContent.isBlank()) {
            sb.append("Scientific Context:\n").append(sourceContent).append("\n\n");
        }
        if (userPrompt != null && !userPrompt.isBlank()) {
            sb.append("Directive:\n").append(userPrompt);
        }
        return sb.toString();
    }
}
