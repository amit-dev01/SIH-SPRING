package gov.in.ncpor.polaris.modules.outreach;

import gov.in.ncpor.polaris.common.ApiResponse;
import gov.in.ncpor.polaris.domain.entity.User;
import gov.in.ncpor.polaris.domain.enums.ContentStatus;
import gov.in.ncpor.polaris.domain.enums.SocialPlatform;
import gov.in.ncpor.polaris.domain.repository.UserRepository;
import gov.in.ncpor.polaris.modules.outreach.dto.GenerateOutreachRequest;
import gov.in.ncpor.polaris.modules.outreach.dto.OutreachResponse;
import gov.in.ncpor.polaris.modules.outreach.dto.RejectContentRequest;
import gov.in.ncpor.polaris.modules.outreach.dto.ScheduleContentRequest;
import gov.in.ncpor.polaris.modules.outreach.dto.UpdateDraftRequest;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.UUID;

/**
 * REST Controller for AI-Powered Multi-Platform Science Outreach Communicator.
 * Dual-mounted on /api/v1/outreach and /api/outreach.
 */
@RestController
@RequestMapping({"/api/v1/outreach", "/api/outreach"})
@Tag(name = "Outreach", description = "Endpoints for AI polar science outreach generation, editorial review, and public dissemination")
public class OutreachController {

    private final OutreachService outreachService;
    private final UserRepository userRepository;

    public OutreachController(OutreachService outreachService, UserRepository userRepository) {
        this.outreachService = outreachService;
        this.userRepository = userRepository;
    }

    /**
     * POST /generate - Initiate AI science communicator draft generation
     */
    @PostMapping("/generate")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESEARCHER')")
    @Operation(summary = "Generate AI outreach draft from scientific research entity")
    public ResponseEntity<ApiResponse<OutreachResponse>> generateDraft(
            @Valid @RequestBody GenerateOutreachRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        User currentUser = resolveUser(principal);
        OutreachResponse response = outreachService.generateOutreachDraft(request, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Outreach draft generated successfully"));
    }

    /**
     * GET /drafts - List pending/filtered drafts for researchers and administrators
     */
    @GetMapping("/drafts")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESEARCHER')")
    @Operation(summary = "List pending or status-filtered drafts for editorial review")
    public ResponseEntity<ApiResponse<Page<OutreachResponse>>> listDrafts(
            @RequestParam(required = false) ContentStatus status,
            @RequestParam(required = false) SocialPlatform platform,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int limit
    ) {
        Pageable pageable = PageRequest.of(page, limit, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<OutreachResponse> drafts = outreachService.listDrafts(status, platform, pageable);
        return ResponseEntity.ok(ApiResponse.success(drafts, "Drafts retrieved successfully"));
    }

    /**
     * GET /published - Public feed of approved and published science stories
     */
    @GetMapping("/published")
    @Operation(summary = "Public feed of approved and published polar science stories")
    public ResponseEntity<ApiResponse<Page<OutreachResponse>>> listPublished(
            @RequestParam(required = false) SocialPlatform platform,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int limit
    ) {
        Pageable pageable = PageRequest.of(page, limit, Sort.by(Sort.Direction.DESC, "publishedAt"));
        Page<OutreachResponse> feed = outreachService.listPublished(platform, pageable);
        return ResponseEntity.ok(ApiResponse.success(feed, "Published outreach stories retrieved successfully"));
    }

    /**
     * GET /{id} - Retrieve an individual outreach content story or draft
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get single outreach story or draft by UUID")
    public ResponseEntity<ApiResponse<OutreachResponse>> getContentById(@PathVariable UUID id) {
        OutreachResponse response = outreachService.getContentById(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Outreach content retrieved successfully"));
    }

    /**
     * PUT /{id} - Update draft (researcher edits text, attaches media URLs)
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESEARCHER')")
    @Operation(summary = "Update outreach draft text and media URLs")
    public ResponseEntity<ApiResponse<OutreachResponse>> updateDraft(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateDraftRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        User currentUser = resolveUser(principal);
        OutreachResponse response = outreachService.updateDraft(id, request, currentUser);
        return ResponseEntity.ok(ApiResponse.success(response, "Draft updated successfully"));
    }

    /**
     * PUT /{id}/approve - Administrator approves draft (status APPROVED)
     */
    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Administrator approves outreach draft")
    public ResponseEntity<ApiResponse<OutreachResponse>> approveContent(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        User adminUser = resolveUser(principal);
        OutreachResponse response = outreachService.approveContent(id, adminUser);
        return ResponseEntity.ok(ApiResponse.success(response, "Content approved successfully"));
    }

    /**
     * PUT /{id}/reject - Administrator rejects draft with reason (status REJECTED)
     */
    @PutMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Administrator rejects outreach draft with editorial feedback")
    public ResponseEntity<ApiResponse<OutreachResponse>> rejectContent(
            @PathVariable UUID id,
            @RequestBody(required = false) RejectContentRequest request,
            @RequestParam(required = false) String reason,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        String feedbackReason = (request != null && request.reason() != null && !request.reason().isBlank())
                ? request.reason()
                : reason;

        User adminUser = resolveUser(principal);
        OutreachResponse response = outreachService.rejectContent(id, feedbackReason, adminUser);
        return ResponseEntity.ok(ApiResponse.success(response, "Content rejected with feedback"));
    }

    /**
     * PUT /{id}/publish - Administrator publishes content to live public feed (status PUBLISHED)
     */
    @PutMapping("/{id}/publish")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Administrator publishes outreach story live")
    public ResponseEntity<ApiResponse<OutreachResponse>> publishContent(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        User adminUser = resolveUser(principal);
        OutreachResponse response = outreachService.publishContent(id, adminUser);
        return ResponseEntity.ok(ApiResponse.success(response, "Content published successfully"));
    }

    /**
     * PUT /{id}/schedule - Administrator schedules content for future dissemination (status SCHEDULED)
     */
    @PutMapping("/{id}/schedule")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Administrator schedules outreach story release")
    public ResponseEntity<ApiResponse<OutreachResponse>> scheduleContent(
            @PathVariable UUID id,
            @RequestBody(required = false) ScheduleContentRequest request,
            @RequestParam(required = false) Instant scheduledAt,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        Instant targetScheduledAt = (request != null && request.scheduledAt() != null)
                ? request.scheduledAt()
                : scheduledAt;

        User adminUser = resolveUser(principal);
        OutreachResponse response = outreachService.scheduleContent(id, targetScheduledAt, adminUser);
        return ResponseEntity.ok(ApiResponse.success(response, "Content scheduled successfully"));
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // Helper Methods
    // ─────────────────────────────────────────────────────────────────────────────

    private User resolveUser(UserPrincipal principal) {
        if (principal == null) {
            return null;
        }
        if (principal.getId() != null) {
            var existing = userRepository.findById(principal.getId());
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        if (principal.getEmail() != null) {
            var byEmail = userRepository.findByEmail(principal.getEmail());
            if (byEmail.isPresent()) {
                return byEmail.get();
            }
        }
        User user = new User();
        user.setId(principal.getId() != null ? principal.getId() : UUID.randomUUID());
        user.setEmail(principal.getEmail());
        user.setName(principal.getName());
        user.setRole(principal.getRole());
        user.setInstitution(principal.getInstitution());
        return user;
    }
}
