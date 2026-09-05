package gov.in.ncpor.polaris.modules.vaani.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * Request payload for speech synthesis.
 */
@Schema(description = "Payload for speech synthesis")
public record SynthesizeSpeechRequest(
        @NotBlank(message = "text is required")
        @Schema(description = "Text to convert to spoken audio", example = "Namaskar. Welcome to Radio Maitri Polar Dispatch.")
        String text,

        @Schema(description = "Language ISO code (hi, ta, te, bn, mr, kn, gu, ml, en)", example = "hi")
        String lang,

        @Schema(description = "Desired output format ('mp3', 'url', 'base64')", example = "base64")
        String format
) {
}
