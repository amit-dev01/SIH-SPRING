package gov.in.ncpor.polaris.modules.publication.dto;

import java.util.Map;

/**
 * Publication trajectory trends (5-year publication counts) and regional distribution.
 */
public record PublicationStatsResponse(
        long totalPublications,
        Map<Integer, Long> yearlyTrajectory,
        Map<String, Long> regionalDistribution
) {}
