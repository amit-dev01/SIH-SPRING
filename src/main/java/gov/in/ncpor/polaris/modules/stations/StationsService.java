package gov.in.ncpor.polaris.modules.stations;

import gov.in.ncpor.polaris.domain.entity.Dataset;
import gov.in.ncpor.polaris.domain.repository.DatasetRepository;
import gov.in.ncpor.polaris.modules.dataset.dto.DatasetResponse;
import gov.in.ncpor.polaris.modules.stations.dto.StationDetailResponse;
import gov.in.ncpor.polaris.modules.stations.dto.StationSummaryResponse;
import gov.in.ncpor.polaris.modules.stations.dto.StationTelemetry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Authoritative service managing the catalog of Indian Polar Research Stations,
 * realistic seasonal telemetry simulation, and station-dataset linkages.
 */
@Service
public class StationsService {

    private static final Logger log = LoggerFactory.getLogger(StationsService.class);

    private final DatasetRepository datasetRepository;
    private final Map<String, StationDefinition> stationCatalog = new LinkedHashMap<>();

    public StationsService(DatasetRepository datasetRepository) {
        this.datasetRepository = datasetRepository;
        initializeCatalog();
    }

    /**
     * Internal definition for an authoritative polar research station.
     */
    public record StationDefinition(
            String id,
            String slug,
            String name,
            String hindiName,
            String region,
            double latitude,
            double longitude,
            double elevationMeters,
            int establishedYear,
            String status,
            int activeObservers,
            String description,
            List<String> facilities,
            List<String> scientificPrograms,
            List<String> datasetKeywords
    ) {}

    private void initializeCatalog() {
        // 1. Bharati Station (Antarctica)
        stationCatalog.put("bharati", new StationDefinition(
                "stn-bharati",
                "bharati",
                "Bharati",
                "भारती",
                "Antarctica",
                -69.4075,
                76.1942,
                35.0,
                2012,
                "ACTIVE",
                24,
                "India's third Antarctic research facility located in Larsemann Hills, East Antarctica. Commissioned in 2012 to facilitate year-round research in oceanography, upper-atmosphere physics, and glaciology.",
                List.of(
                        "Integrated 3-tier modular main building constructed on stilts to prevent snowdrifts",
                        "11 dedicated physical, chemical and biological research laboratories",
                        "High-speed multi-gigabit Earth Station & VSAT satellite telemetry tracking feed",
                        "Automated Weather Observation System (AWOS) & boundary layer radar",
                        "Fully equipped medical emergency ICU with telemedicine satellite link",
                        "Fleet of PistenBully tracked snowcat vehicles & heated fuel storage farm"
                ),
                List.of(
                        "Solid Earth Geophysics & Coastal Continental Margin Dynamics",
                        "Upper Atmospheric Physics, Space Weather & Auroral Electrojet Studies",
                        "Atmospheric Chemistry, Greenhouse Gas Fluxes & Marine Aerosols",
                        "Coastal Oceanography, Sea Ice Dynamics & Pelagic Ecology",
                        "Glacial Dynamics & Coastal Permafrost Thermal Monitoring"
                ),
                List.of("Bharati", "AWS", "Larsemann")
        ));

        // 2. Maitri Station (Antarctica)
        stationCatalog.put("maitri", new StationDefinition(
                "stn-maitri",
                "maitri",
                "Maitri",
                "मैत्री",
                "Antarctica",
                -70.7667,
                11.7333,
                117.0,
                1989,
                "ACTIVE",
                25,
                "India's second permanent Antarctic research station situated on the rocky ice-free terrain of Schirmacher Oasis. Operational since 1989 supporting long-term environmental, geomagnetic, and paleoclimate observations.",
                List.of(
                        "Permanent multi-block station on Schirmacher Oasis rocky bedrock",
                        "Lake Priyadarshini winterized freshwater pumping & purification plant",
                        "Continuous Geomagnetic & Digital Fluxgate Magnetometer observatory",
                        "Broadband Seismological Recording Vault coupled to the Global Seismic Network",
                        "Environmental clean laboratory & microbial culture isolation suite",
                        "Experimental aeroponics & hydroponics green shelter test unit"
                ),
                List.of(
                        "Paleoclimatic Intermediate & Shallow Ice Core Drilling across Central Dronning Maud Land (CDML)",
                        "Geomagnetic Pulsations, Cosmic Ray Flux & Ionospheric Tomography",
                        "Cold-adapted Cyanobacteria, Lichen Biodiversity & Extreme Habitat Ecology",
                        "Antarctic Meteorite Search & Cosmogenic Nuclide Exposure Dating",
                        "Schirmacher Oasis Environmental Impact & Baseline Glacier Monitoring"
                ),
                List.of("Maitri", "Ice Cores", "Schirmacher")
        ));

        // 3. Dakshin Gangotri (Antarctica)
        stationCatalog.put("dakshin-gangotri", new StationDefinition(
                "stn-dakshin-gangotri",
                "dakshin-gangotri",
                "Dakshin Gangotri",
                "दक्षिण गंगोत्री",
                "Antarctica",
                -70.0900,
                12.0000,
                0.0,
                1983,
                "HISTORIC_SUBMERGED",
                0,
                "India's historic first permanent base in Antarctica, established during the 3rd Indian Antarctic Expedition in 1983-84. Submerged beneath ice in 1990 and designated as an Antarctic Treaty Historic Site & Monument (HSM-44).",
                List.of(
                        "Historic Site & Monument plaque (Antarctic Treaty HSM-44)",
                        "Subsurface wooden shelter complex buried under accumulated polar firn and ice sheet",
                        "Unmanned surface glaciological benchmark marker"
                ),
                List.of(
                        "Antarctic Treaty Historic Site & Monument Preservation (HSM-44)",
                        "Ice Shelf Accumulation, Creep Dynamics & Subsurface Movement Tracking"
                ),
                List.of("Dakshin Gangotri", "Ice Shelf")
        ));

        // 4. Himadri Station (Arctic)
        stationCatalog.put("himadri", new StationDefinition(
                "stn-himadri",
                "himadri",
                "Himadri",
                "हिमाद्रि",
                "Arctic",
                78.9236,
                11.9225,
                15.0,
                2008,
                "ACTIVE",
                8,
                "India's premier Arctic research station located at the International Arctic Research base in Ny-Ålesund, Spitsbergen, Svalbard, Norway. Operational since 2008 for atmospheric, marine, and cryospheric science.",
                List.of(
                        "Specialized atmospheric physics & aerosol optical monitoring facility",
                        "Multi-wavelength Cimel Sun photometer & optical particle size spectrometer suite",
                        "Cold laboratory with -80°C deep freezers for biological & permafrost cores",
                        "Kings Bay Marine Laboratory shared research facilities, flumes & research vessel access"
                ),
                List.of(
                        "Arctic Haze, Aerosol Optical Depth & Atmospheric Radiative Forcing Models",
                        "Kongsfjorden Biogeochemistry, Glacial Melt Runoff & Pelagic Food Web Dynamics",
                        "Permafrost Microbial Diversity & Methanogenic Metabolic Pathways",
                        "Snow Albedo Decay, Black Carbon Deposition & Melt Acceleration Dynamics"
                ),
                List.of("Himadri", "Ny-Ålesund", "AOD", "Arctic")
        ));

        // 5. Himansh Station (Himalaya)
        stationCatalog.put("himansh", new StationDefinition(
                "stn-himansh",
                "himansh",
                "Himansh",
                "हिंमांश",
                "Himalaya",
                32.4042,
                77.6111,
                4080.0,
                2016,
                "ACTIVE",
                6,
                "High-altitude high-tech research station situated in the Chandra Basin, Lahaul-Spiti, Himachal Pradesh at an elevation of 4080m. Inaugurated in 2016 for studying Himalayan glaciers and the Third Pole cryosphere.",
                List.of(
                        "High-altitude cryogenic research station complex at 4,080 m a.s.l.",
                        "Automated Weather Station (AWS) network across elevation gradient (4,000 to 5,800 m)",
                        "Ground Penetrating Radar (GPR) & Differential GPS benchmark network",
                        "Snow-water equivalent acoustic sensor suite & snowmelt lysimeters",
                        "Solar-wind hybrid autonomous power microgrid with battery bank"
                ),
                List.of(
                        "Benchmark Glacier Mass Balance (Batal, Samudra Tapu, Sutri Dhaka glaciers)",
                        "High-Altitude Glacial Hydrology & Runoff Forecasting for the Indus Basin",
                        "Permafrost Distribution, Active Layer Dynamics & High-Mountain Slope Stability",
                        "Glacial Lake Outburst Flood (GLOF) Vulnerability Assessment & Instrumentation"
                ),
                List.of("Himansh", "Chandra", "Mass Balance", "Himalaya")
        ));

        // 6. IndARC Observatory (Arctic Kongsfjorden)
        stationCatalog.put("indarc", new StationDefinition(
                "stn-indarc",
                "indarc",
                "IndARC Observatory",
                "इंडआर्क",
                "Arctic",
                78.9833,
                12.0167,
                -192.0,
                2014,
                "ACTIVE",
                0,
                "India's first multi-sensor moored underwater oceanographic observatory deployed in the Kongsfjorden fjord, Svalbard, Arctic. Deployed in 2014 at a depth of 192 meters to capture uninterrupted physical and biogeochemical data year-round.",
                List.of(
                        "Subsurface multi-sensor moored oceanographic mooring array deployed at 192m depth",
                        "Upward & downward-looking Acoustic Doppler Current Profilers (ADCP)",
                        "Conductivity-Temperature-Depth (CTD) sensors moored at multiple vertical depth strata",
                        "Dissolved oxygen, chlorophyll-a fluorometer, PAR light sensor & turbidity loggers",
                        "Dual acoustic release transponder recovery system for annual vessel-based servicing"
                ),
                List.of(
                        "Long-Term Monitoring of Atlantic Water Inflow & Arctic Fjord Hydrography",
                        "Seasonal Thermohaline Stratification & Deep Winter Convective Overturn",
                        "Arctic Marine Biogeochemical Response to Sea Ice Loss & Freshwater Discharge",
                        "Internal Waves, Tidal Currents & Subsurface Mixing in Kongsfjorden Fjord"
                ),
                List.of("IndARC", "Kongsfjorden", "Mooring", "CTD")
        ));
    }

    /**
     * Returns all authoritative polar stations with coordinates, Hindi names, and live weather snapshots.
     */
    @Transactional(readOnly = true)
    public List<StationSummaryResponse> getAllStations() {
        List<StationSummaryResponse> list = new ArrayList<>();
        for (StationDefinition def : stationCatalog.values()) {
            StationTelemetry telemetry = generateTelemetry(def);
            list.add(new StationSummaryResponse(
                    def.id(),
                    def.slug(),
                    def.name(),
                    def.hindiName(),
                    def.region(),
                    def.latitude(),
                    def.longitude(),
                    def.elevationMeters(),
                    def.establishedYear(),
                    def.status(),
                    def.activeObservers(),
                    telemetry
            ));
        }
        return list;
    }

    /**
     * Resolves a station by ID or slug, returning full facilities, scientific programs, and linked datasets.
     */
    @Transactional(readOnly = true)
    public StationDetailResponse getStationByIdOrSlug(String idOrSlug) {
        StationDefinition def = findDefinition(idOrSlug);
        StationTelemetry telemetry = generateTelemetry(def);
        List<DatasetResponse> linkedDatasets = getStationDatasets(idOrSlug);

        return new StationDetailResponse(
                def.id(),
                def.slug(),
                def.name(),
                def.hindiName(),
                def.region(),
                def.latitude(),
                def.longitude(),
                def.elevationMeters(),
                def.establishedYear(),
                def.status(),
                def.activeObservers(),
                def.description(),
                def.facilities(),
                def.scientificPrograms(),
                telemetry,
                linkedDatasets,
                linkedDatasets.size()
        );
    }

    /**
     * Retrieves datasets gathered at or linked to this specific polar research station.
     */
    @Transactional(readOnly = true)
    public List<DatasetResponse> getStationDatasets(String idOrSlug) {
        StationDefinition def = findDefinition(idOrSlug);
        List<Dataset> allDatasets = datasetRepository.findAll();
        List<DatasetResponse> matched = new ArrayList<>();

        for (Dataset ds : allDatasets) {
            String title = ds.getTitle() != null ? ds.getTitle().toLowerCase(Locale.ROOT) : "";
            String desc = ds.getDescription() != null ? ds.getDescription().toLowerCase(Locale.ROOT) : "";

            boolean keywordMatch = false;
            for (String kw : def.datasetKeywords()) {
                String kwLower = kw.toLowerCase(Locale.ROOT);
                if (title.contains(kwLower) || desc.contains(kwLower)) {
                    keywordMatch = true;
                    break;
                }
            }

            // Also match if expedition region matches station region
            if (!keywordMatch && ds.getExpedition() != null && ds.getExpedition().getRegion() != null) {
                if (ds.getExpedition().getRegion().name().equalsIgnoreCase(def.region())) {
                    keywordMatch = true;
                }
            }

            if (keywordMatch) {
                matched.add(DatasetResponse.fromEntity(ds));
            }
        }

        return matched;
    }

    /**
     * Generates a realistic real-time telemetry snapshot for a station based on current season and region.
     */
    public StationTelemetry getStationTelemetry(String idOrSlug) {
        StationDefinition def = findDefinition(idOrSlug);
        return generateTelemetry(def);
    }

    /**
     * Computes realistic meteorological and oceanographic conditions per station.
     */
    public StationTelemetry generateTelemetry(StationDefinition def) {
        LocalDate today = LocalDate.now();
        int month = today.getMonthValue();
        LocalTime now = LocalTime.now();
        double hourFactor = Math.sin((now.getHour() - 6) * Math.PI / 12.0); // Daily fluctuation

        double temp;
        double wind;
        String windDir;
        double pressure;
        double humidity;
        double solar;
        String conditions;

        switch (def.slug()) {
            case "bharati" -> {
                // Antarctic Coastal (Larsemann Hills)
                if (month == 11 || month == 12 || month == 1 || month == 2) {
                    // Polar Summer
                    temp = -9.5 + (hourFactor * 2.5);
                    wind = 24.0 + Math.abs(hourFactor * 8.0);
                    windDir = "ENE";
                    pressure = 988.5 + (hourFactor * 3.0);
                    humidity = 54.0;
                    solar = Math.max(0.0, 480.0 + (hourFactor * 180.0));
                    conditions = "Austral Summer - 24h Daylight with Coastal Calm";
                } else if (month >= 5 && month <= 8) {
                    // Polar Winter
                    temp = -32.0 + (hourFactor * 4.0);
                    wind = 58.0 + (Math.abs(hourFactor) * 20.0);
                    windDir = "SSW";
                    pressure = 974.0;
                    humidity = 42.0;
                    solar = 0.0; // Polar Night
                    conditions = "Austral Winter - Katabatic Winds with Drifting Snow";
                } else {
                    // Shoulder Season
                    temp = -21.5 + (hourFactor * 3.0);
                    wind = 34.0;
                    windDir = "S";
                    pressure = 981.0;
                    humidity = 48.0;
                    solar = Math.max(0.0, 160.0 + (hourFactor * 100.0));
                    conditions = "Transitional Overcast - Gusty Offshore Drift";
                }
            }
            case "maitri" -> {
                // Antarctic Rocky Oasis (Schirmacher)
                if (month == 11 || month == 12 || month == 1 || month == 2) {
                    temp = -6.8 + (hourFactor * 3.0);
                    wind = 28.0 + (hourFactor * 5.0);
                    windDir = "SE";
                    pressure = 982.0;
                    humidity = 49.0;
                    solar = Math.max(0.0, 520.0 + (hourFactor * 200.0));
                    conditions = "Austral Summer - Rock Radiative Heating & Surface Melt";
                } else if (month >= 5 && month <= 8) {
                    temp = -34.5 + (hourFactor * 3.5);
                    wind = 65.0 + (Math.abs(hourFactor) * 25.0);
                    windDir = "SE";
                    pressure = 968.0;
                    humidity = 36.0;
                    solar = 0.0;
                    conditions = "Austral Winter - Blizzard Conditions with High Gusts";
                } else {
                    temp = -24.0 + (hourFactor * 2.5);
                    wind = 38.0;
                    windDir = "ESE";
                    pressure = 976.0;
                    humidity = 44.0;
                    solar = Math.max(0.0, 140.0 + (hourFactor * 80.0));
                    conditions = "Frigid Clear - Active Aurora Australis Window";
                }
            }
            case "dakshin-gangotri" -> {
                // Submerged Historical Monument
                temp = -22.5; // Steady sub-ice temperature
                wind = 0.0; // Encapsulated in ice shelf
                windDir = "N/A";
                pressure = 980.0;
                humidity = 96.0;
                solar = 0.0; // Beneath 15m firn/ice
                conditions = "Subsurface Ice Equilibrium - Historic Monument (HSM-44)";
            }
            case "himadri" -> {
                // Arctic Ny-Ålesund
                if (month >= 6 && month <= 8) {
                    // Arctic Summer
                    temp = 4.8 + (hourFactor * 2.2);
                    wind = 16.0 + (hourFactor * 6.0);
                    windDir = "NW";
                    pressure = 1012.0;
                    humidity = 79.0;
                    solar = Math.max(0.0, 260.0 + (hourFactor * 120.0));
                    conditions = "Midnight Sun - Fjord Breeze with Low Stratus";
                } else if (month == 11 || month == 12 || month == 1 || month == 2) {
                    // Arctic Winter
                    temp = -17.5 + (hourFactor * 3.0);
                    wind = 32.0 + (hourFactor * 12.0);
                    windDir = "SE";
                    pressure = 1002.0;
                    humidity = 69.0;
                    solar = 0.0; // Arctic Polar Night
                    conditions = "Polar Night - Clear Skies with Intense Aurora Borealis";
                } else {
                    temp = -8.2 + (hourFactor * 2.0);
                    wind = 22.0;
                    windDir = "WNW";
                    pressure = 1008.0;
                    humidity = 74.0;
                    solar = Math.max(0.0, 110.0 + (hourFactor * 60.0));
                    conditions = "Sub-Zero Freeze - Sea Ice Marginal Pack Advance";
                }
            }
            case "himansh" -> {
                // High Altitude Himalaya (4080m)
                if (month >= 6 && month <= 9) {
                    temp = 9.4 + (hourFactor * 4.5);
                    wind = 20.0 + (hourFactor * 8.0);
                    windDir = "WSW";
                    pressure = 628.0; // Thin alpine air at 4080m
                    humidity = 58.0;
                    solar = Math.max(0.0, 780.0 + (hourFactor * 220.0)); // High UV
                    conditions = "Alpine Sun - High UV Insolation with Glacial Melt";
                } else if (month == 12 || month == 1 || month == 2) {
                    temp = -21.0 + (hourFactor * 4.0);
                    wind = 48.0 + (hourFactor * 18.0);
                    windDir = "W";
                    pressure = 618.0;
                    humidity = 34.0;
                    solar = Math.max(0.0, 420.0 + (hourFactor * 150.0));
                    conditions = "Western Disturbance - Heavy Snowpack & Cryo-Gales";
                } else {
                    temp = -4.5 + (hourFactor * 3.5);
                    wind = 28.0;
                    windDir = "NW";
                    pressure = 624.0;
                    humidity = 45.0;
                    solar = Math.max(0.0, 600.0 + (hourFactor * 180.0));
                    conditions = "High-Altitude Crisp Winds - Strong Sublimation";
                }
            }
            case "indarc" -> {
                // IndARC Subsurface Mooring (-192m Underwater in Kongsfjorden)
                double waterTemp = month >= 7 && month <= 9 ? 2.1 : -0.6;
                temp = Math.round(waterTemp * 10.0) / 10.0;
                wind = 0.6; // ~16 cm/s ocean current speed converted to km/h
                windDir = "Inflow (Atlantic)";
                pressure = 19.4; // ~19.4 bar hydrostatic pressure at 192m depth
                humidity = 100.0; // Submerged
                solar = 0.0; // Aphotic benthic zone
                conditions = "Mooring Deployed at -192m - Atlantic Water Inflow Pulse";
            }
            default -> {
                temp = -10.0;
                wind = 20.0;
                windDir = "N";
                pressure = 1000.0;
                humidity = 50.0;
                solar = 100.0;
                conditions = "Stable Polar Atmosphere";
            }
        }

        return new StationTelemetry(
                Math.round(temp * 10.0) / 10.0,
                Math.round(wind * 10.0) / 10.0,
                windDir,
                Math.round(pressure * 10.0) / 10.0,
                Math.round(humidity * 10.0) / 10.0,
                Math.round(solar * 10.0) / 10.0,
                conditions,
                Instant.now()
        );
    }

    public StationDefinition findDefinition(String idOrSlug) {
        if (idOrSlug == null || idOrSlug.isBlank()) {
            throw new NoSuchElementException("Station identifier must not be empty");
        }

        String key = idOrSlug.toLowerCase(Locale.ROOT).trim();
        if (key.startsWith("stn-")) {
            key = key.substring(4);
        }

        StationDefinition def = stationCatalog.get(key);
        if (def != null) {
            return def;
        }

        // Fuzzy match by name or slug
        for (StationDefinition candidate : stationCatalog.values()) {
            if (candidate.slug().equalsIgnoreCase(key) ||
                candidate.name().equalsIgnoreCase(key) ||
                candidate.id().equalsIgnoreCase(idOrSlug)) {
                return candidate;
            }
        }

        throw new NoSuchElementException("Indian polar research station not found for identifier: " + idOrSlug);
    }
}
