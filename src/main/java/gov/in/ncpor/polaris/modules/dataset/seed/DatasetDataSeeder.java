package gov.in.ncpor.polaris.modules.dataset.seed;

import gov.in.ncpor.polaris.domain.entity.Dataset;
import gov.in.ncpor.polaris.domain.entity.Expedition;
import gov.in.ncpor.polaris.domain.entity.ScientificEmbedding;
import gov.in.ncpor.polaris.domain.enums.DatasetFormat;
import gov.in.ncpor.polaris.domain.enums.ExpeditionStatus;
import gov.in.ncpor.polaris.domain.enums.Region;
import gov.in.ncpor.polaris.domain.enums.SourceType;
import gov.in.ncpor.polaris.domain.repository.DatasetRepository;
import gov.in.ncpor.polaris.domain.repository.ExpeditionRepository;
import gov.in.ncpor.polaris.domain.repository.ScientificEmbeddingRepository;
import gov.in.ncpor.polaris.modules.embeddings.EmbeddingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * Seeds the 5 NCPOR baseline datasets (Bharati AWS, Ny-Ålesund AOD, Southern Ocean CTD,
 * Chandra Basin Mass Balance, Maitri Ice Cores) and parent expeditions if the database is empty.
 */
@Component
@Order(10)
public class DatasetDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatasetDataSeeder.class);

    private final DatasetRepository datasetRepository;
    private final ExpeditionRepository expeditionRepository;
    private final ScientificEmbeddingRepository embeddingRepository;
    private final EmbeddingService embeddingService;

    public DatasetDataSeeder(DatasetRepository datasetRepository,
                             ExpeditionRepository expeditionRepository,
                             ScientificEmbeddingRepository embeddingRepository,
                             EmbeddingService embeddingService) {
        this.datasetRepository = datasetRepository;
        this.expeditionRepository = expeditionRepository;
        this.embeddingRepository = embeddingRepository;
        this.embeddingService = embeddingService;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (datasetRepository.count() > 0) {
            log.info("Datasets catalog already seeded (count: {}). Skipping baseline seeding.", datasetRepository.count());
            return;
        }

        log.info("Seeding 5 baseline NCPOR scientific polar datasets and corresponding expeditions...");

        // 1. Ensure Parent Expeditions Exist
        Expedition expAntarctica43 = getOrCreateExpedition(
                "43-isea",
                "43rd Indian Scientific Expedition to Antarctica",
                "Flagship scientific expedition to Maitri and Bharati stations investigating climate, atmospheric dynamics, and glaciology.",
                Region.ANTARCTIC,
                LocalDate.of(2023, 11, 15),
                LocalDate.of(2024, 4, 10),
                ExpeditionStatus.COMPLETED
        );

        Expedition expArctic2024 = getOrCreateExpedition(
                "arctic-2024",
                "Indian Arctic Expedition 2023-2024",
                "Atmospheric, marine biological, and aerosol optical depth monitoring at Himadri Station, Ny-Ålesund, Svalbard.",
                Region.ARCTIC,
                LocalDate.of(2023, 6, 1),
                LocalDate.of(2024, 3, 20),
                ExpeditionStatus.COMPLETED
        );

        Expedition expSouthernOcean13 = getOrCreateExpedition(
                "13-isoe",
                "13th Indian Southern Ocean Expedition",
                "Biogeochemical and physical hydrography transects investigating carbon flux and frontal dynamics across the Southern Ocean.",
                Region.SOUTHERN_OCEAN,
                LocalDate.of(2024, 1, 10),
                LocalDate.of(2024, 3, 5),
                ExpeditionStatus.COMPLETED
        );

        Expedition expHimalayaHimansh = getOrCreateExpedition(
                "himansh-chandra-2024",
                "Himalayan Cryosphere Long-Term Monitoring 2024",
                "High-altitude glacier mass balance, energy flux, and hydrological monitoring in the Chandra Basin from the Himansh Observatory.",
                Region.HIMALAYA,
                LocalDate.of(2024, 5, 1),
                LocalDate.of(2024, 10, 31),
                ExpeditionStatus.ONGOING
        );

        Expedition expAntarctica42 = getOrCreateExpedition(
                "42-isea",
                "42nd Indian Scientific Expedition to Antarctica",
                "Ice core drilling, sub-ice topography, and space weather observations across Central Dronning Maud Land.",
                Region.ANTARCTIC,
                LocalDate.of(2022, 11, 20),
                LocalDate.of(2023, 4, 5),
                ExpeditionStatus.COMPLETED
        );

        // 2. Baseline Dataset 1: Bharati AWS (Antarctic)
        createAndEmbedDataset(
                "Bharati AWS Meteorological Dataset",
                "Continuous high-resolution automatic weather station (AWS) surface meteorology observations at Bharati Station, Larsemann Hills, East Antarctica. Parameters include air temperature, wind speed/direction, surface pressure, relative humidity, and solar radiation.",
                DatasetFormat.CSV,
                "https://polar-datasets.ncpor.res.in/antarctica/bharati_aws_2024.csv",
                44564480L, // 42.5 MB
                "10.5281/zenodo.ncpor.aws.bharati.2024",
                expAntarctica43
        );

        // 3. Baseline Dataset 2: Ny-Ålesund AOD (Arctic)
        createAndEmbedDataset(
                "Ny-Ålesund AOD Spectral Solar Radiation",
                "Aerosol Optical Depth (AOD) and atmospheric columnar solar radiation measurements recorded at Himadri Station, Ny-Ålesund, Svalbard, Arctic. Quantifies arctic haze, long-range transboundary particulate transport, and radiative forcing parameters.",
                DatasetFormat.NETCDF,
                "https://polar-datasets.ncpor.res.in/arctic/nyalesund_aod_himadri_2024.nc",
                134742016L, // 128.5 MB
                "10.5281/zenodo.ncpor.aod.himadri.2024",
                expArctic2024
        );

        // 4. Baseline Dataset 3: Southern Ocean CTD
        createAndEmbedDataset(
                "Southern Ocean CTD Hydrographic Profiles",
                "Conductivity, Temperature, and Depth (CTD) vertical profiles collected along the 57.5°E transect across the Subtropical, Subantarctic, and Polar Frontal zones of the Southern Ocean aboard RV Bharati. Features salinity, potential density, and dissolved oxygen parameters.",
                DatasetFormat.CSV,
                "https://polar-datasets.ncpor.res.in/southern-ocean/soep_ctd_transect_2024.csv",
                67108864L, // 64.0 MB
                "10.5281/zenodo.ncpor.ctd.soep.2024",
                expSouthernOcean13
        );

        // 5. Baseline Dataset 4: Chandra Basin Mass Balance (Himalaya)
        createAndEmbedDataset(
                "Chandra Basin Glaciological Mass Balance",
                "Glaciological stake measurements, snow-water equivalent, ablation/accumulation rates, and geodetic elevation changes over Batal, Samudra Tapu, and Sutri Dhaka glaciers in the Chandra Basin, Western Himalaya, monitored from the Himansh Observatory.",
                DatasetFormat.XLSX,
                "https://polar-datasets.ncpor.res.in/himalaya/chandra_basin_mass_balance_2024.xlsx",
                13421772L, // 12.8 MB
                "10.5281/zenodo.ncpor.massbalance.chandra.2024",
                expHimalayaHimansh
        );

        // 6. Baseline Dataset 5: Maitri Ice Cores (Antarctic)
        createAndEmbedDataset(
                "Maitri Station Ice Core Paleoclimate Isotopes",
                "High-resolution stable water isotope (δ18O and δD) and major ion chemistry records from shallow and intermediate ice cores drilled in the Central Dronning Maud Land (CDML) coastal plateau near Maitri Station, East Antarctica.",
                DatasetFormat.NETCDF,
                "https://polar-datasets.ncpor.res.in/antarctica/maitri_ice_cores_cdml_2024.nc",
                89128960L, // 85.0 MB
                "10.5281/zenodo.ncpor.icecores.maitri.2024",
                expAntarctica42
        );

        log.info("Successfully seeded 5 baseline NCPOR scientific datasets with vector embeddings.");
    }

    private Expedition getOrCreateExpedition(String slug, String title, String description,
                                            Region region, LocalDate start, LocalDate end,
                                            ExpeditionStatus status) {
        return expeditionRepository.findBySlug(slug).orElseGet(() -> {
            Expedition exp = new Expedition();
            exp.setSlug(slug);
            exp.setTitle(title);
            exp.setDescription(description);
            exp.setSummary(description.length() > 200 ? description.substring(0, 197) + "..." : description);
            exp.setRegion(region);
            exp.setStartDate(start);
            exp.setEndDate(end);
            exp.setStatus(status);
            return expeditionRepository.save(exp);
        });
    }

    private void createAndEmbedDataset(String title, String description, DatasetFormat format,
                                       String fileUrl, Long fileSize, String doi, Expedition expedition) {
        Dataset ds = new Dataset();
        ds.setTitle(title);
        ds.setDescription(description);
        ds.setFormat(format);
        ds.setFileUrl(fileUrl);
        ds.setFileSize(fileSize);
        ds.setDownloadCount(0);
        ds.setDoi(doi);
        ds.setLicense("CC-BY-4.0");
        ds.setExpedition(expedition);

        Dataset saved = datasetRepository.save(ds);

        // Create RAG Embedding
        try {
            String content = saved.getTitle() + ". " + saved.getDescription();
            float[] vector = embeddingService.generateEmbedding(content);

            String embeddingId = "ds-" + saved.getId();
            ScientificEmbedding embedding = new ScientificEmbedding(
                    embeddingId,
                    SourceType.DATASET,
                    saved.getId(),
                    saved.getTitle(),
                    content,
                    String.format("{\"format\":\"%s\",\"doi\":\"%s\",\"region\":\"%s\"}",
                            saved.getFormat().name(), saved.getDoi(), expedition.getRegion().name()),
                    vector
            );
            embeddingRepository.save(embedding);
        } catch (Exception e) {
            log.warn("Failed generating baseline embedding for dataset '{}': {}", saved.getTitle(), e.getMessage());
        }
    }
}
