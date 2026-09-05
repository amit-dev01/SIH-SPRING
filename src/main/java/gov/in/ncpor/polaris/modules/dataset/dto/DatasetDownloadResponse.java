package gov.in.ncpor.polaris.modules.dataset.dto;

import java.util.UUID;

/**
 * Response payload returned upon requesting a dataset download.
 */
public record DatasetDownloadResponse(
        UUID id,
        String title,
        String downloadUrl,
        int downloadCount,
        String format,
        String license
) {}
