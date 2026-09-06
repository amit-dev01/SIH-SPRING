package gov.in.ncpor.polaris.modules.search.dto;

import java.util.Map;

public record SearchResultItem(
        String id,
        String type,
        String title,
        String description,
        String snippet,
        double relevanceScore,
        String url,
        Map<String, Object> metadata
) {}
