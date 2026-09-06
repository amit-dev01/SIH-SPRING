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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkspaceServiceTest {

    @Mock
    private BookmarkRepository bookmarkRepository;

    @Mock
    private ApiKeyRepository apiKeyRepository;

    @Mock
    private UserRepository userRepository;

    private WorkspaceService workspaceService;
    private User testUser;
    private UserPrincipal principal;

    @BeforeEach
    void setUp() {
        workspaceService = new WorkspaceService(bookmarkRepository, apiKeyRepository, userRepository);
        testUser = new User("researcher@ncpor.res.in", "Dr. Scientist", Role.RESEARCHER, "NCPOR");
        testUser.setId(UUID.randomUUID());
        principal = UserPrincipal.fromUser(testUser);
    }

    @Test
    @DisplayName("Should retrieve saved bookmarks for current user")
    void getBookmarks_Success() {
        when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));
        Bookmark b = new Bookmark(testUser, "ds-123", "DATASET", "Bharati AWS Telemetry", "/api/v1/datasets/ds-123");
        b.setId(UUID.randomUUID());

        when(bookmarkRepository.findByUserIdOrderByCreatedAtDesc(testUser.getId()))
                .thenReturn(List.of(b));

        List<BookmarkResponse> bookmarks = workspaceService.getBookmarks(principal);
        assertThat(bookmarks).hasSize(1);
        assertThat(bookmarks.get(0).title()).isEqualTo("Bharati AWS Telemetry");
        assertThat(bookmarks.get(0).entityId()).isEqualTo("ds-123");
    }

    @Test
    @DisplayName("Should toggle bookmark: add when not bookmarked, remove when already bookmarked")
    void toggleBookmark_AddAndRemove() {
        when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));
        ToggleBookmarkRequest req = new ToggleBookmarkRequest("pub-456", "PUBLICATION", "Antarctic Ice Dynamics", "/api/v1/publications/pub-456");

        // 1. Add when not present
        when(bookmarkRepository.findByUserIdAndEntityId(testUser.getId(), "pub-456"))
                .thenReturn(Optional.empty());
        when(bookmarkRepository.save(any(Bookmark.class))).thenAnswer(inv -> {
            Bookmark arg = inv.getArgument(0);
            arg.setId(UUID.randomUUID());
            return arg;
        });

        ToggleBookmarkResponse addResp = workspaceService.toggleBookmark(req, principal);
        assertThat(addResp.bookmarked()).isTrue();
        assertThat(addResp.bookmark()).isNotNull();
        assertThat(addResp.bookmark().title()).isEqualTo("Antarctic Ice Dynamics");

        // 2. Remove when present
        Bookmark existing = new Bookmark(testUser, "pub-456", "PUBLICATION", "Antarctic Ice Dynamics", null);
        when(bookmarkRepository.findByUserIdAndEntityId(testUser.getId(), "pub-456"))
                .thenReturn(Optional.of(existing));

        ToggleBookmarkResponse removeResp = workspaceService.toggleBookmark(req, principal);
        assertThat(removeResp.bookmarked()).isFalse();
        assertThat(removeResp.bookmark()).isNull();
        verify(bookmarkRepository).delete(existing);
    }

    @Test
    @DisplayName("Should generate scoped API key with polaris_live_<48_hex_chars> prefix and 1000 req/min rate limit")
    void createApiKey_GeneratesScopedKey() {
        when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));
        CreateApiKeyRequest req = new CreateApiKeyRequest("Autonomous Buoy Pipeline");

        when(apiKeyRepository.save(any(ApiKey.class))).thenAnswer(inv -> {
            ApiKey arg = inv.getArgument(0);
            arg.setId(UUID.randomUUID());
            return arg;
        });

        ApiKeyResponse keyResp = workspaceService.createApiKey(req, principal);
        assertThat(keyResp).isNotNull();
        assertThat(keyResp.name()).isEqualTo("Autonomous Buoy Pipeline");
        assertThat(keyResp.key()).startsWith("polaris_live_");
        // "polaris_live_" has 13 chars + 48 hex chars = 61 chars
        assertThat(keyResp.key()).hasSize(61);
        assertThat(keyResp.rateLimit()).isEqualTo(1000);
        assertThat(keyResp.expiresAt()).isNotNull();
    }
}
