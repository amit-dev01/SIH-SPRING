package gov.in.ncpor.polaris.modules.stations;

import gov.in.ncpor.polaris.common.ApiResponse;
import gov.in.ncpor.polaris.modules.dataset.dto.DatasetResponse;
import gov.in.ncpor.polaris.modules.stations.dto.StationDetailResponse;
import gov.in.ncpor.polaris.modules.stations.dto.StationSummaryResponse;
import gov.in.ncpor.polaris.modules.stations.dto.StationTelemetry;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST Controller for the authoritative catalog of Indian Polar Research Stations,
 * live telemetry simulation, and linked scientific datasets.
 * Dual-mounted on /api/v1/stations and /api/stations.
 */
@RestController
@RequestMapping({"/api/v1/stations", "/api/stations"})
@Tag(name = "Stations", description = "Authoritative catalog, live telemetry, and datasets for Indian polar research stations")
public class StationsController {

    private final StationsService stationsService;

    public StationsController(StationsService stationsService) {
        this.stationsService = stationsService;
    }

    @GetMapping
    @Operation(summary = "Get all stations with coordinates, Hindi names, status, elevation, observers, and weather snapshot")
    public ResponseEntity<ApiResponse<List<StationSummaryResponse>>> getAllStations() {
        List<StationSummaryResponse> stations = stationsService.getAllStations();
        return ResponseEntity.ok(ApiResponse.success(stations, "Polar research stations retrieved successfully"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get full station profile: facilities, scientific programs, live telemetry, and linked datasets")
    public ResponseEntity<ApiResponse<StationDetailResponse>> getStation(@PathVariable String id) {
        StationDetailResponse station = stationsService.getStationByIdOrSlug(id);
        return ResponseEntity.ok(ApiResponse.success(station, "Station profile retrieved successfully"));
    }

    @GetMapping("/{id}/datasets")
    @Operation(summary = "Get open-access datasets gathered at or linked to this polar research station")
    public ResponseEntity<ApiResponse<List<DatasetResponse>>> getStationDatasets(@PathVariable String id) {
        List<DatasetResponse> datasets = stationsService.getStationDatasets(id);
        return ResponseEntity.ok(ApiResponse.success(datasets, "Station datasets retrieved successfully"));
    }

    @GetMapping("/{id}/telemetry")
    @Operation(summary = "Get current real-time meteorological/oceanographic telemetry for a station")
    public ResponseEntity<ApiResponse<StationTelemetry>> getStationTelemetry(@PathVariable String id) {
        StationTelemetry telemetry = stationsService.getStationTelemetry(id);
        return ResponseEntity.ok(ApiResponse.success(telemetry, "Station telemetry retrieved successfully"));
    }
}
