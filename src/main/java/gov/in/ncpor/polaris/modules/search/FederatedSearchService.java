package gov.in.ncpor.polaris.modules.search;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import gov.in.ncpor.polaris.domain.entity.Dataset;
import gov.in.ncpor.polaris.domain.entity.Expedition;
import gov.in.ncpor.polaris.domain.entity.Media;
import gov.in.ncpor.polaris.domain.entity.Publication;
import gov.in.ncpor.polaris.domain.repository.DatasetRepository;
import gov.in.ncpor.polaris.domain.repository.ExpeditionRepository;
import gov.in.ncpor.polaris.domain.repository.MediaRepository;
import gov.in.ncpor.polaris.domain.repository.PublicationRepository;
import gov.in.ncpor.polaris.modules.search.dto.FederatedSearchResponse;
import gov.in.ncpor.polaris.modules.search.dto.SearchResultItem;
import gov.in.ncpor.polaris.modules.search.dto.SearchSuggestionResponse;
import gov.in.ncpor.polaris.modules.search.dto.SearchType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Enterprise federated search engine aggregating expeditions, publications,
 * multimedia assets, and open datasets with relevance scoring, snippet extraction,
 * and high-speed Caffeine-cached autocomplete.
 */
@Service
public class FederatedSearchService {

    private static final Logger log = LoggerFactory.getLogger(FederatedSearchService.class);

    private static final List<String> CURATED_SEARCH_TERMS = List.of(
            "Albedo feedback",
            "Antarctic sea-ice dynamics",
            "Arctic Amplification",
            "Black Carbon aerosols",
            "Bharati Station Larsemann Hills",
            "Blue Ice Runway",
            "Calving and iceberg dynamics",
            "Chandra Basin glaciers",
            "Cryoconite holes",
            "Dakshin Gangotri ice shelf",
            "Firn core paleoclimate",
            "Himadri Station Ny-Ålesund",
            "Himansh Station 4080m",
            "IndARC Kongsfjorden mooring",
            "Indian Antarctic Act 2022",
            "Katabatic wind blizzards",
            "Maitri Station Schirmacher Oasis",
            "Mass balance Sutri Dhaka",
            "Monsoon teleconnections",
            "Nunatak geology",
            "Polynya latent heat",
            "Radio Maitri polar bulletin",
            "Southern Ocean carbon sink"
    );

    private static final List<String> POLAR_STATIONS = List.of(
            "Bharati",
            "Maitri",
            "Himadri",
            "Himansh",
            "IndARC",
            "Dakshin Gangotri"
    );

    private final ExpeditionRepository expeditionRepository;
    private final PublicationRepository publicationRepository;
    private final MediaRepository mediaRepository;
    private final DatasetRepository datasetRepository;

    // High-performance Caffeine cache for autocomplete suggestions (10 min TTL, sub-30ms response)
    private final Cache<String, List<SearchSuggestionResponse.SuggestionItem>> suggestionCache = Caffeine.newBuilder()
            .expireAfterWrite(Duration.ofMinutes(10))
            .maximumSize(5_000)
            .build();

    public FederatedSearchService(ExpeditionRepository expeditionRepository,
                                  PublicationRepository publicationRepository,
                                  MediaRepository mediaRepository,
                                  DatasetRepository datasetRepository) {
        this.expeditionRepository = expeditionRepository;
        this.publicationRepository = publicationRepository;
        this.mediaRepository = mediaRepository;
        this.datasetRepository = datasetRepository;
    }

    /**
     * Executes federated search across all four entities with relevance ranking,
     * highlight snippet generation, and unified + grouped result structures.
     */
    @Transactional(readOnly = true)
    public FederatedSearchResponse search(String query, String typeFilter, int page, int limit) {
        String cleanQuery = (query != null) ? query.trim() : "";
        SearchType filter = SearchType.fromString(typeFilter);
        int safePage = Math.max(1, page);
        int safeLimit = Math.max(1, Math.min(100, limit));

        if (cleanQuery.isBlank()) {
            return new FederatedSearchResponse(
                    cleanQuery,
                    filter.name(),
                    0,
                    safePage,
                    safeLimit,
                    0,
                    Collections.emptyList(),
                    Map.of("expeditions", 0L, "publications", 0L, "media", 0L, "datasets", 0L),
                    Map.of("expeditions", Collections.emptyList(), "publications", Collections.emptyList(),
                           "media", Collections.emptyList(), "datasets", Collections.emptyList())
            );
        }

        List<SearchResultItem> allItems = new ArrayList<>();
        Map<String, List<SearchResultItem>> groupedResults = new LinkedHashMap<>();
        groupedResults.put("expeditions", new ArrayList<>());
        groupedResults.put("publications", new ArrayList<>());
        groupedResults.put("media", new ArrayList<>());
        groupedResults.put("datasets", new ArrayList<>());

        PageRequest repoPageRequest = PageRequest.of(0, 100);

        // 1. Search Expeditions
        if (filter == SearchType.ALL || filter == SearchType.EXPEDITIONS) {
            try {
                Page<Expedition> expeditionPage = expeditionRepository.searchExpeditions(cleanQuery, repoPageRequest);
                for (Expedition exp : expeditionPage.getContent()) {
                    SearchResultItem item = mapExpedition(exp, cleanQuery);
                    allItems.add(item);
                    groupedResults.get("expeditions").add(item);
                }
            } catch (Exception e) {
                log.warn("Error searching expeditions: {}", e.getMessage());
            }
        }

        // 2. Search Publications
        if (filter == SearchType.ALL || filter == SearchType.PUBLICATIONS) {
            try {
                Page<Publication> publicationPage = publicationRepository.searchPublications(cleanQuery, repoPageRequest);
                for (Publication pub : publicationPage.getContent()) {
                    SearchResultItem item = mapPublication(pub, cleanQuery);
                    allItems.add(item);
                    groupedResults.get("publications").add(item);
                }
            } catch (Exception e) {
                log.warn("Error searching publications: {}", e.getMessage());
            }
        }

        // 3. Search Media
        if (filter == SearchType.ALL || filter == SearchType.MEDIA) {
            try {
                Page<Media> mediaPage = mediaRepository.searchMedia(cleanQuery, repoPageRequest);
                for (Media med : mediaPage.getContent()) {
                    SearchResultItem item = mapMedia(med, cleanQuery);
                    allItems.add(item);
                    groupedResults.get("media").add(item);
                }
            } catch (Exception e) {
                log.warn("Error searching media: {}", e.getMessage());
            }
        }

        // 4. Search Datasets
        if (filter == SearchType.ALL || filter == SearchType.DATASETS) {
            try {
                Page<Dataset> datasetPage = datasetRepository.searchDatasets(cleanQuery, repoPageRequest);
                for (Dataset ds : datasetPage.getContent()) {
                    SearchResultItem item = mapDataset(ds, cleanQuery);
                    allItems.add(item);
                    groupedResults.get("datasets").add(item);
                }
            } catch (Exception e) {
                log.warn("Error searching datasets: {}", e.getMessage());
            }
        }

        // Sort unified results by relevance score descending
        allItems.sort(Comparator.comparingDouble(SearchResultItem::relevanceScore).reversed());

        // Group counts
        Map<String, Long> groupedCounts = Map.of(
                "expeditions", (long) groupedResults.get("expeditions").size(),
                "publications", (long) groupedResults.get("publications").size(),
                "media", (long) groupedResults.get("media").size(),
                "datasets", (long) groupedResults.get("datasets").size()
        );

        // Pagination slice
        long totalResults = allItems.size();
        int totalPages = (int) Math.ceil((double) totalResults / safeLimit);
        int startIndex = (safePage - 1) * safeLimit;
        List<SearchResultItem> paginatedResults;

        if (startIndex >= allItems.size()) {
            paginatedResults = Collections.emptyList();
        } else {
            int endIndex = Math.min(startIndex + safeLimit, allItems.size());
            paginatedResults = allItems.subList(startIndex, endIndex);
        }

        return new FederatedSearchResponse(
                cleanQuery,
                filter.name(),
                totalResults,
                safePage,
                safeLimit,
                totalPages,
                paginatedResults,
                groupedCounts,
                groupedResults
        );
    }

    /**
     * Live prefix autocomplete providing top 6-8 search suggestions in < 30ms via Caffeine caching.
     */
    public SearchSuggestionResponse suggest(String query) {
        if (query == null || query.trim().length() < 2) {
            return new SearchSuggestionResponse(query != null ? query : "", Collections.emptyList());
        }

        String prefix = query.trim().toLowerCase(Locale.ROOT);

        List<SearchSuggestionResponse.SuggestionItem> suggestions = suggestionCache.get(prefix, key -> computeSuggestions(key));
        return new SearchSuggestionResponse(query.trim(), suggestions != null ? suggestions : Collections.emptyList());
    }

    private List<SearchSuggestionResponse.SuggestionItem> computeSuggestions(String prefix) {
        List<SearchSuggestionResponse.SuggestionItem> items = new ArrayList<>();

        // 1. Station Names
        for (String station : POLAR_STATIONS) {
            if (station.toLowerCase(Locale.ROOT).startsWith(prefix)) {
                items.add(new SearchSuggestionResponse.SuggestionItem(station, "STATION", 10.0));
            }
        }

        // 2. Curated Scientific Search Terms
        for (String term : CURATED_SEARCH_TERMS) {
            if (term.toLowerCase(Locale.ROOT).startsWith(prefix)
                    || term.toLowerCase(Locale.ROOT).contains(" " + prefix)) {
                items.add(new SearchSuggestionResponse.SuggestionItem(term, "TERM", 8.0));
            }
        }

        // 3. Publications Top Titles
        try {
            List<String> pubTitles = publicationRepository.findTopTitleSuggestions(prefix, PageRequest.of(0, 5));
            for (String title : pubTitles) {
                if (title != null && !title.isBlank()) {
                    items.add(new SearchSuggestionResponse.SuggestionItem(title, "PUBLICATION", 7.0));
                }
            }
        } catch (Exception e) {
            log.debug("Suggestion query failed on publication repository: {}", e.getMessage());
        }

        // 4. Expeditions Top Titles
        try {
            List<String> expTitles = expeditionRepository.findTopTitleSuggestions(prefix, PageRequest.of(0, 5));
            for (String title : expTitles) {
                if (title != null && !title.isBlank()) {
                    items.add(new SearchSuggestionResponse.SuggestionItem(title, "EXPEDITION", 6.0));
                }
            }
        } catch (Exception e) {
            log.debug("Suggestion query failed on expedition repository: {}", e.getMessage());
        }

        // Deduplicate by text, sort by score descending, limit to 8
        Map<String, SearchSuggestionResponse.SuggestionItem> deduplicated = new LinkedHashMap<>();
        for (SearchSuggestionResponse.SuggestionItem item : items) {
            String key = item.text().toLowerCase(Locale.ROOT);
            if (!deduplicated.containsKey(key) || deduplicated.get(key).score() < item.score()) {
                deduplicated.put(key, item);
            }
        }

        return deduplicated.values().stream()
                .sorted(Comparator.comparingDouble(SearchSuggestionResponse.SuggestionItem::score).reversed())
                .limit(8)
                .toList();
    }

    private SearchResultItem mapExpedition(Expedition e, String query) {
        double score = calculateRelevance(query, e.getTitle(), e.getDescription(), e.getSummary(),
                e.getRegion() != null ? e.getRegion().name() : "");
        String snippet = buildSnippet(query, e.getDescription() != null ? e.getDescription() : e.getSummary());

        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("region", e.getRegion() != null ? e.getRegion().name() : null);
        metadata.put("status", e.getStatus() != null ? e.getStatus().name() : null);
        metadata.put("slug", e.getSlug());
        metadata.put("startDate", e.getStartDate());
        metadata.put("endDate", e.getEndDate());
        metadata.put("coverImageUrl", e.getCoverImageUrl());

        return new SearchResultItem(
                e.getId() != null ? e.getId().toString() : e.getSlug(),
                "EXPEDITION",
                e.getTitle(),
                e.getSummary() != null ? e.getSummary() : e.getDescription(),
                snippet,
                score,
                "/api/v1/expeditions/" + (e.getSlug() != null ? e.getSlug() : e.getId()),
                metadata
        );
    }

    private SearchResultItem mapPublication(Publication p, String query) {
        String authorsJoined = p.getAuthors() != null ? String.join(", ", p.getAuthors()) : "";
        double score = calculateRelevance(query, p.getTitle(), p.getAbstractText(), p.getJournal(), authorsJoined);
        String snippet = buildSnippet(query, p.getAbstractText() != null ? p.getAbstractText() : p.getTitle());

        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("journal", p.getJournal());
        metadata.put("doi", p.getDoi());
        metadata.put("authors", p.getAuthors());
        metadata.put("publishedDate", p.getPublishedDate());
        metadata.put("pdfUrl", p.getPdfUrl());

        return new SearchResultItem(
                p.getId() != null ? p.getId().toString() : "",
                "PUBLICATION",
                p.getTitle(),
                p.getAbstractText(),
                snippet,
                score,
                "/api/v1/publications/" + p.getId(),
                metadata
        );
    }

    private SearchResultItem mapMedia(Media m, String query) {
        double score = calculateRelevance(query, m.getTitle(), m.getDescription(),
                m.getType() != null ? m.getType().name() : "", "");
        String snippet = buildSnippet(query, m.getDescription() != null ? m.getDescription() : m.getTitle());

        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("mediaType", m.getType() != null ? m.getType().name() : null);
        metadata.put("fileUrl", m.getFileUrl());
        metadata.put("thumbnailUrl", m.getThumbnailUrl());
        metadata.put("mimeType", m.getMimeType());

        return new SearchResultItem(
                m.getId() != null ? m.getId().toString() : "",
                "MEDIA",
                m.getTitle(),
                m.getDescription(),
                snippet,
                score,
                "/api/v1/media/" + m.getId(),
                metadata
        );
    }

    private SearchResultItem mapDataset(Dataset d, String query) {
        double score = calculateRelevance(query, d.getTitle(), d.getDescription(),
                d.getFormat() != null ? d.getFormat().name() : "", d.getDoi());
        String snippet = buildSnippet(query, d.getDescription() != null ? d.getDescription() : d.getTitle());

        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("format", d.getFormat() != null ? d.getFormat().name() : null);
        metadata.put("doi", d.getDoi());
        metadata.put("license", d.getLicense());
        metadata.put("downloadCount", d.getDownloadCount());
        metadata.put("fileUrl", d.getFileUrl());

        return new SearchResultItem(
                d.getId() != null ? d.getId().toString() : "",
                "DATASET",
                d.getTitle(),
                d.getDescription(),
                snippet,
                score,
                "/api/v1/datasets/" + d.getId(),
                metadata
        );
    }

    private double calculateRelevance(String query, String title, String description, String secondary, String tertiary) {
        double score = 1.0;
        String q = query.toLowerCase(Locale.ROOT);

        if (title != null) {
            String t = title.toLowerCase(Locale.ROOT);
            if (t.equals(q)) {
                score += 15.0;
            } else if (t.startsWith(q)) {
                score += 8.0;
            } else if (t.contains(q)) {
                score += 5.0;
            }
        }

        if (secondary != null && secondary.toLowerCase(Locale.ROOT).contains(q)) {
            score += 3.0;
        }

        if (tertiary != null && tertiary.toLowerCase(Locale.ROOT).contains(q)) {
            score += 2.5;
        }

        if (description != null && description.toLowerCase(Locale.ROOT).contains(q)) {
            score += 2.0;
        }

        return score;
    }

    private String buildSnippet(String query, String sourceText) {
        if (sourceText == null || sourceText.isBlank()) {
            return "";
        }

        String lowerText = sourceText.toLowerCase(Locale.ROOT);
        String lowerQuery = query.toLowerCase(Locale.ROOT);

        int idx = lowerText.indexOf(lowerQuery);
        if (idx == -1) {
            return sourceText.length() > 140 ? sourceText.substring(0, 137) + "..." : sourceText;
        }

        int start = Math.max(0, idx - 45);
        int end = Math.min(sourceText.length(), idx + query.length() + 55);

        String excerpt = sourceText.substring(start, end);
        if (start > 0) {
            excerpt = "..." + excerpt;
        }
        if (end < sourceText.length()) {
            excerpt = excerpt + "...";
        }

        // Add highlight markers (<mark>...</mark>)
        Pattern pattern = Pattern.compile(Pattern.quote(query), Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(excerpt);
        return matcher.replaceAll("<mark>$0</mark>");
    }
}
