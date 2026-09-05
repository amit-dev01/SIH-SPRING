package gov.in.ncpor.polaris.modules.publication;

import gov.in.ncpor.polaris.domain.entity.Publication;
import gov.in.ncpor.polaris.domain.entity.ScientificEmbedding;
import gov.in.ncpor.polaris.domain.enums.Region;
import gov.in.ncpor.polaris.domain.repository.ExpeditionRepository;
import gov.in.ncpor.polaris.domain.repository.PublicationRepository;
import gov.in.ncpor.polaris.domain.repository.ScientificEmbeddingRepository;
import gov.in.ncpor.polaris.domain.repository.UserRepository;
import gov.in.ncpor.polaris.modules.embeddings.EmbeddingService;
import gov.in.ncpor.polaris.modules.publication.dto.PublicationRequest;
import gov.in.ncpor.polaris.modules.publication.dto.PublicationResponse;
import gov.in.ncpor.polaris.modules.publication.dto.PublicationStatsResponse;
import gov.in.ncpor.polaris.services.storage.StorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PublicationServiceTest {

    @Mock
    private PublicationRepository publicationRepository;

    @Mock
    private ExpeditionRepository expeditionRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private StorageService storageService;

    @Mock
    private EmbeddingService embeddingService;

    @Mock
    private ScientificEmbeddingRepository scientificEmbeddingRepository;

    private PublicationService publicationService;

    @BeforeEach
    void setUp() {
        publicationService = new PublicationService(
                publicationRepository,
                expeditionRepository,
                userRepository,
                storageService,
                embeddingService,
                scientificEmbeddingRepository
        );
    }

    @Test
    @DisplayName("Should resolve publication by DOI")
    void getPublicationByIdOrDoi_shouldResolveByDoi() {
        String doi = "10.1016/j.polar.2024.01.002";
        Publication pub = new Publication();
        pub.setId(UUID.randomUUID());
        pub.setTitle("Glacial Dynamics of Larsemann Hills");
        pub.setDoi(doi);
        pub.setJournal("Polar Science");
        pub.setAuthors(List.of("A. Sharma", "R. Mohan"));

        when(publicationRepository.findByDoi(doi)).thenReturn(Optional.of(pub));

        PublicationResponse response = publicationService.getPublicationByIdOrDoi(doi);

        assertNotNull(response);
        assertEquals("Glacial Dynamics of Larsemann Hills", response.title());
        assertEquals(doi, response.doi());
        assertEquals(2, response.authors().size());
    }

    @Test
    @DisplayName("Should calculate 5-year trajectory and regional stats")
    void getPublicationStats_shouldAggregateYearlyAndRegionalData() {
        when(publicationRepository.count()).thenReturn(50L);
        when(publicationRepository.countPublicationsByYear()).thenReturn(List.<Object[]>of(
                new Object[]{2024, 15L},
                new Object[]{2023, 12L}
        ));
        when(publicationRepository.countPublicationsByRegion()).thenReturn(List.<Object[]>of(
                new Object[]{Region.ANTARCTIC, 25L},
                new Object[]{Region.ARCTIC, 15L}
        ));

        PublicationStatsResponse stats = publicationService.getPublicationStats();

        assertNotNull(stats);
        assertEquals(50L, stats.totalPublications());
        assertEquals(15L, stats.yearlyTrajectory().get(2024));
        assertEquals(12L, stats.yearlyTrajectory().get(2023));
        assertEquals(25L, stats.regionalDistribution().get("ANTARCTIC"));
        assertEquals(15L, stats.regionalDistribution().get("ARCTIC"));
    }

    @Test
    @DisplayName("Should upload PDF to polar-publications and generate RAG embedding")
    void createPublication_shouldUploadPdfAndUpsertScientificEmbedding() {
        PublicationRequest request = new PublicationRequest(
                "Microplastics in Arctic Snow",
                "Abstract on microplastic concentration",
                List.of("P. Roy", "S. Kumar"),
                "Environmental Pollution",
                "10.1016/j.envpol.2024.03.010",
                LocalDate.now(),
                null,
                null
        );

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "paper.pdf",
                "application/pdf",
                "dummy pdf bytes".getBytes()
        );

        when(storageService.getPublicationsBucket()).thenReturn("polar-publications");
        when(storageService.uploadFile(eq("polar-publications"), anyString(), any(byte[].class), eq("application/pdf")))
                .thenReturn("https://cdn.ncpor.res.in/polar-publications/paper.pdf");

        when(publicationRepository.save(any(Publication.class))).thenAnswer(inv -> {
            Publication p = inv.getArgument(0);
            p.setId(UUID.randomUUID());
            return p;
        });

        when(embeddingService.generateEmbedding(anyString())).thenReturn(new float[768]);

        PublicationResponse response = publicationService.createPublication(request, file, null);

        assertNotNull(response);
        assertEquals("Microplastics in Arctic Snow", response.title());
        assertEquals("https://cdn.ncpor.res.in/polar-publications/paper.pdf", response.pdfUrl());

        verify(storageService).uploadFile(eq("polar-publications"), anyString(), any(byte[].class), eq("application/pdf"));
        verify(embeddingService).generateEmbedding(anyString());
        verify(scientificEmbeddingRepository).save(any(ScientificEmbedding.class));
    }
}
