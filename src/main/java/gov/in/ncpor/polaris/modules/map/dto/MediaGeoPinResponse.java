package gov.in.ncpor.polaris.modules.map.dto;

import gov.in.ncpor.polaris.domain.enums.MediaType;

import java.time.Instant;
import java.util.UUID;

/**
 * Geo-tagged media asset pin for interactive GIS map exploration.
 */
public record MediaGeoPinResponse(
        UUID id,
        String title,
        MediaType type,
        String fileUrl,
        String thumbnailUrl,
        double latitude,
        double longitude,
        UUID expeditionId,
        String expeditionTitle,
        Instant capturedAt
) {}
