package gov.in.ncpor.polaris.modules.analytics.dto;

import java.time.Instant;
import java.util.UUID;

public record ContentCalendarItem(
        UUID id,
        String platform,
        String status,
        String titleOrSnippet,
        Instant scheduledAt,
        Instant publishedAt,
        String sourceType,
        UUID sourceId
) {}
