package gov.in.ncpor.polaris.modules.workspace.dto;

import jakarta.validation.constraints.NotBlank;

public record ToggleBookmarkRequest(
        @NotBlank(message = "Entity ID cannot be blank") String entityId,
        @NotBlank(message = "Entity type cannot be blank") String entityType,
        @NotBlank(message = "Title cannot be blank") String title,
        String url
) {}
