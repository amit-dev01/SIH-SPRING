package gov.in.ncpor.polaris.modules.dataset;

import gov.in.ncpor.polaris.common.ApiResponse;
import gov.in.ncpor.polaris.domain.enums.DatasetFormat;
import gov.in.ncpor.polaris.domain.enums.Region;
import gov.in.ncpor.polaris.modules.dataset.dto.DatasetDownloadResponse;
import gov.in.ncpor.polaris.modules.dataset.dto.DatasetRequest;
import gov.in.ncpor.polaris.modules.dataset.dto.DatasetResponse;
import gov.in.ncpor.polaris.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

/**
 * REST Controller for open-access polar scientific datasets, downloads, and metrics.
 * Dual-mounted on /api/v1/datasets and /api/datasets.
 */
@RestController
@RequestMapping({"/api/v1/datasets", "/api/datasets"})
@Tag(name = "Datasets", description = "Endpoints for exploring, filtering, downloading, and publishing open-access polar datasets")
public class DatasetController {

    private final DatasetService datasetService;

    public DatasetController(DatasetService datasetService) {
        this.datasetService = datasetService;
    }

    @GetMapping
    @Operation(summary = "List open-access datasets with filters (format, region, discipline, station)")
    public ResponseEntity<ApiResponse<Page<DatasetResponse>>> listDatasets(
            @RequestParam(required = false) DatasetFormat format,
            @RequestParam(required = false) Region region,
            @RequestParam(required = false) String discipline,
            @RequestParam(required = false) String station,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int limit
    ) {
        Pageable pageable = PageRequest.of(page, limit, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<DatasetResponse> results = datasetService.listDatasets(format, region, discipline, station, pageable);
        return ResponseEntity.ok(ApiResponse.success(results, "Datasets retrieved successfully"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get dataset metadata, parameters, temporal coverage, and formatted citation")
    public ResponseEntity<ApiResponse<DatasetResponse>> getDataset(@PathVariable UUID id) {
        DatasetResponse response = datasetService.getDatasetById(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Dataset retrieved successfully"));
    }

    @GetMapping("/{id}/download")
    @Operation(summary = "Download dataset: atomically increments downloadCount, logs audit event, returns public URL")
    public ResponseEntity<ApiResponse<DatasetDownloadResponse>> downloadDataset(
            @PathVariable UUID id,
            HttpServletRequest servletRequest,
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        String ipAddress = servletRequest != null ? servletRequest.getRemoteAddr() : "127.0.0.1";
        DatasetDownloadResponse response = datasetService.downloadDataset(id, ipAddress, currentUser);
        return ResponseEntity.ok(ApiResponse.success(response, "Dataset download generated successfully"));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'RESEARCHER')")
    @Operation(summary = "Create dataset with binary file upload (Admin/Researcher only)")
    public ResponseEntity<ApiResponse<DatasetResponse>> createDatasetMultipart(
            @Valid @RequestPart("metadata") DatasetRequest request,
            @RequestPart("file") MultipartFile file,
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        DatasetResponse response = datasetService.createDataset(request, file, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Dataset created successfully"));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'RESEARCHER')")
    @Operation(summary = "Create dataset with JSON metadata (Admin/Researcher only)")
    public ResponseEntity<ApiResponse<DatasetResponse>> createDatasetJson(
            @Valid @RequestBody DatasetRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        DatasetResponse response = datasetService.createDataset(request, null, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Dataset created successfully"));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'RESEARCHER')")
    @Operation(summary = "Update dataset with optional binary file (Admin/Researcher only)")
    public ResponseEntity<ApiResponse<DatasetResponse>> updateDatasetMultipart(
            @PathVariable UUID id,
            @Valid @RequestPart("metadata") DatasetRequest request,
            @RequestPart(value = "file", required = false) MultipartFile file
    ) {
        DatasetResponse response = datasetService.updateDataset(id, request, file);
        return ResponseEntity.ok(ApiResponse.success(response, "Dataset updated successfully"));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'RESEARCHER')")
    @Operation(summary = "Update dataset with JSON metadata (Admin/Researcher only)")
    public ResponseEntity<ApiResponse<DatasetResponse>> updateDatasetJson(
            @PathVariable UUID id,
            @Valid @RequestBody DatasetRequest request
    ) {
        DatasetResponse response = datasetService.updateDataset(id, request, null);
        return ResponseEntity.ok(ApiResponse.success(response, "Dataset updated successfully"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESEARCHER')")
    @Operation(summary = "Delete dataset by ID (Admin/Researcher only)")
    public ResponseEntity<ApiResponse<Void>> deleteDataset(@PathVariable UUID id) {
        datasetService.deleteDataset(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Dataset deleted successfully"));
    }
}
