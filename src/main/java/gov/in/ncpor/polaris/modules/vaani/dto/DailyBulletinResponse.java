package gov.in.ncpor.polaris.modules.vaani.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.Map;

/**
 * Response payload representing the 60-second "Radio Maitri Polar Dispatch" daily bulletin.
 */
@Schema(description = "Radio Maitri daily polar dispatch bulletin")
public record DailyBulletinResponse(
        @Schema(description = "Bulletin title", example = "Radio Maitri Polar Dispatch")
        String title,

        @Schema(description = "Target language code", example = "hi")
        String language,

        @Schema(description = "Target language native endonym", example = "हिन्दी")
        String nativeLanguage,

        @Schema(description = "Localized transcript text of the 60-second broadcast")
        String transcript,

        @Schema(description = "Direct audio streaming URL")
        String audioUrl,

        @Schema(description = "Embedded Base64 audio data URI (data:audio/mp3;base64,...) for immediate playback")
        String audioDataUri,

        @Schema(description = "Station telemetry and activity snapshots included in the dispatch")
        Map<String, Object> stationHighlights,

        @Schema(description = "UTC generation timestamp")
        Instant generatedAt
) {
}
