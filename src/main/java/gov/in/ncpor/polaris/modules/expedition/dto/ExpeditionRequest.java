package gov.in.ncpor.polaris.modules.expedition.dto;

import gov.in.ncpor.polaris.domain.enums.ExpeditionStatus;
import gov.in.ncpor.polaris.domain.enums.Region;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Payload for creating or updating an expedition.
 */
public record ExpeditionRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 255, message = "Title cannot exceed 255 characters")
        String title,

        String slug,

        String description,

        @Size(max = 500, message = "Summary cannot exceed 500 characters")
        String summary,

        @NotNull(message = "Region is required")
        Region region,

        LocalDate startDate,

        LocalDate endDate,

        ExpeditionStatus status,

        String coverImageUrl
) {}
