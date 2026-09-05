package gov.in.ncpor.polaris.modules.media.dto;

import gov.in.ncpor.polaris.domain.entity.Media;
import gov.in.ncpor.polaris.domain.entity.Tag;
import gov.in.ncpor.polaris.domain.enums.MediaType;

import java.time.Instant;
import java.util.Collections;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public record MediaResponse(
        UUID id,
        String title,
        String description,
        MediaType type,
        String fileUrl,
        String thumbnailUrl,
        Long fileSize,
        String mimeType,
        Double locationLat,
        Double locationLng,
        Instant capturedAt,
        UUID expeditionId,
        String expeditionTitle,
        UUID uploadedById,
        String uploadedByName,
        Set<String> tags,
        Instant createdAt,
        Instant updatedAt
) {
    public static MediaResponse fromEntity(Media media) {
        if (media == null) return null;

        Set<String> tagNames = media.getTags() != null
                ? media.getTags().stream().map(Tag::getName).collect(Collectors.toSet())
                : Collections.emptySet();

        UUID expId = media.getExpedition() != null ? media.getExpedition().getId() : null;
        String expTitle = media.getExpedition() != null ? media.getExpedition().getTitle() : null;
        UUID uploaderId = media.getUploadedBy() != null ? media.getUploadedBy().getId() : null;
        String uploaderName = media.getUploadedBy() != null ? media.getUploadedBy().getName() : null;

        return new MediaResponse(
                media.getId(),
                media.getTitle(),
                media.getDescription(),
                media.getType(),
                media.getFileUrl(),
                media.getThumbnailUrl(),
                media.getFileSize(),
                media.getMimeType(),
                media.getLocationLat(),
                media.getLocationLng(),
                media.getCapturedAt(),
                expId,
                expTitle,
                uploaderId,
                uploaderName,
                tagNames,
                media.getCreatedAt(),
                media.getUpdatedAt()
        );
    }
}
