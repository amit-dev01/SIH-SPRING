package gov.in.ncpor.polaris.modules.embeddings;

import com.fasterxml.jackson.databind.ObjectMapper;
import gov.in.ncpor.polaris.domain.enums.SourceType;
import gov.in.ncpor.polaris.domain.repository.DatasetRepository;
import gov.in.ncpor.polaris.domain.repository.PublicationRepository;
import gov.in.ncpor.polaris.domain.repository.ScientificEmbeddingRepository;
import gov.in.ncpor.polaris.modules.embeddings.dto.EmbeddingSearchRequest;
import gov.in.ncpor.polaris.modules.embeddings.dto.EmbeddingSearchResult;
import gov.in.ncpor.polaris.services.ai.AiProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmbeddingServiceTest {

    @Mock
    private ScientificEmbeddingRepository embeddingRepository;

    @Mock
    private DatasetRepository datasetRepository;

    @Mock
    private PublicationRepository publicationRepository;

    private AiProperties aiProperties;
    private ObjectMapper objectMapper;
    private EmbeddingService embeddingService;

    @BeforeEach
    void setUp() {
        aiProperties = new AiProperties();
        objectMapper = new ObjectMapper();
        embeddingService = new EmbeddingService(
                embeddingRepository,
                datasetRepository,
                publicationRepository,
                aiProperties,
                objectMapper
        );
    }

    @Test
    @DisplayName("Deterministic vectorizer must produce 768 dimensions and L2-normalized unit length")
    void testDeterministicEmbeddingProperties() {
        String sampleText = "Antarctic glaciology and ice core analysis at Maitri station";
        float[] vector = embeddingService.generateDeterministicEmbedding(sampleText);

        assertNotNull(vector);
        assertEquals(768, vector.length);

        // Calculate L2 norm: sqrt(sum(v_i^2))
        double sumSq = 0.0;
        for (float v : vector) {
            sumSq += v * v;
        }
        double norm = Math.sqrt(sumSq);

        assertEquals(1.0, norm, 1e-4, "Vector must be L2-normalized to length 1.0");
    }

    @Test
    @DisplayName("Identical texts must produce identical deterministic embeddings")
    void testDeterministicConsistency() {
        String text = "Himadri station Arctic meteorological observations";
        float[] vec1 = embeddingService.generateDeterministicEmbedding(text);
        float[] vec2 = embeddingService.generateDeterministicEmbedding(text);

        assertArrayEquals(vec1, vec2, "Same input must produce identical embeddings");
    }

    @Test
    @DisplayName("Cosine similarity calculation: identical=1.0, orthogonal=0.0")
    void testCosineSimilarityCalculation() {
        float[] vecA = new float[]{1.0f, 0.0f, 0.0f};
        float[] vecB = new float[]{1.0f, 0.0f, 0.0f};
        float[] vecC = new float[]{0.0f, 1.0f, 0.0f};

        assertEquals(1.0, embeddingService.calculateCosineSimilarity(vecA, vecB), 1e-5);
        assertEquals(0.0, embeddingService.calculateCosineSimilarity(vecA, vecC), 1e-5);
    }

    @Test
    @DisplayName("Search should use in-memory cosine fallback if pgvector query fails")
    void testSearchInMemoryFallback() {
        // Pre-populate in-memory cache
        float[] emb1 = embeddingService.generateDeterministicEmbedding("Antarctica Maitri ice core samples");
        float[] emb2 = embeddingService.generateDeterministicEmbedding("Himalaya Spiti glacier dynamics");

        embeddingService.upsertEmbedding("item:1", SourceType.DATASET, UUID.randomUUID(), "Antarctica Ice", "Antarctica Maitri ice core samples", "{}", emb1);
        embeddingService.upsertEmbedding("item:2", SourceType.DATASET, UUID.randomUUID(), "Himalaya Glaciers", "Himalaya Spiti glacier dynamics", "{}", emb2);

        // Simulate pgvector query throwing exception (e.g. extension offline)
        when(embeddingRepository.findTopSimilar(any(), anyDouble(), anyInt(), any()))
                .thenThrow(new RuntimeException("relation 'vector' does not exist"));

        EmbeddingSearchRequest request = new EmbeddingSearchRequest("Maitri Antarctica ice", 5, 0.1, null);
        List<EmbeddingSearchResult> results = embeddingService.search(request);

        assertNotNull(results);
        assertFalse(results.isEmpty());
        // The Antarctica item should rank higher than the Himalayan item
        assertEquals("item:1", results.get(0).id());
        assertTrue(results.get(0).similarity() > 0.3);
    }
}
