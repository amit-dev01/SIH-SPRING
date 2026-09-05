package gov.in.ncpor.polaris.modules.vaani.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Response payload containing translated text and translation metadata.
 */
@Schema(description = "Response containing translated text")
public record TranslateResponse(
        @Schema(description = "Translated text string in target language script")
        String translatedText,

        @Schema(description = "Target language code", example = "hi")
        String targetLang,

        @Schema(description = "Target language native name", example = "हिन्दी")
        String targetNativeName,

        @Schema(description = "Source language code", example = "en")
        String sourceLang,

        @Schema(description = "Indicates if translation was retrieved from Caffeine cache", example = "true")
        boolean cached
) {
}
