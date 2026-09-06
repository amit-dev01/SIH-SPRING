package gov.in.ncpor.polaris.modules.analytics.dto;

import java.util.Map;

public record AnalyticsOverviewResponse(
        long totalUsers,
        long activeExpeditions,
        long storageUsedBytes,
        String formattedStorageUsed,
        long dailyDownloads,
        Map<String, Long> aiGenerationStats,
        Map<String, Long> contentStatusBreakdown
) {}
