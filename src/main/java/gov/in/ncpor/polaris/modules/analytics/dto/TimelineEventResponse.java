package gov.in.ncpor.polaris.modules.analytics.dto;

public record TimelineEventResponse(
        int year,
        String title,
        String description,
        String region,
        String milestoneType,
        String tag
) {}
