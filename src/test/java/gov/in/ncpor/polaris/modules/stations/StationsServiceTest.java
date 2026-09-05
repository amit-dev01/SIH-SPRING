package gov.in.ncpor.polaris.modules.stations;

import gov.in.ncpor.polaris.domain.repository.DatasetRepository;
import gov.in.ncpor.polaris.modules.stations.dto.StationDetailResponse;
import gov.in.ncpor.polaris.modules.stations.dto.StationSummaryResponse;
import gov.in.ncpor.polaris.modules.stations.dto.StationTelemetry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StationsServiceTest {

    @Mock
    private DatasetRepository datasetRepository;

    private StationsService stationsService;

    @BeforeEach
    void setUp() {
        stationsService = new StationsService(datasetRepository);
    }

    @Test
    @DisplayName("Should return all 6 authoritative Indian polar research stations with Hindi names")
    void getAllStations_shouldReturnAllSixAuthoritativeStations() {
        List<StationSummaryResponse> stations = stationsService.getAllStations();

        assertNotNull(stations);
        assertEquals(6, stations.size());

        Map<String, StationSummaryResponse> map = stations.stream()
                .collect(Collectors.toMap(StationSummaryResponse::slug, s -> s));

        assertTrue(map.containsKey("bharati"));
        assertTrue(map.containsKey("maitri"));
        assertTrue(map.containsKey("dakshin-gangotri"));
        assertTrue(map.containsKey("himadri"));
        assertTrue(map.containsKey("himansh"));
        assertTrue(map.containsKey("indarc"));

        assertEquals("भारती", map.get("bharati").hindiName());
        assertEquals("मैत्री", map.get("maitri").hindiName());
        assertEquals("दक्षिण गंगोत्री", map.get("dakshin-gangotri").hindiName());
        assertEquals("हिमाद्रि", map.get("himadri").hindiName());
        assertEquals("हिंमांश", map.get("himansh").hindiName());
        assertEquals("इंडआर्क", map.get("indarc").hindiName());

        assertEquals("HISTORIC_SUBMERGED", map.get("dakshin-gangotri").status());
        assertEquals(4080.0, map.get("himansh").elevationMeters());
        assertEquals(-192.0, map.get("indarc").elevationMeters());
    }

    @Test
    @DisplayName("Should retrieve full station profile including facilities and scientific programs")
    void getStationByIdOrSlug_shouldReturnDetailedProfileWithTelemetry() {
        when(datasetRepository.findAll()).thenReturn(Collections.emptyList());

        StationDetailResponse profile = stationsService.getStationByIdOrSlug("himadri");

        assertNotNull(profile);
        assertEquals("Himadri", profile.name());
        assertEquals("Arctic", profile.region());
        assertEquals(78.9236, profile.latitude());
        assertEquals(11.9225, profile.longitude());
        assertFalse(profile.facilities().isEmpty());
        assertFalse(profile.scientificPrograms().isEmpty());
        assertNotNull(profile.weather());
    }

    @Test
    @DisplayName("Should generate realistic physical telemetry reflecting elevation and regional climate")
    void getStationTelemetry_shouldProduceRealisticSeasonalWeather() {
        // High altitude Himalaya thin air pressure check
        StationTelemetry himanshWeather = stationsService.getStationTelemetry("himansh");
        assertNotNull(himanshWeather);
        assertTrue(himanshWeather.pressureHpa() <= 650.0, "Himansh pressure should reflect 4080m thin alpine air");

        // Subsurface mooring oceanographic checks
        StationTelemetry indarcWeather = stationsService.getStationTelemetry("indarc");
        assertNotNull(indarcWeather);
        assertEquals(0.0, indarcWeather.solarRadiationWm2(), "Mooring at -192m depth should have 0 solar radiation");
        assertTrue(indarcWeather.temperatureCelsius() >= -2.0 && indarcWeather.temperatureCelsius() <= 4.0);

        // Submerged station
        StationTelemetry dgWeather = stationsService.getStationTelemetry("dakshin-gangotri");
        assertNotNull(dgWeather);
        assertEquals(0.0, dgWeather.windSpeedKmh(), "Submerged station should have 0 wind speed");
    }
}
