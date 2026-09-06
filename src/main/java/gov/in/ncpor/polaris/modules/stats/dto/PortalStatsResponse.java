package gov.in.ncpor.polaris.modules.stats.dto;

import java.time.Instant;

public record PortalStatsResponse(
        long totalDatasets,
        long activeStations,
        long completedExpeditions,
        long publishedPapers,
        long totalDownloads,
        int regionsCovered,
        Instant lastUpdated
) {}
