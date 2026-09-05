package gov.in.ncpor.polaris.modules.stations.dto;

/**
 * Summary view of a polar research station with telemetry snapshot.
 */
public record StationSummaryResponse(
        String id,
        String slug,
        String name,
        String hindiName,
        String region,
        double latitude,
        double longitude,
        double elevationMeters,
        int establishedYear,
        String status,
        int activeObservers,
        StationTelemetry weather
) {}
