package gov.in.ncpor.polaris.modules.outreach.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * Request payload for administrator rejection of an outreach draft.
 */
@Schema(description = "Payload for rejecting outreach content with an editorial reason")
public record RejectContentRequest(
        @NotBlank(message = "Rejection reason cannot be blank")
        @Schema(description = "Editorial justification for draft rejection", example = "Needs verification of statistical uncertainty metrics and inclusion of Arctic council guidelines.")
        String reason
) {
}
