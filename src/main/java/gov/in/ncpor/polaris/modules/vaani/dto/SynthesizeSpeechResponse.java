package gov.in.ncpor.polaris.modules.vaani.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Response payload containing synthesized speech audio metadata and content.
 */
@Schema(description = "Response containing synthesized speech audio representation")
public record SynthesizeSpeechResponse(
        @Schema(description = "Streaming endpoint URL for continuous playback", example = "/api/v1/vaani/stream?text=...&lang=hi")
        String audioUrl,

        @Schema(description = "Base64 data URI (data:audio/mp3;base64,...) for immediate browser playback", example = "data:audio/mp3;base64,//uQx...")
        String dataUri,

        @Schema(description = "Audio format", example = "audio/mpeg")
        String format,

        @Schema(description = "Language code used for synthesis", example = "hi")
        String lang,

        @Schema(description = "Size of audio data in bytes", example = "48320")
        int sizeBytes
) {
}
