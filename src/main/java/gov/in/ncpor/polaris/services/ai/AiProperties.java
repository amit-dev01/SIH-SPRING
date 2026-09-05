package gov.in.ncpor.polaris.services.ai;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Strongly-typed configuration properties for Polaris multi-vendor AI providers.
 */
@Component
@ConfigurationProperties(prefix = "polaris.ai")
public class AiProperties {

    /**
     * Active provider strategy: groq | gemini | ollama | mock
     */
    private String provider = "groq";

    private GroqConfig groq = new GroqConfig();
    private GeminiConfig gemini = new GeminiConfig();
    private OllamaConfig ollama = new OllamaConfig();

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public GroqConfig getGroq() {
        return groq;
    }

    public void setGroq(GroqConfig groq) {
        this.groq = groq;
    }

    public GeminiConfig getGemini() {
        return gemini;
    }

    public void setGemini(GeminiConfig gemini) {
        this.gemini = gemini;
    }

    public OllamaConfig getOllama() {
        return ollama;
    }

    public void setOllama(OllamaConfig ollama) {
        this.ollama = ollama;
    }

    public static class GroqConfig {
        private String apiKeys = "";
        private String model = "qwen/qwen3.8-27b";
        private String baseUrl = "https://api.groq.com/openai/v1";

        public String getApiKeys() {
            return apiKeys;
        }

        public void setApiKeys(String apiKeys) {
            this.apiKeys = apiKeys;
        }

        public List<String> getApiKeyList() {
            if (apiKeys == null || apiKeys.isBlank()) return List.of();
            return Arrays.stream(apiKeys.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isBlank())
                    .toList();
        }

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }
    }

    public static class GeminiConfig {
        private String apiKeys = "";
        private String model = "gemini-1.5-flash";
        private String baseUrl = "https://generativelanguage.googleapis.com/v1beta";

        public String getApiKeys() {
            return apiKeys;
        }

        public void setApiKeys(String apiKeys) {
            this.apiKeys = apiKeys;
        }

        public List<String> getApiKeyList() {
            if (apiKeys == null || apiKeys.isBlank()) return List.of();
            return Arrays.stream(apiKeys.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isBlank())
                    .toList();
        }

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }
    }

    public static class OllamaConfig {
        private String url = "http://localhost:11434";
        private String model = "llama3.2";

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }
    }
}
