package gov.in.ncpor.polaris.modules.dataset.dto;

import gov.in.ncpor.polaris.domain.entity.Dataset;
import gov.in.ncpor.polaris.domain.enums.DatasetFormat;
import gov.in.ncpor.polaris.domain.enums.Region;

import java.time.Instant;
import java.time.ZoneId;
import java.util.UUID;

/**
 * Open-access scientific dataset representation with standardized scientific citation.
 */
public record DatasetResponse(
        UUID id,
        String title,
        String description,
        DatasetFormat format,
        String fileUrl,
        Long fileSize,
        int downloadCount,
        String doi,
        String license,
        UUID expeditionId,
        String expeditionTitle,
        Region region,
        String citation,
        Instant createdAt,
        Instant updatedAt
) {
    public static DatasetResponse fromEntity(Dataset ds) {
        UUID expId = ds.getExpedition() != null ? ds.getExpedition().getId() : null;
        String expTitle = ds.getExpedition() != null ? ds.getExpedition().getTitle() : null;
        Region region = ds.getExpedition() != null ? ds.getExpedition().getRegion() : null;

        int year = ds.getCreatedAt() != null
                ? ds.getCreatedAt().atZone(ZoneId.systemDefault()).getYear()
                : 2024;
        String doiStr = ds.getDoi() != null ? ds.getDoi() : "N/A";
        String citation = String.format("NCPOR Polar Data Centre. (%d). %s [Data set]. National Centre for Polar and Ocean Research, MoES, India. DOI: %s",
                year, ds.getTitle(), doiStr);

        return new DatasetResponse(
                ds.getId(),
                ds.getTitle(),
                ds.getDescription(),
                ds.getFormat(),
                ds.getFileUrl(),
                ds.getFileSize(),
                ds.getDownloadCount(),
                ds.getDoi(),
                ds.getLicense(),
                expId,
                expTitle,
                region,
                citation,
                ds.getCreatedAt(),
                ds.getUpdatedAt()
        );
    }
}
