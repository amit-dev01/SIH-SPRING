package gov.in.ncpor.polaris.modules.dataset;

import gov.in.ncpor.polaris.domain.entity.ActivityLog;
import gov.in.ncpor.polaris.domain.entity.Dataset;
import gov.in.ncpor.polaris.domain.entity.ScientificEmbedding;
import gov.in.ncpor.polaris.domain.enums.DatasetFormat;
import gov.in.ncpor.polaris.domain.repository.ActivityLogRepository;
import gov.in.ncpor.polaris.domain.repository.DatasetRepository;
import gov.in.ncpor.polaris.domain.repository.ExpeditionRepository;
import gov.in.ncpor.polaris.domain.repository.ScientificEmbeddingRepository;
import gov.in.ncpor.polaris.domain.repository.UserRepository;
import gov.in.ncpor.polaris.modules.dataset.dto.DatasetDownloadResponse;
import gov.in.ncpor.polaris.modules.dataset.dto.DatasetRequest;
import gov.in.ncpor.polaris.modules.dataset.dto.DatasetResponse;
import gov.in.ncpor.polaris.modules.embeddings.EmbeddingService;
import gov.in.ncpor.polaris.services.storage.StorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DatasetServiceTest {

    @Mock
    private DatasetRepository datasetRepository;

    @Mock
    private ExpeditionRepository expeditionRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ActivityLogRepository activityLogRepository;

    @Mock
    private StorageService storageService;

    @Mock
    private EmbeddingService embeddingService;

    @Mock
    private ScientificEmbeddingRepository scientificEmbeddingRepository;

    private DatasetService datasetService;

    @BeforeEach
    void setUp() {
        datasetService = new DatasetService(
                datasetRepository,
                expeditionRepository,
                userRepository,
                activityLogRepository,
                storageService,
                embeddingService,
                scientificEmbeddingRepository
        );
    }

    @Test
    @DisplayName("Should return dataset by ID with standardized scientific citation")
    void getDatasetById_shouldReturnDatasetWithFormattedCitation() {
        UUID id = UUID.randomUUID();
        Dataset ds = new Dataset();
        ds.setId(id);
        ds.setTitle("Ny-Ålesund Aerosol Optical Depth");
        ds.setDescription("Solar radiation and aerosol measurements");
        ds.setFormat(DatasetFormat.NETCDF);
        ds.setFileUrl("https://polar-datasets.ncpor.res.in/nyalesund.nc");
        ds.setDoi("10.5281/zenodo.aod.2024");
        ds.setLicense("CC-BY-4.0");

        when(datasetRepository.findById(id)).thenReturn(Optional.of(ds));

        DatasetResponse response = datasetService.getDatasetById(id);

        assertNotNull(response);
        assertEquals("Ny-Ålesund Aerosol Optical Depth", response.title());
        assertEquals(DatasetFormat.NETCDF, response.format());
        assertNotNull(response.citation());
        assertTrue(response.citation().contains("Ny-Ålesund Aerosol Optical Depth"));
        assertTrue(response.citation().contains("10.5281/zenodo.aod.2024"));
    }

    @Test
    @DisplayName("Should atomically increment downloadCount and save ActivityLog")
    void downloadDataset_shouldIncrementDownloadCountAndRecordActivityLog() {
        UUID id = UUID.randomUUID();
        Dataset ds = new Dataset();
        ds.setId(id);
        ds.setTitle("Bharati AWS Surface Meteorology");
        ds.setFormat(DatasetFormat.CSV);
        ds.setFileUrl("https://polar-datasets.ncpor.res.in/bharati.csv");
        ds.setDownloadCount(42);
        ds.setLicense("CC-BY-4.0");

        when(datasetRepository.findById(id)).thenReturn(Optional.of(ds));

        DatasetDownloadResponse response = datasetService.downloadDataset(id, "192.168.1.100", null);

        assertNotNull(response);
        assertEquals(43, response.downloadCount());
        assertEquals("https://polar-datasets.ncpor.res.in/bharati.csv", response.downloadUrl());

        verify(datasetRepository).incrementDownloadCount(id);
        verify(activityLogRepository).save(any(ActivityLog.class));
    }

    @Test
    @DisplayName("Should upload dataset file to polar-datasets and create embedding")
    void createDataset_shouldUploadFileAndUpsertEmbedding() {
        DatasetRequest request = new DatasetRequest(
                "Chandra Basin Mass Balance 2024",
                "Glaciological monitoring measurements",
                DatasetFormat.XLSX,
                null,
                null,
                "10.5281/zenodo.chandra.2024",
                "CC-BY-4.0",
                null
        );

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "chandra.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                "excel test payload".getBytes()
        );

        when(storageService.getDatasetsBucket()).thenReturn("polar-datasets");
        when(storageService.uploadFile(eq("polar-datasets"), anyString(), any(byte[].class), anyString()))
                .thenReturn("https://cdn.ncpor.res.in/polar-datasets/chandra.xlsx");

        when(datasetRepository.save(any(Dataset.class))).thenAnswer(inv -> {
            Dataset d = inv.getArgument(0);
            d.setId(UUID.randomUUID());
            return d;
        });

        when(embeddingService.generateEmbedding(anyString())).thenReturn(new float[768]);

        DatasetResponse response = datasetService.createDataset(request, file, null);

        assertNotNull(response);
        assertEquals("Chandra Basin Mass Balance 2024", response.title());
        assertEquals("https://cdn.ncpor.res.in/polar-datasets/chandra.xlsx", response.fileUrl());

        verify(storageService).uploadFile(eq("polar-datasets"), anyString(), any(byte[].class), anyString());
        verify(embeddingService).generateEmbedding(anyString());
        verify(scientificEmbeddingRepository).save(any(ScientificEmbedding.class));
    }
}
