package gov.in.ncpor.polaris.modules.expedition.dto;

import gov.in.ncpor.polaris.domain.entity.Expedition;
import gov.in.ncpor.polaris.domain.enums.ExpeditionStatus;
import gov.in.ncpor.polaris.domain.enums.Region;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Detailed representation of a scientific expedition including related assets counts.
 */
public record ExpeditionResponse(
        UUID id,
        String slug,
        String title,
        String description,
        String summary,
        Region region,
        LocalDate startDate,
        LocalDate endDate,
        ExpeditionStatus status,
        String coverImageUrl,
        long publicationsCount,
        long mediaCount,
        long datasetsCount,
        Instant createdAt,
        Instant updatedAt
) {
    public static ExpeditionResponse fromEntity(Expedition exp, long pubCount, long mediaCount, long datasetCount) {
        return new ExpeditionResponse(
                exp.getId(),
                exp.getSlug(),
                exp.getTitle(),
                exp.getDescription(),
                exp.getSummary(),
                exp.getRegion(),
                exp.getStartDate(),
                exp.getEndDate(),
                exp.getStatus(),
                exp.getCoverImageUrl(),
                pubCount,
                mediaCount,
                datasetCount,
                exp.getCreatedAt(),
                exp.getUpdatedAt()
        );
    }
}
