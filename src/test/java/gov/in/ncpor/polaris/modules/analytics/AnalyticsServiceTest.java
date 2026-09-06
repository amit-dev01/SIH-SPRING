package gov.in.ncpor.polaris.modules.analytics;

import gov.in.ncpor.polaris.domain.enums.ExpeditionStatus;
import gov.in.ncpor.polaris.domain.enums.SocialPlatform;
import gov.in.ncpor.polaris.domain.repository.ActivityLogRepository;
import gov.in.ncpor.polaris.domain.repository.DatasetRepository;
import gov.in.ncpor.polaris.domain.repository.ExpeditionRepository;
import gov.in.ncpor.polaris.domain.repository.GeneratedContentRepository;
import gov.in.ncpor.polaris.domain.repository.MediaRepository;
import gov.in.ncpor.polaris.domain.repository.PublicationRepository;
import gov.in.ncpor.polaris.domain.repository.UserRepository;
import gov.in.ncpor.polaris.modules.analytics.dto.AnalyticsOverviewResponse;
import gov.in.ncpor.polaris.modules.analytics.dto.PopularItemsResponse;
import gov.in.ncpor.polaris.modules.analytics.dto.TimelineEventResponse;
import gov.in.ncpor.polaris.modules.stations.StationsService;
import gov.in.ncpor.polaris.modules.stations.dto.StationSummaryResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnalyticsServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private ExpeditionRepository expeditionRepository;

    @Mock
    private PublicationRepository publicationRepository;

    @Mock
    private DatasetRepository datasetRepository;

    @Mock
    private MediaRepository mediaRepository;

    @Mock
    private GeneratedContentRepository generatedContentRepository;

    @Mock
    private ActivityLogRepository activityLogRepository;

    @Mock
    private StationsService stationsService;

    private AnalyticsService analyticsService;

    @BeforeEach
    void setUp() {
        analyticsService = new AnalyticsService(
                userRepository,
                expeditionRepository,
                publicationRepository,
                datasetRepository,
                mediaRepository,
                generatedContentRepository,
                activityLogRepository,
                stationsService
        );
    }

    @Test
    @DisplayName("Should generate analytics overview KPI dashboard metrics")
    void getOverview_Success() {
        when(userRepository.count()).thenReturn(10L);
        when(expeditionRepository.countByStatus(ExpeditionStatus.ONGOING)).thenReturn(2L);
        when(mediaRepository.sumFileSize()).thenReturn(50_000_000L);
        when(datasetRepository.sumFileSize()).thenReturn(80_000_000L);
        when(datasetRepository.sumDownloadCount()).thenReturn(300L);

        AnalyticsOverviewResponse overview = analyticsService.getOverview();
        assertThat(overview).isNotNull();
        assertThat(overview.totalUsers()).isGreaterThanOrEqualTo(10L);
        assertThat(overview.activeExpeditions()).isGreaterThanOrEqualTo(2L);
        assertThat(overview.storageUsedBytes()).isGreaterThan(0L);
        assertThat(overview.formattedStorageUsed()).isNotBlank();
        assertThat(overview.aiGenerationStats()).containsKey(SocialPlatform.TWITTER.name());
    }

    @Test
    @DisplayName("Should return top 5 popular datasets, publications, and stations")
    void getPopular_Success() {
        when(datasetRepository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(Collections.emptyList()));
        when(publicationRepository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(Collections.emptyList()));

        StationSummaryResponse bharati = new StationSummaryResponse("stn-1", "bharati", "Bharati", "भारती", "Antarctica", -69.4, 76.1, 35, 2012, "ACTIVE", 24, null);
        when(stationsService.getAllStations()).thenReturn(List.of(bharati));

        PopularItemsResponse popular = analyticsService.getPopular();
        assertThat(popular).isNotNull();
        assertThat(popular.topDatasets()).isNotEmpty();
        assertThat(popular.topPublications()).isNotEmpty();
        assertThat(popular.topStations()).isNotEmpty();
    }

    @Test
    @DisplayName("Should return chronological timeline from 1981 Operation Gangotri to present")
    void getTimeline_Success() {
        List<TimelineEventResponse> timeline = analyticsService.getTimeline();
        assertThat(timeline).isNotEmpty();
        assertThat(timeline.get(0).year()).isEqualTo(1981);
        assertThat(timeline.get(0).title()).contains("Operation Gangotri");
        assertThat(timeline.stream().anyMatch(t -> t.title().contains("Bharati"))).isTrue();
        assertThat(timeline.stream().anyMatch(t -> t.title().contains("Indian Antarctic Act"))).isTrue();
    }
}
