package gov.in.ncpor.polaris.modules.embeddings.dto;

import jakarta.validation.constraints.NotBlank;

public record EmbeddingSearchRequest(
        @NotBlank(message = "Search query is required")
        String query,

        Integer topK,

        Double threshold,

        String sourceType
) {
    public int resolvedTopK() {
        return (topK != null && topK > 0) ? Math.min(topK, 100) : 10;
    }

    public double resolvedThreshold() {
        return threshold != null ? threshold : 0.0;
    }
}
