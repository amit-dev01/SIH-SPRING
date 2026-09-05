package gov.in.ncpor.polaris.modules.media;

import gov.in.ncpor.polaris.common.ApiResponse;
import gov.in.ncpor.polaris.domain.enums.MediaType;
import gov.in.ncpor.polaris.modules.media.dto.MediaResponse;
import gov.in.ncpor.polaris.modules.media.dto.MediaUploadRequest;
import gov.in.ncpor.polaris.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Media REST Controller dual-mounted on /api/v1/media and /api/media
 * providing media asset cataloging, multipart uploads, and storage lifecycle management.
 */
@RestController
@RequestMapping({"/api/v1/media", "/api/media"})
@Tag(name = "Media", description = "Endpoints for exploring, uploading, and managing expedition multimedia")
public class MediaController {

    private final MediaService mediaService;

    public MediaController(MediaService mediaService) {
        this.mediaService = mediaService;
    }

    @GetMapping
    @Operation(summary = "List media assets with filtering (type, expedition, tag, search)")
    public ResponseEntity<ApiResponse<Page<MediaResponse>>> listMedia(
            @RequestParam(required = false) MediaType type,
            @RequestParam(required = false) UUID expeditionId,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int limit
    ) {
        Pageable pageable = PageRequest.of(page, limit, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<MediaResponse> mediaPage = mediaService.listMedia(type, expeditionId, tag, search, pageable);
        return ResponseEntity.ok(ApiResponse.success(mediaPage, "Media retrieved successfully"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get single media record by UUID")
    public ResponseEntity<ApiResponse<MediaResponse>> getMediaById(@PathVariable UUID id) {
        MediaResponse response = mediaService.getMediaById(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Media found"));
    }

    @PostMapping(value = "/upload", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload single media asset (generates 300x300 thumbnail for photos)")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESEARCHER')")
    public ResponseEntity<ApiResponse<MediaResponse>> uploadMedia(
            @RequestPart("file") MultipartFile file,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) MediaType type,
            @RequestParam(required = false) UUID expeditionId,
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lng,
            @RequestParam(required = false) List<String> tags,
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        MediaUploadRequest request = new MediaUploadRequest(
                title,
                description,
                type,
                expeditionId,
                lat,
                lng,
                Instant.now(),
                tags
        );

        MediaResponse response = mediaService.uploadMedia(file, request, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Media uploaded successfully"));
    }

    @PostMapping(value = "/bulk-upload", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Bulk upload up to 20 media files in batch")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESEARCHER')")
    public ResponseEntity<ApiResponse<List<MediaResponse>>> bulkUpload(
            @RequestPart("files") MultipartFile[] files,
            @RequestParam(required = false) UUID expeditionId,
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        List<MediaResponse> responses = mediaService.bulkUpload(files, expeditionId, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(responses, String.format("Successfully uploaded %d media assets", responses.size())));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete media database record and purge files from object storage")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESEARCHER')")
    public ResponseEntity<ApiResponse<Void>> deleteMedia(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        mediaService.deleteMedia(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success(null, "Media deleted successfully"));
    }
}
