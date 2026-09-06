package gov.in.ncpor.polaris.modules.knowledge;

import gov.in.ncpor.polaris.modules.knowledge.dto.KnowledgeArticleResponse;
import gov.in.ncpor.polaris.modules.knowledge.dto.KnowledgeArticleSummary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class KnowledgeServiceTest {

    private KnowledgeService knowledgeService;

    @BeforeEach
    void setUp() {
        knowledgeService = new KnowledgeService();
    }

    @Test
    @DisplayName("Should return all 4 authoritative educational articles when no filter is supplied")
    void getArticles_ReturnsAllArticles() {
        List<KnowledgeArticleSummary> articles = knowledgeService.getArticles(null, null, null);
        assertThat(articles).hasSize(4);
    }

    @Test
    @DisplayName("Should filter articles by category and region")
    void getArticles_FilterByCategoryAndRegion() {
        List<KnowledgeArticleSummary> antarcticArticles = knowledgeService.getArticles(null, "ANTARCTIC", null);
        assertThat(antarcticArticles).hasSize(2);

        List<KnowledgeArticleSummary> glaciologyArticles = knowledgeService.getArticles("GLACIOLOGY", null, null);
        assertThat(glaciologyArticles).hasSize(1);
        assertThat(glaciologyArticles.get(0).title()).contains("Himansh");
    }

    @Test
    @DisplayName("Should filter articles by keyword search")
    void getArticles_FilterBySearchKeyword() {
        List<KnowledgeArticleSummary> searchResults = knowledgeService.getArticles(null, null, "black carbon");
        assertThat(searchResults).hasSize(1);
        assertThat(searchResults.get(0).slug()).isEqualTo("black-carbon-transport-high-arctic");
    }

    @Test
    @DisplayName("Should retrieve full article by slug and by ID")
    void getArticleByIdOrSlug_Success() {
        KnowledgeArticleResponse articleBySlug = knowledgeService.getArticleByIdOrSlug("understanding-antarctic-sea-ice-dynamics");
        assertThat(articleBySlug).isNotNull();
        assertThat(articleBySlug.title()).contains("Sea-Ice Dynamics");
        assertThat(articleBySlug.keyTakeaways()).isNotEmpty();
        assertThat(articleBySlug.content()).contains("Southern Ocean Climate Engine");

        KnowledgeArticleResponse articleById = knowledgeService.getArticleByIdOrSlug("know-002");
        assertThat(articleById).isNotNull();
        assertThat(articleById.title()).contains("Four Decades");
    }

    @Test
    @DisplayName("Should throw NoSuchElementException for non-existent article identifier")
    void getArticleByIdOrSlug_NotFound() {
        assertThatThrownBy(() -> knowledgeService.getArticleByIdOrSlug("non-existent-article"))
                .isInstanceOf(NoSuchElementException.class);
    }
}
