package gov.in.ncpor.polaris.modules.map;

import gov.in.ncpor.polaris.domain.entity.Expedition;
import gov.in.ncpor.polaris.domain.entity.Media;
import gov.in.ncpor.polaris.domain.enums.ExpeditionStatus;
import gov.in.ncpor.polaris.domain.enums.Region;
import gov.in.ncpor.polaris.domain.repository.DatasetRepository;
import gov.in.ncpor.polaris.domain.repository.ExpeditionRepository;
import gov.in.ncpor.polaris.domain.repository.MediaRepository;
import gov.in.ncpor.polaris.domain.repository.PublicationRepository;
import gov.in.ncpor.polaris.modules.map.dto.GeoJsonDto.GeoJsonFeature;
import gov.in.ncpor.polaris.modules.map.dto.GeoJsonDto.GeoJsonFeatureCollection;
import gov.in.ncpor.polaris.modules.map.dto.MediaGeoPinResponse;
import gov.in.ncpor.polaris.modules.map.dto.StationExpeditionMarker;
import gov.in.ncpor.polaris.modules.stations.StationsService;
import gov.in.ncpor.polaris.modules.stations.dto.StationSummaryResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Geospatial mapping service aggregating GIS coordinate pins, standard GeoJSON feature collections,
 * station expedition activity metrics, and geo-tagged media pins.
 */
@Service
public class MapService {

    private static final Logger log = LoggerFactory.getLogger(MapService.class);

    private final StationsService stationsService;
    private final MediaRepository mediaRepository;
    private final ExpeditionRepository expeditionRepository;
    private final PublicationRepository publicationRepository;
    private final DatasetRepository datasetRepository;

    public MapService(StationsService stationsService,
                      MediaRepository mediaRepository,
                      ExpeditionRepository expeditionRepository,
                      PublicationRepository publicationRepository,
                      DatasetRepository datasetRepository) {
        this.stationsService = stationsService;
        this.mediaRepository = mediaRepository;
        this.expeditionRepository = expeditionRepository;
        this.publicationRepository = publicationRepository;
        this.datasetRepository = datasetRepository;
    }

    /**
     * Generates a combined RFC 7946 GeoJSON FeatureCollection containing all Indian Polar Research
     * Stations and all geo-tagged field multimedia assets.
     */
    @Transactional(readOnly = true)
    public GeoJsonFeatureCollection getCombinedLocations() {
        List<GeoJsonFeature> features = new ArrayList<>();

        // 1. Add all 6 Indian Polar Stations as GeoJSON Features
        List<StationSummaryResponse> stations = stationsService.getAllStations();
        for (StationSummaryResponse stn : stations) {
            Map<String, Object> props = new LinkedHashMap<>();
            props.put("markerType", "STATION");
            props.put("stationId", stn.id());
            props.put("slug", stn.slug());
            props.put("name", stn.name());
            props.put("hindiName", stn.hindiName());
            props.put("region", stn.region());
            props.put("elevationMeters", stn.elevationMeters());
            props.put("status", stn.status());
            props.put("activeObservers", stn.activeObservers());

            if (stn.weather() != null) {
                props.put("temperature", stn.weather().temperatureCelsius());
                props.put("windSpeed", stn.weather().windSpeedKmh());
                props.put("conditions", stn.weather().weatherConditions());
            }

            // GeoJSON coordinates standard is [longitude, latitude]
            features.add(GeoJsonFeature.of("station-" + stn.slug(), stn.longitude(), stn.latitude(), props));
        }

        // 2. Add all geo-tagged multimedia assets as GeoJSON Features
        List<Media> geoMedia = mediaRepository.findByLocationLatIsNotNullAndLocationLngIsNotNull();
        for (Media m : geoMedia) {
            Map<String, Object> props = new LinkedHashMap<>();
            props.put("markerType", "MEDIA");
            props.put("mediaId", m.getId().toString());
            props.put("title", m.getTitle());
            props.put("mediaType", m.getType().name());
            props.put("fileUrl", m.getFileUrl());
            props.put("thumbnailUrl", m.getThumbnailUrl() != null ? m.getThumbnailUrl() : m.getFileUrl());

            if (m.getExpedition() != null) {
                props.put("expeditionId", m.getExpedition().getId().toString());
                props.put("expeditionTitle", m.getExpedition().getTitle());
                props.put("region", m.getExpedition().getRegion().name());
            }
            if (m.getCapturedAt() != null) {
                props.put("capturedAt", m.getCapturedAt().toString());
            }

            features.add(GeoJsonFeature.of("media-" + m.getId(), m.getLocationLng(), m.getLocationLat(), props));
        }

        log.info("Built combined GeoJSON with {} total location features ({} stations, {} media pins)",
                features.size(), stations.size(), geoMedia.size());

        return GeoJsonFeatureCollection.of(features);
    }

    /**
     * Generates station markers coupled with real-time expedition activity metrics,
     * publication counts, and open dataset tallies.
     */
    @Transactional(readOnly = true)
    public List<StationExpeditionMarker> getStationExpeditionMarkers() {
        List<StationSummaryResponse> stations = stationsService.getAllStations();
        List<StationExpeditionMarker> markers = new ArrayList<>();

        for (StationSummaryResponse stn : stations) {
            Region targetRegion = mapRegionNameToEnum(stn.region());

            long activeExpeditions = 0;
            if (targetRegion != null) {
                List<Expedition> exps = expeditionRepository.findByRegion(targetRegion);
                activeExpeditions = exps.stream()
                        .filter(e -> e.getStatus() == ExpeditionStatus.ONGOING || e.getStatus() == ExpeditionStatus.PLANNED)
                        .count();
            }

            long datasetCount = stationsService.getStationDatasets(stn.slug()).size();
            long pubCount = targetRegion != null ? countPublicationsByRegion(targetRegion) : 0L;

            markers.add(new StationExpeditionMarker(
                    stn.id(),
                    stn.slug(),
                    stn.name(),
                    stn.hindiName(),
                    stn.region(),
                    stn.latitude(),
                    stn.longitude(),
                    stn.elevationMeters(),
                    stn.status(),
                    stn.activeObservers(),
                    activeExpeditions,
                    pubCount,
                    datasetCount
            ));
        }

        return markers;
    }

    /**
     * Retrieves all geo-tagged field multimedia assets formatted for GIS map rendering.
     */
    @Transactional(readOnly = true)
    public List<MediaGeoPinResponse> getGeoTaggedMedia() {
        List<Media> mediaList = mediaRepository.findByLocationLatIsNotNullAndLocationLngIsNotNull();
        List<MediaGeoPinResponse> pins = new ArrayList<>();

        for (Media m : mediaList) {
            pins.add(new MediaGeoPinResponse(
                    m.getId(),
                    m.getTitle(),
                    m.getType(),
                    m.getFileUrl(),
                    m.getThumbnailUrl() != null ? m.getThumbnailUrl() : m.getFileUrl(),
                    m.getLocationLat(),
                    m.getLocationLng(),
                    m.getExpedition() != null ? m.getExpedition().getId() : null,
                    m.getExpedition() != null ? m.getExpedition().getTitle() : null,
                    m.getCapturedAt()
            ));
        }

        return pins;
    }

    private Region mapRegionNameToEnum(String regionName) {
        if (regionName == null) return null;
        try {
            return Region.valueOf(regionName.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            if (regionName.equalsIgnoreCase("Antarctica")) return Region.ANTARCTIC;
            if (regionName.equalsIgnoreCase("Arctic")) return Region.ARCTIC;
            if (regionName.equalsIgnoreCase("Himalaya")) return Region.HIMALAYA;
            return null;
        }
    }

    private long countPublicationsByRegion(Region region) {
        List<Object[]> rows = publicationRepository.countPublicationsByRegion();
        for (Object[] row : rows) {
            if (row[0] instanceof Region r && r == region) {
                return ((Number) row[1]).longValue();
            } else if (row[0] != null && row[0].toString().equalsIgnoreCase(region.name())) {
                return ((Number) row[1]).longValue();
            }
        }
        return 0L;
    }
}
