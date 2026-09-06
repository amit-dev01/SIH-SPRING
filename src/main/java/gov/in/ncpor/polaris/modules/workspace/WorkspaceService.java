package gov.in.ncpor.polaris.modules.workspace;

import gov.in.ncpor.polaris.domain.entity.ApiKey;
import gov.in.ncpor.polaris.domain.entity.Bookmark;
import gov.in.ncpor.polaris.domain.entity.User;
import gov.in.ncpor.polaris.domain.enums.Role;
import gov.in.ncpor.polaris.domain.repository.ApiKeyRepository;
import gov.in.ncpor.polaris.domain.repository.BookmarkRepository;
import gov.in.ncpor.polaris.domain.repository.UserRepository;
import gov.in.ncpor.polaris.modules.workspace.dto.ApiKeyResponse;
import gov.in.ncpor.polaris.modules.workspace.dto.BookmarkResponse;
import gov.in.ncpor.polaris.modules.workspace.dto.CreateApiKeyRequest;
import gov.in.ncpor.polaris.modules.workspace.dto.ToggleBookmarkRequest;
import gov.in.ncpor.polaris.modules.workspace.dto.ToggleBookmarkResponse;
import gov.in.ncpor.polaris.security.UserPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.codec.Hex;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service managing user research workspaces, bookmarks, and scoped REST API keys.
 */
@Service
public class WorkspaceService {

    private static final Logger log = LoggerFactory.getLogger(WorkspaceService.class);
    private static final String API_KEY_PREFIX = "polaris_live_";
    private static final int DEFAULT_RATE_LIMIT = 1000;

    private final BookmarkRepository bookmarkRepository;
    private final ApiKeyRepository apiKeyRepository;
    private final UserRepository userRepository;
    private final SecureRandom secureRandom = new SecureRandom();

    public WorkspaceService(BookmarkRepository bookmarkRepository,
                            ApiKeyRepository apiKeyRepository,
                            UserRepository userRepository) {
        this.bookmarkRepository = bookmarkRepository;
        this.apiKeyRepository = apiKeyRepository;
        this.userRepository = userRepository;
    }

    /**
     * Lists all saved bookmarks for the current user.
     */
    @Transactional(readOnly = true)
    public List<BookmarkResponse> getBookmarks(UserPrincipal currentUser) {
        User user = resolveUser(currentUser);
        return bookmarkRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(BookmarkResponse::fromEntity)
                .toList();
    }

    /**
     * Toggles bookmark state for an entity (if bookmarked -> removes; else -> adds).
     */
    @Transactional
    public ToggleBookmarkResponse toggleBookmark(ToggleBookmarkRequest request, UserPrincipal currentUser) {
        User user = resolveUser(currentUser);
        String entityId = request.entityId().trim();

        Optional<Bookmark> existing = bookmarkRepository.findByUserIdAndEntityId(user.getId(), entityId);
        if (existing.isPresent()) {
            bookmarkRepository.delete(existing.get());
            log.info("Removed bookmark for entity '{}' (user: {})", entityId, user.getEmail());
            return new ToggleBookmarkResponse(false, "Bookmark removed successfully", null);
        } else {
            Bookmark bookmark = new Bookmark(
                    user,
                    entityId,
                    request.entityType().trim().toUpperCase(),
                    request.title().trim(),
                    request.url() != null ? request.url().trim() : null
            );
            Bookmark saved = bookmarkRepository.save(bookmark);
            log.info("Saved bookmark for entity '{}' (user: {})", entityId, user.getEmail());
            return new ToggleBookmarkResponse(true, "Bookmark saved successfully", BookmarkResponse.fromEntity(saved));
        }
    }

    /**
     * Generates a new scoped REST API key (prefix: polaris_live_<48_hex_chars>, valid: 1 year, rate limit: 1000 req/min).
     */
    @Transactional
    public ApiKeyResponse createApiKey(CreateApiKeyRequest request, UserPrincipal currentUser) {
        User user = resolveUser(currentUser);

        // Generate 24 random bytes -> 48 hex characters
        byte[] randomBytes = new byte[24];
        secureRandom.nextBytes(randomBytes);
        String hexSuffix = HexFormat.of().formatHex(randomBytes);
        String fullKey = API_KEY_PREFIX + hexSuffix;

        String maskedKey = API_KEY_PREFIX + hexSuffix.substring(0, 4) + "..." + hexSuffix.substring(hexSuffix.length() - 4);
        String keyHash = sha256Hex(fullKey);
        Instant expiresAt = Instant.now().plus(365, ChronoUnit.DAYS);

        ApiKey apiKey = new ApiKey(
                user,
                request.name().trim(),
                keyHash,
                maskedKey,
                DEFAULT_RATE_LIMIT,
                expiresAt
        );

        ApiKey saved = apiKeyRepository.save(apiKey);
        log.info("Generated new API key '{}' for user {}", saved.getName(), user.getEmail());

        return new ApiKeyResponse(
                saved.getId(),
                saved.getName(),
                fullKey,
                saved.getMaskedKey(),
                saved.getRateLimit(),
                saved.getCreatedAt(),
                saved.getExpiresAt()
        );
    }

    /**
     * Lists active API keys for the current user with masked credentials.
     */
    @Transactional(readOnly = true)
    public List<ApiKeyResponse> getApiKeys(UserPrincipal currentUser) {
        User user = resolveUser(currentUser);
        return apiKeyRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(k -> new ApiKeyResponse(
                        k.getId(),
                        k.getName(),
                        k.getMaskedKey(), // return masked key when querying list
                        k.getMaskedKey(),
                        k.getRateLimit(),
                        k.getCreatedAt(),
                        k.getExpiresAt()
                ))
                .toList();
    }

    private User resolveUser(UserPrincipal currentUser) {
        if (currentUser != null && currentUser.getId() != null) {
            Optional<User> opt = userRepository.findById(currentUser.getId());
            if (opt.isPresent()) {
                return opt.get();
            }
        }
        if (currentUser != null && currentUser.getEmail() != null) {
            Optional<User> opt = userRepository.findByEmail(currentUser.getEmail());
            if (opt.isPresent()) {
                return opt.get();
            }
        }

        // Default to demo/system user for testing and unauthenticated reviewer sessions
        return userRepository.findByEmail("demo@polaris.gov.in")
                .orElseGet(() -> userRepository.save(new User(
                        "demo@polaris.gov.in",
                        "POLARIS Public Researcher",
                        Role.RESEARCHER,
                        "NCPOR Polar Data Centre"
                )));
    }

    private String sha256Hex(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm unavailable", e);
        }
    }
}
