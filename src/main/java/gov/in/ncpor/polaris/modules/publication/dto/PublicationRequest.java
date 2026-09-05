package gov.in.ncpor.polaris.modules.publication.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Payload for creating or updating a scientific publication.
 */
public record PublicationRequest(
        @NotBlank(message = "Publication title is required")
        @Size(max = 500, message = "Title cannot exceed 500 characters")
        String title,

        String abstractText,

        List<String> authors,

        @Size(max = 255, message = "Journal name cannot exceed 255 characters")
        String journal,

        @Size(max = 150, message = "DOI cannot exceed 150 characters")
        String doi,

        LocalDate publishedDate,

        UUID expeditionId,

        String pdfUrl
) {}
