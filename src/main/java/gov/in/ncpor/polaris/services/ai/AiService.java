package gov.in.ncpor.polaris.services.ai;

import gov.in.ncpor.polaris.domain.enums.SocialPlatform;

/**
 * Strategy interface for AI content generation providers.
 */
public interface AiService {

    /**
     * Generates tailored text or social content based on prompts, target platform, and scientific source content.
     *
     * @param systemPrompt  guiding persona or instructional constraint
     * @param userPrompt    specific generation directive
     * @param platform      target dissemination platform (TWITTER, LINKEDIN, etc.)
     * @param sourceContent reference publication, expedition, or dataset context
     * @return generated output string
     */
    String generateContent(
            String systemPrompt,
            String userPrompt,
            SocialPlatform platform,
            String sourceContent
    );

    /**
     * Unique identifier for this provider strategy (e.g., "groq", "gemini", "ollama", "mock").
     */
    String getProviderName();

    /**
     * Indicates whether this provider has sufficient configuration (e.g., API keys) to attempt requests.
     */
    default boolean isAvailable() {
        return true;
    }
}
