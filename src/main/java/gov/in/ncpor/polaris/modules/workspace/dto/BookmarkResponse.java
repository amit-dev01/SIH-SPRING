package gov.in.ncpor.polaris.modules.workspace.dto;

import gov.in.ncpor.polaris.domain.entity.Bookmark;

import java.time.Instant;
import java.util.UUID;

public record BookmarkResponse(
        UUID id,
        String entityId,
        String entityType,
        String title,
        String url,
        Instant createdAt
) {
    public static BookmarkResponse fromEntity(Bookmark b) {
        return new BookmarkResponse(
                b.getId(),
                b.getEntityId(),
                b.getEntityType(),
                b.getTitle(),
                b.getUrl(),
                b.getCreatedAt()
        );
    }
}
