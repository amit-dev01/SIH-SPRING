package gov.in.ncpor.polaris.modules.dataset.dto;

import gov.in.ncpor.polaris.domain.enums.DatasetFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * Payload for creating or updating a scientific dataset.
 */
public record DatasetRequest(
        @NotBlank(message = "Dataset title is required")
        @Size(max = 255, message = "Title cannot exceed 255 characters")
        String title,

        String description,

        @NotNull(message = "Dataset format is required")
        DatasetFormat format,

        String fileUrl,

        Long fileSize,

        @Size(max = 150, message = "DOI cannot exceed 150 characters")
        String doi,

        String license,

        UUID expeditionId
) {}
