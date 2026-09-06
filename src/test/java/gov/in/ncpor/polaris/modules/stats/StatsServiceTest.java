package gov.in.ncpor.polaris.modules.stats;

import gov.in.ncpor.polaris.domain.enums.ExpeditionStatus;
import gov.in.ncpor.polaris.domain.repository.DatasetRepository;
import gov.in.ncpor.polaris.domain.repository.ExpeditionRepository;
import gov.in.ncpor.polaris.domain.repository.PublicationRepository;
import gov.in.ncpor.polaris.modules.stations.StationsService;
import gov.in.ncpor.polaris.modules.stations.dto.StationSummaryResponse;
import gov.in.ncpor.polaris.modules.stats.dto.PortalStatsResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StatsServiceTest {

    @Mock
    private DatasetRepository datasetRepository;

    @Mock
    private ExpeditionRepository expeditionRepository;

    @Mock
    private PublicationRepository publicationRepository;

    @Mock
    private StationsService stationsService;

    private StatsService statsService;

    @BeforeEach
    void setUp() {
        statsService = new StatsService(
                datasetRepository,
                expeditionRepository,
                publicationRepository,
                stationsService
        );
    }

    @Test
    @DisplayName("Should aggregate portal statistics correctly combining baseline and live repository counts")
    void getPortalStats_CalculatesMetricsCorrectly() {
        when(datasetRepository.count()).thenReturn(15L);
        when(datasetRepository.sumDownloadCount()).thenReturn(350L);
        when(expeditionRepository.countByStatus(ExpeditionStatus.COMPLETED)).thenReturn(3L);
        when(publicationRepository.count()).thenReturn(12L);

        StationSummaryResponse active1 = new StationSummaryResponse("stn-1", "bharati", "Bharati", "भारती", "Antarctica", -69.4, 76.1, 35, 2012, "ACTIVE", 24, null);
        StationSummaryResponse active2 = new StationSummaryResponse("stn-2", "maitri", "Maitri", "मैत्री", "Antarctica", -70.7, 11.7, 117, 1989, "ACTIVE", 25, null);
        StationSummaryResponse active3 = new StationSummaryResponse("stn-3", "himadri", "Himadri", "हिमाद्रि", "Arctic", 78.9, 11.9, 20, 2008, "ACTIVE", 8, null);
        StationSummaryResponse active4 = new StationSummaryResponse("stn-4", "himansh", "Himansh", "हिंमांश", "Himalaya", 32.4, 77.6, 4080, 2016, "ACTIVE", 6, null);
        StationSummaryResponse active5 = new StationSummaryResponse("stn-5", "indarc", "IndARC", "इंडआर्क", "Arctic", 78.9, 12.0, -192, 2014, "ACTIVE", 0, null);
        StationSummaryResponse decom = new StationSummaryResponse("stn-6", "dakshin-gangotri", "Dakshin Gangotri", "दक्षिण गंगोत्री", "Antarctica", -70.0, 12.0, 0, 1983, "DECOMMISSIONED", 0, null);

        when(stationsService.getAllStations()).thenReturn(List.of(active1, active2, active3, active4, active5, decom));

        PortalStatsResponse stats = statsService.getPortalStats();

        assertThat(stats).isNotNull();
        assertThat(stats.totalDatasets()).isEqualTo(StatsService.BASELINE_DATASETS + 15L);
        assertThat(stats.activeStations()).isEqualTo(5L);
        assertThat(stats.completedExpeditions()).isEqualTo(StatsService.BASELINE_COMPLETED_EXPEDITIONS + 3L);
        assertThat(stats.publishedPapers()).isEqualTo(StatsService.BASELINE_PUBLISHED_PAPERS + 12L);
        assertThat(stats.totalDownloads()).isEqualTo(StatsService.BASELINE_TOTAL_DOWNLOADS + 350L);
        assertThat(stats.regionsCovered()).isEqualTo(4);
        assertThat(stats.lastUpdated()).isNotNull();
    }
}
