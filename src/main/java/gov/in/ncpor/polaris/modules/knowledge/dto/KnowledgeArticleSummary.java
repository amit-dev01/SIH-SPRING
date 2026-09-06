package gov.in.ncpor.polaris.modules.knowledge.dto;

import java.time.LocalDate;
import java.util.List;

public record KnowledgeArticleSummary(
        String id,
        String slug,
        String title,
        String subtitle,
        String category,
        String region,
        int readTimeMinutes,
        String author,
        LocalDate publishedDate,
        String summary,
        List<String> tags,
        String coverImageUrl
) {
    public static KnowledgeArticleSummary fromArticle(KnowledgeArticleResponse article) {
        return new KnowledgeArticleSummary(
                article.id(),
                article.slug(),
                article.title(),
                article.subtitle(),
                article.category(),
                article.region(),
                article.readTimeMinutes(),
                article.author(),
                article.publishedDate(),
                article.summary(),
                article.tags(),
                article.coverImageUrl()
        );
    }
}
