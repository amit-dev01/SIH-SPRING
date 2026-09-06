package gov.in.ncpor.polaris.modules.workspace.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateApiKeyRequest(
        @NotBlank(message = "API key name cannot be blank") String name
) {}
