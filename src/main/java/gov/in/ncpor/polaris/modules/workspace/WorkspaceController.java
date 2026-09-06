package gov.in.ncpor.polaris.modules.workspace;

import gov.in.ncpor.polaris.modules.workspace.dto.ApiKeyResponse;
import gov.in.ncpor.polaris.modules.workspace.dto.BookmarkResponse;
import gov.in.ncpor.polaris.modules.workspace.dto.CreateApiKeyRequest;
import gov.in.ncpor.polaris.modules.workspace.dto.ToggleBookmarkRequest;
import gov.in.ncpor.polaris.modules.workspace.dto.ToggleBookmarkResponse;
import gov.in.ncpor.polaris.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping({"/api/v1/workspace", "/api/workspace"})
@Tag(name = "Workspace Module", description = "Personalized researcher workspace, saved bookmarks, and scoped REST API keys")
public class WorkspaceController {

    private final WorkspaceService workspaceService;

    public WorkspaceController(WorkspaceService workspaceService) {
        this.workspaceService = workspaceService;
    }

    @GetMapping("/bookmarks")
    @Operation(summary = "List saved datasets, research papers, and educational knowledge articles",
               security = @SecurityRequirement(name = "BearerAuth"))
    public ResponseEntity<List<BookmarkResponse>> getBookmarks(
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        List<BookmarkResponse> bookmarks = workspaceService.getBookmarks(currentUser);
        return ResponseEntity.ok(bookmarks);
    }

    @PostMapping("/bookmarks/toggle")
    @Operation(summary = "Toggle bookmark state for an entity (adds if absent; removes if present)",
               security = @SecurityRequirement(name = "BearerAuth"))
    public ResponseEntity<ToggleBookmarkResponse> toggleBookmark(
            @Valid @RequestBody ToggleBookmarkRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        ToggleBookmarkResponse response = workspaceService.toggleBookmark(request, currentUser);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/api-keys")
    @Operation(summary = "Generate a scoped REST API key (prefix: polaris_live_<48_hex_chars>, valid: 1 year, rate limit: 1000 req/min)",
               security = @SecurityRequirement(name = "BearerAuth"))
    public ResponseEntity<ApiKeyResponse> createApiKey(
            @Valid @RequestBody CreateApiKeyRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        ApiKeyResponse response = workspaceService.createApiKey(request, currentUser);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api-keys")
    @Operation(summary = "List active API keys with masked credentials",
               security = @SecurityRequirement(name = "BearerAuth"))
    public ResponseEntity<List<ApiKeyResponse>> getApiKeys(
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        List<ApiKeyResponse> keys = workspaceService.getApiKeys(currentUser);
        return ResponseEntity.ok(keys);
    }
}
