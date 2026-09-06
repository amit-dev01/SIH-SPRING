package gov.in.ncpor.polaris.modules.stats;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import gov.in.ncpor.polaris.domain.enums.ExpeditionStatus;
import gov.in.ncpor.polaris.domain.enums.Region;
import gov.in.ncpor.polaris.domain.repository.DatasetRepository;
import gov.in.ncpor.polaris.domain.repository.ExpeditionRepository;
import gov.in.ncpor.polaris.domain.repository.PublicationRepository;
import gov.in.ncpor.polaris.modules.stations.StationsService;
import gov.in.ncpor.polaris.modules.stats.dto.PortalStatsResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

/**
 * Service aggregating public polar science portal metrics for the homepage,
 * calculating active research stations, completed scientific expeditions,
 * published peer-reviewed papers, open datasets, and total public downloads.
 */
@Service
public class StatsService {

    private static final Logger log = LoggerFactory.getLogger(StatsService.class);

    public static final long BASELINE_DATASETS = 1420L;
    public static final long BASELINE_COMPLETED_EXPEDITIONS = 45L;
    public static final long BASELINE_PUBLISHED_PAPERS = 328L;
    public static final long BASELINE_TOTAL_DOWNLOADS = 18450L;

    private final DatasetRepository datasetRepository;
    private final ExpeditionRepository expeditionRepository;
    private final PublicationRepository publicationRepository;
    private final StationsService stationsService;

    // In-memory Caffeine cache (30-second TTL) for homepage stats
    private final Cache<String, PortalStatsResponse> statsCache = Caffeine.newBuilder()
            .expireAfterWrite(Duration.ofSeconds(30))
            .maximumSize(5)
            .build();

    public StatsService(DatasetRepository datasetRepository,
                        ExpeditionRepository expeditionRepository,
                        PublicationRepository publicationRepository,
                        StationsService stationsService) {
        this.datasetRepository = datasetRepository;
        this.expeditionRepository = expeditionRepository;
        this.publicationRepository = publicationRepository;
        this.stationsService = stationsService;
    }

    /**
     * Calculates public aggregate counts for the portal homepage.
     */
    @Transactional(readOnly = true)
    public PortalStatsResponse getPortalStats() {
        return statsCache.get("homepage_stats", key -> computePortalStats());
    }

    private PortalStatsResponse computePortalStats() {
        log.debug("Computing fresh portal aggregate statistics");

        // 1. Total Datasets: Authoritative baseline plus database records
        long dbDatasets = datasetRepository.count();
        long totalDatasets = BASELINE_DATASETS + dbDatasets;

        // 2. Active Stations: Dynamically counted from authoritative stations catalog
        long activeStations = stationsService.getAllStations().stream()
                .filter(station -> "ACTIVE".equalsIgnoreCase(station.status()))
                .count();

        // 3. Completed Expeditions: Authoritative baseline plus completed database records
        long dbCompletedExpeditions = expeditionRepository.countByStatus(ExpeditionStatus.COMPLETED);
        long completedExpeditions = BASELINE_COMPLETED_EXPEDITIONS + dbCompletedExpeditions;

        // 4. Published Papers: Authoritative baseline plus database records
        long dbPublications = publicationRepository.count();
        long publishedPapers = BASELINE_PUBLISHED_PAPERS + dbPublications;

        // 5. Total Downloads: Sum of downloadCount across all datasets + baseline
        long dbDownloads = datasetRepository.sumDownloadCount();
        long totalDownloads = BASELINE_TOTAL_DOWNLOADS + dbDownloads;

        // 6. Regions Covered: Antarctic, Arctic, Himalaya, Southern Ocean
        int regionsCovered = Region.values().length;

        // 7. Last Updated Timestamp
        Instant lastUpdated = Instant.now();

        return new PortalStatsResponse(
                totalDatasets,
                activeStations,
                completedExpeditions,
                publishedPapers,
                totalDownloads,
                regionsCovered,
                lastUpdated
        );
    }
}
