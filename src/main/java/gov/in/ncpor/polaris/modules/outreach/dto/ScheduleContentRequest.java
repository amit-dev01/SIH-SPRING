package gov.in.ncpor.polaris.modules.outreach.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

/**
 * Request payload for scheduling an outreach story release.
 */
@Schema(description = "Payload for scheduling outreach publication")
public record ScheduleContentRequest(
        @NotNull(message = "scheduledAt timestamp is required")
        @Schema(description = "UTC timestamp for scheduled dissemination", example = "2026-10-15T09:00:00Z")
        Instant scheduledAt
) {
}
