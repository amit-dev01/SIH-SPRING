package gov.in.ncpor.polaris.modules.stats;

import gov.in.ncpor.polaris.modules.stats.dto.PortalStatsResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/v1/stats", "/api/stats"})
@Tag(name = "Stats Module", description = "Public aggregate metrics and discovery counts for the polar portal homepage")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping
    @Operation(summary = "Retrieve public aggregate statistics for homepage display")
    public ResponseEntity<PortalStatsResponse> getStats() {
        PortalStatsResponse stats = statsService.getPortalStats();
        return ResponseEntity.ok(stats);
    }
}
