package gov.in.ncpor.polaris.modules.embeddings.dto;

import java.util.UUID;

public record EmbeddingSearchResult(
        String id,
        String sourceType,
        UUID sourceId,
        String title,
        String content,
        String metadata,
        double similarity
) {
    public static EmbeddingSearchResult fromMatch(ScientificEmbeddingMatch match) {
        return new EmbeddingSearchResult(
                match.getId(),
                match.getSourceType(),
                match.getSourceId(),
                match.getTitle(),
                match.getContent(),
                match.getMetadata(),
                match.getSimilarity() != null ? match.getSimilarity() : 0.0
        );
    }
}
