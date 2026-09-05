package gov.in.ncpor.polaris.modules.stations.dto;

import gov.in.ncpor.polaris.modules.dataset.dto.DatasetResponse;

import java.util.List;

/**
 * Detailed profile of a polar research station with facilities, scientific programs, and linked datasets.
 */
public record StationDetailResponse(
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
        String description,
        List<String> facilities,
        List<String> scientificPrograms,
        StationTelemetry weather,
        List<DatasetResponse> linkedDatasets,
        long totalDatasetsCount
) {}
