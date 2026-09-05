package gov.in.ncpor.polaris.modules.outreach.dto;

import gov.in.ncpor.polaris.domain.enums.SocialPlatform;
import gov.in.ncpor.polaris.domain.enums.SourceType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * Request payload to initiate AI-powered science outreach draft generation.
 */
@Schema(description = "Payload to initiate AI science communicator content generation")
public record GenerateOutreachRequest(
        @NotNull(message = "sourceType is required")
        @Schema(description = "Type of source scientific entity", example = "PUBLICATION")
        SourceType sourceType,

        @Schema(description = "Optional UUID of the source entity (Expedition, Publication, Dataset, Media)", example = "15056dd0-1c2a-4f6b-b8d6-27666a5ac889")
        UUID sourceId,

        @NotNull(message = "platform is required")
        @Schema(description = "Target dissemination platform", example = "TWITTER")
        SocialPlatform platform,

        @Schema(description = "Optional custom guidance or prompt directives for the AI communicator", example = "Focus on the microplastics concentration in Arctic snow and implications for marine ecosystems.")
        String customPrompt
) {
}
