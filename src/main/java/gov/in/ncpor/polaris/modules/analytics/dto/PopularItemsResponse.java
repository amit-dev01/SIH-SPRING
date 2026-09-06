package gov.in.ncpor.polaris.modules.analytics.dto;

import java.util.List;

public record PopularItemsResponse(
        List<PopularItem> topDatasets,
        List<PopularItem> topPublications,
        List<PopularItem> topStations
) {
    public record PopularItem(
            String id,
            String title,
            String category,
            String metricLabel,
            long metricValue,
            String url
    ) {}
}
