package gov.in.ncpor.polaris.modules.outreach.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * Request payload for editing an existing science outreach draft.
 */
@Schema(description = "Payload for editing an outreach draft text and media attachments")
public record UpdateDraftRequest(
        @Schema(description = "Revised content text", example = "Researchers at Himadri Station have quantified microplastic deposition in Ny-Ålesund...")
        String contentText,

        @Schema(description = "Attached CDN media URLs to be published with the post")
        List<String> mediaUrls
) {
}
