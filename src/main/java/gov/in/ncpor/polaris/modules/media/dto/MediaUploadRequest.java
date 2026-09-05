package gov.in.ncpor.polaris.modules.media.dto;

import gov.in.ncpor.polaris.domain.enums.MediaType;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record MediaUploadRequest(
        String title,
        String description,
        MediaType type,
        UUID expeditionId,
        Double locationLat,
        Double locationLng,
        Instant capturedAt,
        List<String> tags
) {}
