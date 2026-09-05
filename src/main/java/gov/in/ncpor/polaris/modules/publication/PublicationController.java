package gov.in.ncpor.polaris.modules.publication;

import gov.in.ncpor.polaris.common.ApiResponse;
import gov.in.ncpor.polaris.domain.enums.Region;
import gov.in.ncpor.polaris.modules.publication.dto.PublicationRequest;
import gov.in.ncpor.polaris.modules.publication.dto.PublicationResponse;
import gov.in.ncpor.polaris.modules.publication.dto.PublicationStatsResponse;
import gov.in.ncpor.polaris.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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

/**
 * REST Controller for scientific research publications, full-text catalog, and metrics.
 * Dual-mounted on /api/v1/publications and /api/publications.
 */
@RestController
@RequestMapping({"/api/v1/publications", "/api/publications"})
@Tag(name = "Publications", description = "Endpoints for exploring, filtering, and publishing scientific research papers")
public class PublicationController {

    private final PublicationService publicationService;

    public PublicationController(PublicationService publicationService) {
        this.publicationService = publicationService;
    }

    @GetMapping
    @Operation(summary = "List publications with multi-field filtering (author, journal, year, region, DOI)")
    public ResponseEntity<ApiResponse<Page<PublicationResponse>>> listPublications(
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String journal,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Region region,
            @RequestParam(required = false) String doi,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int limit
    ) {
        Pageable pageable = PageRequest.of(page, limit, Sort.by(Sort.Direction.DESC, "publishedDate"));
        Page<PublicationResponse> results = publicationService.listPublications(author, journal, year, region, doi, pageable);
        return ResponseEntity.ok(ApiResponse.success(results, "Publications retrieved successfully"));
    }

    @GetMapping("/stats")
    @Operation(summary = "Get publication trends (5-year publication trajectory and regional distribution)")
    public ResponseEntity<ApiResponse<PublicationStatsResponse>> getPublicationStats() {
        PublicationStatsResponse stats = publicationService.getPublicationStats();
        return ResponseEntity.ok(ApiResponse.success(stats, "Publication statistics retrieved successfully"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get publication details by UUID or DOI")
    public ResponseEntity<ApiResponse<PublicationResponse>> getPublication(@PathVariable String id) {
        PublicationResponse response = publicationService.getPublicationByIdOrDoi(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Publication retrieved successfully"));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'RESEARCHER')")
    @Operation(summary = "Create publication with multipart PDF upload (Admin/Researcher only)")
    public ResponseEntity<ApiResponse<PublicationResponse>> createPublicationMultipart(
            @Valid @RequestPart("metadata") PublicationRequest request,
            @RequestPart(value = "file", required = false) MultipartFile pdfFile,
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        PublicationResponse response = publicationService.createPublication(request, pdfFile, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Publication created successfully"));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'RESEARCHER')")
    @Operation(summary = "Create publication with JSON metadata (Admin/Researcher only)")
    public ResponseEntity<ApiResponse<PublicationResponse>> createPublicationJson(
            @Valid @RequestBody PublicationRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        PublicationResponse response = publicationService.createPublication(request, null, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Publication created successfully"));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'RESEARCHER')")
    @Operation(summary = "Update publication with optional PDF upload (Admin/Researcher only)")
    public ResponseEntity<ApiResponse<PublicationResponse>> updatePublicationMultipart(
            @PathVariable String id,
            @Valid @RequestPart("metadata") PublicationRequest request,
            @RequestPart(value = "file", required = false) MultipartFile pdfFile
    ) {
        PublicationResponse response = publicationService.updatePublication(id, request, pdfFile);
        return ResponseEntity.ok(ApiResponse.success(response, "Publication updated successfully"));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'RESEARCHER')")
    @Operation(summary = "Update publication with JSON metadata (Admin/Researcher only)")
    public ResponseEntity<ApiResponse<PublicationResponse>> updatePublicationJson(
            @PathVariable String id,
            @Valid @RequestBody PublicationRequest request
    ) {
        PublicationResponse response = publicationService.updatePublication(id, request, null);
        return ResponseEntity.ok(ApiResponse.success(response, "Publication updated successfully"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESEARCHER')")
    @Operation(summary = "Delete publication by UUID or DOI (Admin/Researcher only)")
    public ResponseEntity<ApiResponse<Void>> deletePublication(@PathVariable String id) {
        publicationService.deletePublication(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Publication deleted successfully"));
    }
}
