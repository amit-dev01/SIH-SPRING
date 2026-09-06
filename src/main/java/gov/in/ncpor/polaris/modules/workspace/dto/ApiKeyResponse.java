package gov.in.ncpor.polaris.modules.workspace.dto;

import java.time.Instant;
import java.util.UUID;

public record ApiKeyResponse(
        UUID id,
        String name,
        String key,
        String maskedKey,
        int rateLimit,
        Instant createdAt,
        Instant expiresAt
) {}
