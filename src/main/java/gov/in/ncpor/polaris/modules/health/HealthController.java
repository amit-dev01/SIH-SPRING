package gov.in.ncpor.polaris.modules.health;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

/**
 * Health check controller for container orchestration (Docker, Render, Kubernetes)
 * and gateway liveness / readiness probes.
 */
@RestController
@Tag(name = "Health Check", description = "System liveness and container probe endpoints")
public class HealthController {

    @Operation(summary = "System Health Check Probe")
    @GetMapping({"/", "/health", "/api/health", "/api/v1/health"})
    public ResponseEntity<Map<String, Object>> healthCheck() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "polaris-backend",
                "organization", "NCPOR / MoES, Government of India",
                "timestamp", Instant.now().toString(),
                "docs", "/swagger-ui.html"
        ));
    }
}
