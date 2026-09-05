package gov.in.ncpor.polaris.modules.expedition.dto;

import java.util.UUID;

/**
 * Aggregated statistics for an expedition (publications, media, datasets).
 */
public record ExpeditionStatsResponse(
        UUID id,
        String slug,
        String title,
        long publicationsCount,
        long mediaCount,
        long datasetsCount,
        long totalAssetsCount
) {}
