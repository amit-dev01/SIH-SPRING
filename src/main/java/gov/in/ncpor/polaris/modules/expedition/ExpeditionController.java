package gov.in.ncpor.polaris.modules.expedition;

import gov.in.ncpor.polaris.common.ApiResponse;
import gov.in.ncpor.polaris.domain.enums.ExpeditionStatus;
import gov.in.ncpor.polaris.domain.enums.Region;
import gov.in.ncpor.polaris.modules.expedition.dto.ExpeditionRequest;
import gov.in.ncpor.polaris.modules.expedition.dto.ExpeditionResponse;
import gov.in.ncpor.polaris.modules.expedition.dto.ExpeditionStatsResponse;
import gov.in.ncpor.polaris.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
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
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller for scientific polar exploration expeditions.
 * Dual-mounted on /api/v1/expeditions and /api/expeditions.
 */
@RestController
@RequestMapping({"/api/v1/expeditions", "/api/expeditions"})
@Tag(name = "Expeditions", description = "Endpoints for exploring, filtering, and managing polar scientific expeditions")
public class ExpeditionController {

    private final ExpeditionService expeditionService;

    public ExpeditionController(ExpeditionService expeditionService) {
        this.expeditionService = expeditionService;
    }

    @GetMapping
    @Operation(summary = "List expeditions with optional filters (region, status, year, text search)")
    public ResponseEntity<ApiResponse<Page<ExpeditionResponse>>> listExpeditions(
            @RequestParam(required = false) Region region,
            @RequestParam(required = false) ExpeditionStatus status,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int limit
    ) {
        Pageable pageable = PageRequest.of(page, limit, Sort.by(Sort.Direction.DESC, "startDate"));
        Page<ExpeditionResponse> results = expeditionService.listExpeditions(region, status, year, search, pageable);
        return ResponseEntity.ok(ApiResponse.success(results, "Expeditions retrieved successfully"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get expedition details by UUID or slug, including related asset counts")
    public ResponseEntity<ApiResponse<ExpeditionResponse>> getExpedition(@PathVariable String id) {
        ExpeditionResponse response = expeditionService.getExpeditionByIdOrSlug(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Expedition retrieved successfully"));
    }

    @GetMapping("/{id}/stats")
    @Operation(summary = "Get aggregate statistics (papers, media, datasets) for an expedition")
    public ResponseEntity<ApiResponse<ExpeditionStatsResponse>> getExpeditionStats(@PathVariable String id) {
        ExpeditionStatsResponse stats = expeditionService.getExpeditionStats(id);
        return ResponseEntity.ok(ApiResponse.success(stats, "Expedition statistics retrieved successfully"));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RESEARCHER')")
    @Operation(summary = "Create a new expedition (Admin/Researcher only)")
    public ResponseEntity<ApiResponse<ExpeditionResponse>> createExpedition(
            @Valid @RequestBody ExpeditionRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        ExpeditionResponse response = expeditionService.createExpedition(request, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Expedition created successfully"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESEARCHER')")
    @Operation(summary = "Update an existing expedition (Admin/Researcher only)")
    public ResponseEntity<ApiResponse<ExpeditionResponse>> updateExpedition(
            @PathVariable String id,
            @Valid @RequestBody ExpeditionRequest request
    ) {
        ExpeditionResponse response = expeditionService.updateExpedition(id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Expedition updated successfully"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESEARCHER')")
    @Operation(summary = "Delete an expedition by UUID or slug (Admin/Researcher only)")
    public ResponseEntity<ApiResponse<Void>> deleteExpedition(@PathVariable String id) {
        expeditionService.deleteExpedition(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Expedition deleted successfully"));
    }
}
