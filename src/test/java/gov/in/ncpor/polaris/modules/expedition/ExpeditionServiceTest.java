package gov.in.ncpor.polaris.modules.expedition;

import gov.in.ncpor.polaris.domain.entity.Expedition;
import gov.in.ncpor.polaris.domain.enums.ExpeditionStatus;
import gov.in.ncpor.polaris.domain.enums.Region;
import gov.in.ncpor.polaris.domain.repository.DatasetRepository;
import gov.in.ncpor.polaris.domain.repository.ExpeditionRepository;
import gov.in.ncpor.polaris.domain.repository.MediaRepository;
import gov.in.ncpor.polaris.domain.repository.PublicationRepository;
import gov.in.ncpor.polaris.domain.repository.UserRepository;
import gov.in.ncpor.polaris.modules.expedition.dto.ExpeditionRequest;
import gov.in.ncpor.polaris.modules.expedition.dto.ExpeditionResponse;
import gov.in.ncpor.polaris.modules.expedition.dto.ExpeditionStatsResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExpeditionServiceTest {

    @Mock
    private ExpeditionRepository expeditionRepository;

    @Mock
    private PublicationRepository publicationRepository;

    @Mock
    private MediaRepository mediaRepository;

    @Mock
    private DatasetRepository datasetRepository;

    @Mock
    private UserRepository userRepository;

    private ExpeditionService expeditionService;

    @BeforeEach
    void setUp() {
        expeditionService = new ExpeditionService(
                expeditionRepository,
                publicationRepository,
                mediaRepository,
                datasetRepository,
                userRepository
        );
    }

    @Test
    @DisplayName("Should resolve expedition by slug and return aggregated asset counts")
    void getExpeditionByIdOrSlug_shouldResolveBySlugAndAggregateCounts() {
        UUID expId = UUID.randomUUID();
        Expedition exp = new Expedition();
        exp.setId(expId);
        exp.setSlug("43-isea");
        exp.setTitle("43rd Indian Scientific Expedition to Antarctica");
        exp.setRegion(Region.ANTARCTIC);
        exp.setStatus(ExpeditionStatus.COMPLETED);

        when(expeditionRepository.findBySlug("43-isea")).thenReturn(Optional.of(exp));
        when(publicationRepository.countByExpeditionId(expId)).thenReturn(12L);
        when(mediaRepository.countByExpeditionId(expId)).thenReturn(34L);
        when(datasetRepository.countByExpeditionId(expId)).thenReturn(5L);

        ExpeditionResponse response = expeditionService.getExpeditionByIdOrSlug("43-isea");

        assertNotNull(response);
        assertEquals(expId, response.id());
        assertEquals("43-isea", response.slug());
        assertEquals(12L, response.publicationsCount());
        assertEquals(34L, response.mediaCount());
        assertEquals(5L, response.datasetsCount());
    }

    @Test
    @DisplayName("Should compute correct aggregate total statistics for expedition")
    void getExpeditionStats_shouldComputeCorrectTotal() {
        UUID expId = UUID.randomUUID();
        Expedition exp = new Expedition();
        exp.setId(expId);
        exp.setSlug("arctic-2024");
        exp.setTitle("Indian Arctic Expedition 2024");

        when(expeditionRepository.findBySlug("arctic-2024")).thenReturn(Optional.of(exp));
        when(publicationRepository.countByExpeditionId(expId)).thenReturn(8L);
        when(mediaRepository.countByExpeditionId(expId)).thenReturn(15L);
        when(datasetRepository.countByExpeditionId(expId)).thenReturn(3L);

        ExpeditionStatsResponse stats = expeditionService.getExpeditionStats("arctic-2024");

        assertNotNull(stats);
        assertEquals(8L, stats.publicationsCount());
        assertEquals(15L, stats.mediaCount());
        assertEquals(3L, stats.datasetsCount());
        assertEquals(26L, stats.totalAssetsCount());
    }

    @Test
    @DisplayName("Should create expedition and automatically sanitize slug")
    void createExpedition_shouldGenerateUniqueSlug() {
        ExpeditionRequest request = new ExpeditionRequest(
                "Southern Ocean Research 2025",
                null,
                "Marine survey description",
                "Summary",
                Region.SOUTHERN_OCEAN,
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 3, 1),
                ExpeditionStatus.PLANNED,
                null
        );

        when(expeditionRepository.existsBySlug("southern-ocean-research-2025")).thenReturn(false);
        when(expeditionRepository.save(any(Expedition.class))).thenAnswer(invocation -> {
            Expedition e = invocation.getArgument(0);
            e.setId(UUID.randomUUID());
            return e;
        });

        ExpeditionResponse response = expeditionService.createExpedition(request, null);

        assertNotNull(response);
        assertEquals("southern-ocean-research-2025", response.slug());
        assertEquals("Southern Ocean Research 2025", response.title());
        verify(expeditionRepository).save(any(Expedition.class));
    }
}
