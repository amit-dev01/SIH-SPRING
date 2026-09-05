package gov.in.ncpor.polaris.modules.map.dto;

/**
 * Station map marker combined with active expedition activity and research asset metrics.
 */
public record StationExpeditionMarker(
        String stationId,
        String slug,
        String stationName,
        String hindiName,
        String region,
        double latitude,
        double longitude,
        double elevationMeters,
        String status,
        int activeObservers,
        long activeExpeditionsCount,
        long totalPublicationsCount,
        long totalDatasetsCount
) {}
