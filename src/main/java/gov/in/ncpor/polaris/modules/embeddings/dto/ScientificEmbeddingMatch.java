package gov.in.ncpor.polaris.modules.embeddings.dto;

import java.util.UUID;

/**
 * Spring Data JPA projection interface for native pgvector similarity queries.
 */
public interface ScientificEmbeddingMatch {
    String getId();
    String getSourceType();
    UUID getSourceId();
    String getTitle();
    String getContent();
    String getMetadata();
    Double getSimilarity();
}
