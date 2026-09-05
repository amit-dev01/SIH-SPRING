package gov.in.ncpor.polaris.modules.embeddings;

import gov.in.ncpor.polaris.common.ApiResponse;
import gov.in.ncpor.polaris.modules.embeddings.dto.EmbeddingSearchRequest;
import gov.in.ncpor.polaris.modules.embeddings.dto.EmbeddingSearchResult;
import gov.in.ncpor.polaris.modules.embeddings.dto.EmbeddingStatsResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Controller for vector database operations, RAG semantic search, and embedding synchronizations.
 * Dual-mounted on /api/v1/embeddings and /api/embeddings.
 */
@RestController
@RequestMapping({"/api/v1/embeddings", "/api/embeddings"})
@Tag(name = "Embeddings & Semantic Search", description = "Endpoints for RAG vector search, embedding syncing, and vector database stats")
public class EmbeddingController {

    private final EmbeddingService embeddingService;

    public EmbeddingController(EmbeddingService embeddingService) {
        this.embeddingService = embeddingService;
    }

    @PostMapping("/sync")
    @Operation(summary = "Generate and upsert vector embeddings for all datasets, publications, and polar stations")
    public ResponseEntity<ApiResponse<Map<String, Object>>> syncEmbeddings() {
        Map<String, Object> result = embeddingService.syncAll();
        return ResponseEntity.ok(ApiResponse.success(result, "Vector embeddings synchronized successfully"));
    }

    @PostMapping("/search")
    @Operation(summary = "Semantic vector search across scientific publications, datasets, and polar stations")
    public ResponseEntity<ApiResponse<List<EmbeddingSearchResult>>> searchEmbeddings(
            @Valid @RequestBody EmbeddingSearchRequest request
    ) {
        List<EmbeddingSearchResult> results = embeddingService.search(request);
        return ResponseEntity.ok(ApiResponse.success(results, String.format("Found %d semantic matches", results.size())));
    }

    @GetMapping("/stats")
    @Operation(summary = "Get vector database statistics (total vectors, 768 dimensions, distribution by source)")
    public ResponseEntity<ApiResponse<EmbeddingStatsResponse>> getStats() {
        EmbeddingStatsResponse stats = embeddingService.getStats();
        return ResponseEntity.ok(ApiResponse.success(stats, "Embedding statistics retrieved successfully"));
    }
}
