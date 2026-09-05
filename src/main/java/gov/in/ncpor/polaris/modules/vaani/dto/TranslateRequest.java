package gov.in.ncpor.polaris.modules.vaani.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * Request payload for text translation across supported Indian and English languages.
 */
@Schema(description = "Payload for text translation")
public record TranslateRequest(
        @NotBlank(message = "text is required")
        @Schema(description = "Source text to translate", example = "National Centre for Polar and Ocean Research conducts cutting-edge science at Bharati Station in Antarctica.")
        String text,

        @Schema(description = "Target language ISO code (hi, ta, te, bn, mr, kn, gu, ml, en)", example = "hi")
        String targetLang,

        @Schema(description = "Source language ISO code (defaults to en)", example = "en")
        String sourceLang
) {
}
