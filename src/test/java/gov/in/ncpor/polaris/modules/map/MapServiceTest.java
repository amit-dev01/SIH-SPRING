package gov.in.ncpor.polaris.modules.map;

import gov.in.ncpor.polaris.domain.entity.Expedition;
import gov.in.ncpor.polaris.domain.entity.Media;
import gov.in.ncpor.polaris.domain.enums.ExpeditionStatus;
import gov.in.ncpor.polaris.domain.enums.MediaType;
import gov.in.ncpor.polaris.domain.enums.Region;
import gov.in.ncpor.polaris.domain.repository.DatasetRepository;
import gov.in.ncpor.polaris.domain.repository.ExpeditionRepository;
import gov.in.ncpor.polaris.domain.repository.MediaRepository;
import gov.in.ncpor.polaris.domain.repository.PublicationRepository;
import gov.in.ncpor.polaris.modules.map.dto.GeoJsonDto.GeoJsonFeatureCollection;
import gov.in.ncpor.polaris.modules.map.dto.MediaGeoPinResponse;
import gov.in.ncpor.polaris.modules.map.dto.StationExpeditionMarker;
import gov.in.ncpor.polaris.modules.stations.StationsService;
import gov.in.ncpor.polaris.modules.stations.dto.StationSummaryResponse;
import gov.in.ncpor.polaris.modules.stations.dto.StationTelemetry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MapServiceTest {

    @Mock
    private StationsService stationsService;

    @Mock
    private MediaRepository mediaRepository;

    @Mock
    private ExpeditionRepository expeditionRepository;

    @Mock
    private PublicationRepository publicationRepository;

    @Mock
    private DatasetRepository datasetRepository;

    private MapService mapService;

    @BeforeEach
    void setUp() {
        mapService = new MapService(
                stationsService,
                mediaRepository,
                expeditionRepository,
                publicationRepository,
                datasetRepository
        );
    }

    @Test
    @DisplayName("Should assemble standard RFC 7946 GeoJSON FeatureCollection combining stations and media pins")
    void getCombinedLocations_shouldReturnStandardGeoJsonWithStationsAndMedia() {
        StationTelemetry telemetry = new StationTelemetry(
                -12.0, 25.0, "SE", 985.0, 50.0, 300.0, "Clear", Instant.now()
        );

        StationSummaryResponse bharati = new StationSummaryResponse(
                "stn-bharati", "bharati", "Bharati", "भारती", "Antarctica",
                -69.4075, 76.1942, 35.0, 2012, "ACTIVE", 24, telemetry
        );

        when(stationsService.getAllStations()).thenReturn(List.of(bharati));

        Media media = new Media();
        media.setId(UUID.randomUUID());
        media.setTitle("Larsemann Hills Glacier Front");
        media.setType(MediaType.PHOTO);
        media.setFileUrl("https://cdn.ncpor.res.in/media/glacier.jpg");
        media.setLocationLat(-69.4120);
        media.setLocationLng(76.2150);

        when(mediaRepository.findByLocationLatIsNotNullAndLocationLngIsNotNull()).thenReturn(List.of(media));

        GeoJsonFeatureCollection collection = mapService.getCombinedLocations();

        assertNotNull(collection);
        assertEquals("FeatureCollection", collection.type());
        assertEquals(2, collection.features().size());

        // First feature is Station
        var stnFeature = collection.features().get(0);
        assertEquals("Feature", stnFeature.type());
        assertEquals("Point", stnFeature.geometry().type());
        // GeoJSON coordinate order is [longitude, latitude]
        assertEquals(76.1942, stnFeature.geometry().coordinates().get(0));
        assertEquals(-69.4075, stnFeature.geometry().coordinates().get(1));
        assertEquals("STATION", stnFeature.properties().get("markerType"));

        // Second feature is Media
        var mediaFeature = collection.features().get(1);
        assertEquals(76.2150, mediaFeature.geometry().coordinates().get(0));
        assertEquals(-69.4120, mediaFeature.geometry().coordinates().get(1));
        assertEquals("MEDIA", mediaFeature.properties().get("markerType"));
    }

    @Test
    @DisplayName("Should return station markers with expedition activity metrics")
    void getStationExpeditionMarkers_shouldAggregateMetrics() {
        StationSummaryResponse himadri = new StationSummaryResponse(
                "stn-himadri", "himadri", "Himadri", "हिमाद्रि", "Arctic",
                78.9236, 11.9225, 15.0, 2008, "ACTIVE", 8, null
        );

        when(stationsService.getAllStations()).thenReturn(List.of(himadri));
        when(stationsService.getStationDatasets("himadri")).thenReturn(Collections.emptyList());

        Expedition ongoingExp = new Expedition();
        ongoingExp.setStatus(ExpeditionStatus.ONGOING);
        when(expeditionRepository.findByRegion(Region.ARCTIC)).thenReturn(List.of(ongoingExp));
        when(publicationRepository.countPublicationsByRegion()).thenReturn(List.<Object[]>of(
                new Object[]{Region.ARCTIC, 18L}
        ));

        List<StationExpeditionMarker> markers = mapService.getStationExpeditionMarkers();

        assertNotNull(markers);
        assertEquals(1, markers.size());
        StationExpeditionMarker marker = markers.get(0);
        assertEquals("himadri", marker.slug());
        assertEquals(1, marker.activeExpeditionsCount());
        assertEquals(18L, marker.totalPublicationsCount());
    }

    @Test
    @DisplayName("Should retrieve geo-tagged media pins for GIS map rendering")
    void getGeoTaggedMedia_shouldMapPins() {
        Media media = new Media();
        UUID id = UUID.randomUUID();
        media.setId(id);
        media.setTitle("Himansh AWS Tower");
        media.setType(MediaType.PHOTO);
        media.setFileUrl("https://cdn.ncpor.res.in/media/tower.jpg");
        media.setLocationLat(32.4042);
        media.setLocationLng(77.6111);

        when(mediaRepository.findByLocationLatIsNotNullAndLocationLngIsNotNull()).thenReturn(List.of(media));

        List<MediaGeoPinResponse> pins = mapService.getGeoTaggedMedia();

        assertNotNull(pins);
        assertEquals(1, pins.size());
        MediaGeoPinResponse pin = pins.get(0);
        assertEquals(id, pin.id());
        assertEquals(32.4042, pin.latitude());
        assertEquals(77.6111, pin.longitude());
        assertEquals(MediaType.PHOTO, pin.type());
    }
}
