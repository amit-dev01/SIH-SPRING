package gov.in.ncpor.polaris.modules.faqs.dto;

import java.util.List;

public record FaqResponse(
        String id,
        String category,
        String question,
        String answer,
        String hindiQuestion,
        int displayOrder,
        List<String> relatedLinks
) {}
