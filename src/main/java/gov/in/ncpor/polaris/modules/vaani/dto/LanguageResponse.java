package gov.in.ncpor.polaris.modules.vaani.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO representing language metadata for multilingual localization.
 */
@Schema(description = "Language metadata representation")
public record LanguageResponse(
        @Schema(description = "ISO-639-1 language code", example = "hi")
        String code,

        @Schema(description = "English name of the language", example = "Hindi")
        String name,

        @Schema(description = "Endonym / native name of the language", example = "हिन्दी")
        String nativeName,

        @Schema(description = "BCP-47 speech synthesis locale code", example = "hi-IN")
        String speechCode
) {
    public static LanguageResponse fromEnum(SupportedLanguage lang) {
        return new LanguageResponse(
                lang.getCode(),
                lang.getEnglishName(),
                lang.getNativeName(),
                lang.getSpeechCode()
        );
    }
}
