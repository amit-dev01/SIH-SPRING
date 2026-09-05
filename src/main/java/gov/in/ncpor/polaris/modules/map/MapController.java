package gov.in.ncpor.polaris.modules.map;

import gov.in.ncpor.polaris.common.ApiResponse;
import gov.in.ncpor.polaris.modules.map.dto.GeoJsonDto.GeoJsonFeatureCollection;
import gov.in.ncpor.polaris.modules.map.dto.MediaGeoPinResponse;
import gov.in.ncpor.polaris.modules.map.dto.StationExpeditionMarker;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST Controller for geospatial polar visualization, GeoJSON pin exports,
 * station expedition tracking, and geo-tagged multimedia exploration.
 * Dual-mounted on /api/v1/map and /api/map.
 */
@RestController
@RequestMapping({"/api/v1/map", "/api/map"})
@Tag(name = "Map", description = "Geospatial GIS endpoints for interactive polar station mapping and geo-tagged media pins")
public class MapController {

    private final MapService mapService;

    public MapController(MapService mapService) {
        this.mapService = mapService;
    }

    @GetMapping("/locations")
    @Operation(summary = "Get combined RFC 7946 GeoJSON FeatureCollection containing all polar stations and geo-tagged media pins")
    public ResponseEntity<ApiResponse<GeoJsonFeatureCollection>> getLocations() {
        GeoJsonFeatureCollection featureCollection = mapService.getCombinedLocations();
        return ResponseEntity.ok(ApiResponse.success(featureCollection, "Geospatial locations retrieved successfully"));
    }

    @GetMapping("/expeditions")
    @Operation(summary = "Get polar station map markers with expedition activity metrics and research tallies")
    public ResponseEntity<ApiResponse<List<StationExpeditionMarker>>> getStationExpeditions() {
        List<StationExpeditionMarker> markers = mapService.getStationExpeditionMarkers();
        return ResponseEntity.ok(ApiResponse.success(markers, "Station expedition markers retrieved successfully"));
    }

    @GetMapping("/media")
    @Operation(summary = "Get geo-tagged multimedia assets with coordinates and thumbnails for GIS map layers")
    public ResponseEntity<ApiResponse<List<MediaGeoPinResponse>>> getGeoTaggedMedia() {
        List<MediaGeoPinResponse> mediaPins = mapService.getGeoTaggedMedia();
        return ResponseEntity.ok(ApiResponse.success(mediaPins, "Geo-tagged media retrieved successfully"));
    }
}
