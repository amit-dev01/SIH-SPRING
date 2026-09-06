package gov.in.ncpor.polaris.modules.knowledge.dto;

import java.time.LocalDate;
import java.util.List;

public record KnowledgeArticleResponse(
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
        String content,
        List<String> tags,
        List<String> keyTakeaways,
        List<String> relatedStationSlugs,
        String coverImageUrl
) {}
