package gov.in.ncpor.polaris.modules.glossary.dto;

import java.util.List;

public record GlossaryTermResponse(
        String term,
        String slug,
        String definition,
        String category,
        String hindiTranslation,
        String hindiScript,
        String phoneticGuide,
        List<String> relatedDatasets,
        List<String> relatedStations,
        List<String> tags
) {}
