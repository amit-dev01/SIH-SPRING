package gov.in.ncpor.polaris.modules.search;

import gov.in.ncpor.polaris.modules.search.dto.FederatedSearchResponse;
import gov.in.ncpor.polaris.modules.search.dto.SearchSuggestionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/v1/search", "/api/search"})
@Tag(name = "Federated Search Module", description = "Federated discovery engine across expeditions, research publications, media, and datasets with real-time prefix autocomplete")
public class SearchController {

    private final FederatedSearchService searchService;

    public SearchController(FederatedSearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping
    @Operation(summary = "Federated search across expeditions, publications, media, and datasets with relevance ranking and snippets")
    public ResponseEntity<FederatedSearchResponse> search(
            @RequestParam(name = "q", required = false, defaultValue = "") String query,
            @RequestParam(name = "type", required = false, defaultValue = "ALL") String type,
            @RequestParam(name = "page", required = false, defaultValue = "1") int page,
            @RequestParam(name = "limit", required = false, defaultValue = "20") int limit
    ) {
        FederatedSearchResponse response = searchService.search(query, type, page, limit);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/suggest")
    @Operation(summary = "High-speed live autocomplete suggestions for polar research terms, stations, and titles (< 30ms)")
    public ResponseEntity<SearchSuggestionResponse> suggest(
            @RequestParam(name = "q", required = false, defaultValue = "") String query
    ) {
        SearchSuggestionResponse response = searchService.suggest(query);
        return ResponseEntity.ok(response);
    }
}
