package gov.in.ncpor.polaris.modules.search.dto;

import java.util.List;

public record SearchSuggestionResponse(
        String query,
        List<SuggestionItem> suggestions
) {
    public record SuggestionItem(
            String text,
            String type,
            double score
    ) {}
}
