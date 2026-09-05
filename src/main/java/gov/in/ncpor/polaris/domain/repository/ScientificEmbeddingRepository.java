package gov.in.ncpor.polaris.domain.repository;

import gov.in.ncpor.polaris.domain.entity.ScientificEmbedding;
import gov.in.ncpor.polaris.domain.enums.SourceType;
import gov.in.ncpor.polaris.modules.embeddings.dto.ScientificEmbeddingMatch;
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
     * Finds top similar scientific embeddings using native pgvector cosine distance operator (<=>).
     */
    @Query(value = """
            SELECT id, source_type AS sourceType, source_id AS sourceId, title, content,
                   metadata,
                   (1 - (embedding <=> cast(:queryVector as vector))) AS similarity
            FROM scientific_embeddings
            WHERE (:filterSourceType IS NULL OR source_type = :filterSourceType)
              AND (1 - (embedding <=> cast(:queryVector as vector))) > :threshold
            ORDER BY embedding <=> cast(:queryVector as vector)
            LIMIT :topK
            """, nativeQuery = true)
    List<ScientificEmbeddingMatch> findTopSimilar(
            @Param("queryVector") String queryVector,
            @Param("threshold") double threshold,
            @Param("topK") int topK,
            @Param("filterSourceType") String filterSourceType
    );

    @Query("SELECT s.sourceType, COUNT(s) FROM ScientificEmbedding s GROUP BY s.sourceType")
    List<Object[]> countGroupedBySourceType();
}
