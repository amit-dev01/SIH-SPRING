package gov.in.ncpor.polaris.modules.embeddings.dto;

import java.util.Map;

public record EmbeddingStatsResponse(
        long totalVectors,
        int dimensions,
        Map<String, Long> distributionBySourceType
) {
    public static EmbeddingStatsResponse of(long total, Map<String, Long> distribution) {
        return new EmbeddingStatsResponse(total, 768, distribution);
    }
}
