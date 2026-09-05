package gov.in.ncpor.polaris.modules.publication.dto;

import gov.in.ncpor.polaris.domain.entity.Publication;
import gov.in.ncpor.polaris.domain.enums.Region;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Representation of a scientific research publication including authors, DOI, and PDF link.
 */
public record PublicationResponse(
        UUID id,
        String title,
        String abstractText,
        List<String> authors,
        String journal,
        String doi,
        String pdfUrl,
        LocalDate publishedDate,
        UUID expeditionId,
        String expeditionTitle,
        Region region,
        Instant createdAt,
        Instant updatedAt
) {
    public static PublicationResponse fromEntity(Publication pub) {
        UUID expId = pub.getExpedition() != null ? pub.getExpedition().getId() : null;
        String expTitle = pub.getExpedition() != null ? pub.getExpedition().getTitle() : null;
        Region region = pub.getExpedition() != null ? pub.getExpedition().getRegion() : null;

        return new PublicationResponse(
                pub.getId(),
                pub.getTitle(),
                pub.getAbstractText(),
                pub.getAuthors(),
                pub.getJournal(),
                pub.getDoi(),
                pub.getPdfUrl(),
                pub.getPublishedDate(),
                expId,
                expTitle,
                region,
                pub.getCreatedAt(),
                pub.getUpdatedAt()
        );
    }
}
