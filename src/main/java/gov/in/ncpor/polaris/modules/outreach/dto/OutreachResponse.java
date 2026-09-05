package gov.in.ncpor.polaris.modules.outreach.dto;

import gov.in.ncpor.polaris.domain.entity.GeneratedContent;
import gov.in.ncpor.polaris.domain.enums.ContentStatus;
import gov.in.ncpor.polaris.domain.enums.SocialPlatform;
import gov.in.ncpor.polaris.domain.enums.SourceType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Standard response DTO for AI-generated outreach drafts, approved stories, and published content.
 */
@Schema(description = "Polar outreach content response representation")
public record OutreachResponse(
        @Schema(description = "Unique UUID of the generated content record")
        UUID id,

        @Schema(description = "Source entity type", example = "PUBLICATION")
        SourceType sourceType,

        @Schema(description = "UUID of the linked source entity")
        UUID sourceId,

        @Schema(description = "Resolved title of the referenced source entity", example = "Microplastics in Arctic Snow at Ny-Ålesund")
        String sourceTitle,

        @Schema(description = "Target dissemination platform", example = "TWITTER")
        SocialPlatform platform,

        @Schema(description = "Generated or curated outreach content text")
        String contentText,

        @Schema(description = "List of attached media CDN URLs")
        List<String> mediaUrls,

        @Schema(description = "Editorial workflow status", example = "DRAFT")
        ContentStatus status,

        @Schema(description = "Rejection feedback from administrator (if REJECTED)")
        String rejectionReason,

        @Schema(description = "ID of administrator who approved/published/scheduled")
        UUID approvedById,

        @Schema(description = "Name of administrator who approved/published/scheduled")
        String approvedByName,

        @Schema(description = "Scheduled dissemination timestamp")
        Instant scheduledAt,

        @Schema(description = "Live publication timestamp")
        Instant publishedAt,

        @Schema(description = "Author/researcher user ID who initiated draft")
        UUID createdById,

        @Schema(description = "Author/researcher user name who initiated draft")
        String createdByName,

        @Schema(description = "Creation timestamp")
        Instant createdAt,

        @Schema(description = "Last update timestamp")
        Instant updatedAt
) {
    public static OutreachResponse fromEntity(GeneratedContent entity, String sourceTitle) {
        if (entity == null) {
            return null;
        }

        UUID approvedId = null;
        String approvedName = null;
        if (entity.getApprovedBy() != null) {
            approvedId = entity.getApprovedBy().getId();
            approvedName = entity.getApprovedBy().getName();
        }

        UUID creatorId = null;
        String creatorName = null;
        if (entity.getCreatedBy() != null) {
            creatorId = entity.getCreatedBy().getId();
            creatorName = entity.getCreatedBy().getName();
        }

        return new OutreachResponse(
                entity.getId(),
                entity.getSourceType(),
                entity.getSourceId(),
                sourceTitle,
                entity.getPlatform(),
                entity.getContentText(),
                entity.getMediaUrls() != null ? List.copyOf(entity.getMediaUrls()) : List.of(),
                entity.getStatus(),
                entity.getRejectionReason(),
                approvedId,
                approvedName,
                entity.getScheduledAt(),
                entity.getPublishedAt(),
                creatorId,
                creatorName,
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
