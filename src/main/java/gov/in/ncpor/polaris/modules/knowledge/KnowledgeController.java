package gov.in.ncpor.polaris.modules.knowledge;

import gov.in.ncpor.polaris.modules.knowledge.dto.KnowledgeArticleResponse;
import gov.in.ncpor.polaris.modules.knowledge.dto.KnowledgeArticleSummary;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping({"/api/v1/knowledge", "/api/knowledge"})
@Tag(name = "Knowledge Module", description = "Long-form polar science educational treatises and research syntheses")
public class KnowledgeController {

    private final KnowledgeService knowledgeService;

    public KnowledgeController(KnowledgeService knowledgeService) {
        this.knowledgeService = knowledgeService;
    }

    @GetMapping
    @Operation(summary = "List educational knowledge articles with category, region, and keyword filters")
    public ResponseEntity<List<KnowledgeArticleSummary>> getArticles(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String search
    ) {
        List<KnowledgeArticleSummary> articles = knowledgeService.getArticles(category, region, search);
        return ResponseEntity.ok(articles);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Retrieve full long-form educational article by ID or slug")
    public ResponseEntity<KnowledgeArticleResponse> getArticleById(@PathVariable String id) {
        KnowledgeArticleResponse article = knowledgeService.getArticleByIdOrSlug(id);
        return ResponseEntity.ok(article);
    }
}
