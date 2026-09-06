package gov.in.ncpor.polaris.modules.analytics;

import gov.in.ncpor.polaris.domain.entity.ActivityLog;
import gov.in.ncpor.polaris.modules.analytics.dto.AnalyticsOverviewResponse;
import gov.in.ncpor.polaris.modules.analytics.dto.ContentCalendarItem;
import gov.in.ncpor.polaris.modules.analytics.dto.PopularItemsResponse;
import gov.in.ncpor.polaris.modules.analytics.dto.TimelineEventResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping({"/api/v1/analytics", "/api/analytics"})
@Tag(name = "Analytics Module", description = "Enterprise admin KPI dashboard, popular research rankings, historical expedition timeline, content release calendar, and audit trails")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/overview")
    @Operation(summary = "Admin KPI dashboard overview (users, active expeditions, storage, downloads, AI stats)",
               security = @SecurityRequirement(name = "BearerAuth"))
    public ResponseEntity<AnalyticsOverviewResponse> getOverview() {
        AnalyticsOverviewResponse overview = analyticsService.getOverview();
        return ResponseEntity.ok(overview);
    }

    @GetMapping("/popular")
    @Operation(summary = "Top 5 downloaded datasets, top publications, and most accessed polar stations")
    public ResponseEntity<PopularItemsResponse> getPopular() {
        PopularItemsResponse popular = analyticsService.getPopular();
        return ResponseEntity.ok(popular);
    }

    @GetMapping("/timeline")
    @Operation(summary = "Chronological timeline of India's Polar Research Programme (1981 → present)")
    public ResponseEntity<List<TimelineEventResponse>> getTimeline() {
        List<TimelineEventResponse> timeline = analyticsService.getTimeline();
        return ResponseEntity.ok(timeline);
    }

    @GetMapping("/content-calendar")
    @Operation(summary = "Outreach release schedule and publishing pipeline calendar")
    public ResponseEntity<List<ContentCalendarItem>> getContentCalendar() {
        List<ContentCalendarItem> calendar = analyticsService.getContentCalendar();
        return ResponseEntity.ok(calendar);
    }

    @GetMapping("/activity-log")
    @Operation(summary = "Comprehensive audit log of administrative and researcher actions",
               security = @SecurityRequirement(name = "BearerAuth"))
    public ResponseEntity<Page<ActivityLog>> getActivityLog(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int limit
    ) {
        Page<ActivityLog> logs = analyticsService.getActivityLogs(PageRequest.of(Math.max(0, page), Math.max(1, limit)));
        return ResponseEntity.ok(logs);
    }
}
