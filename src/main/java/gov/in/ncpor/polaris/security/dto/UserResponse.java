package gov.in.ncpor.polaris.security.dto;

import gov.in.ncpor.polaris.domain.enums.Role;

import java.util.UUID;

public record UserResponse(
        UUID id,
        String email,
        String name,
        Role role,
        String institution
) {}
