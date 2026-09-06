package gov.in.ncpor.polaris.modules.search.dto;

import java.util.List;
import java.util.Map;

public record FederatedSearchResponse(
        String query,
        String typeFilter,
        long totalResults,
        int page,
        int limit,
        int totalPages,
        List<SearchResultItem> results,
        Map<String, Long> groupedCounts,
        Map<String, List<SearchResultItem>> groupedResults
) {}
