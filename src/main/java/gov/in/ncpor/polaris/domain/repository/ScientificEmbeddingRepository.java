package gov.in.ncpor.polaris.domain.repository;

import gov.in.ncpor.polaris.domain.entity.ScientificEmbedding;
import gov.in.ncpor.polaris.domain.enums.SourceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ScientificEmbeddingRepository extends JpaRepository<ScientificEmbedding, String> {

    List<ScientificEmbedding> findBySourceTypeAndSourceId(SourceType sourceType, UUID sourceId);

    List<ScientificEmbedding> findBySourceType(SourceType sourceType);

    /**
     * Finds the nearest scientific embeddings to a given 768-dimensional query vector
     * using PostgreSQL pgvector cosine distance operator (<=>) accelerated by HNSW index.
     *
     * @param queryVector String representation of query embedding in format "[0.12, 0.45, ...]"
     * @param limit       Maximum number of nearest neighbors to return
     * @return Ordered list of most similar scientific embeddings
     */
    @Query(value = """
            SELECT * FROM scientific_embeddings
            ORDER BY embedding <=> CAST(:queryVector AS vector)
            LIMIT :limit
            """, nativeQuery = true)
    List<ScientificEmbedding> findNearestNeighbors(
            @Param("queryVector") String queryVector,
            @Param("limit") int limit
    );

    /**
     * Filtered nearest neighbors search by source type (e.g. DATASET, EXPEDITION, PUBLICATION).
     */
    @Query(value = """
            SELECT * FROM scientific_embeddings
            WHERE source_type = :sourceType
            ORDER BY embedding <=> CAST(:queryVector AS vector)
            LIMIT :limit
            """, nativeQuery = true)
    List<ScientificEmbedding> findNearestNeighborsBySourceType(
            @Param("queryVector") String queryVector,
            @Param("sourceType") String sourceType,
            @Param("limit") int limit
    );
}
