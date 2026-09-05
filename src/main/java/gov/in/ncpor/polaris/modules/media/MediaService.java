package gov.in.ncpor.polaris.modules.media;

import gov.in.ncpor.polaris.common.exception.ResourceNotFoundException;
import gov.in.ncpor.polaris.domain.entity.Expedition;
import gov.in.ncpor.polaris.domain.entity.Media;
import gov.in.ncpor.polaris.domain.entity.Tag;
import gov.in.ncpor.polaris.domain.entity.User;
import gov.in.ncpor.polaris.domain.enums.MediaType;
import gov.in.ncpor.polaris.domain.repository.ExpeditionRepository;
import gov.in.ncpor.polaris.domain.repository.MediaRepository;
import gov.in.ncpor.polaris.domain.repository.TagRepository;
import gov.in.ncpor.polaris.domain.repository.UserRepository;
import gov.in.ncpor.polaris.modules.media.dto.MediaResponse;
import gov.in.ncpor.polaris.modules.media.dto.MediaUploadRequest;
import gov.in.ncpor.polaris.security.UserPrincipal;
import gov.in.ncpor.polaris.services.storage.StorageService;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Service managing media assets, object storage integration, thumbnail processing, and metadata persistence.
 */
@Service
public class MediaService {

    private static final Logger log = LoggerFactory.getLogger(MediaService.class);
    private static final int MAX_BULK_UPLOAD_SIZE = 20;

    private final MediaRepository mediaRepository;
    private final StorageService storageService;
    private final MediaProcessingService mediaProcessingService;
    private final ExpeditionRepository expeditionRepository;
    private final TagRepository tagRepository;
    private final UserRepository userRepository;

    public MediaService(MediaRepository mediaRepository,
                        StorageService storageService,
                        MediaProcessingService mediaProcessingService,
                        ExpeditionRepository expeditionRepository,
                        TagRepository tagRepository,
                        UserRepository userRepository) {
        this.mediaRepository = mediaRepository;
        this.storageService = storageService;
        this.mediaProcessingService = mediaProcessingService;
        this.expeditionRepository = expeditionRepository;
        this.tagRepository = tagRepository;
        this.userRepository = userRepository;
    }

    /**
     * Lists media assets with multi-parameter filtering and pagination.
     */
    @Transactional(readOnly = true)
    public Page<MediaResponse> listMedia(MediaType type, UUID expeditionId, String tag, String search, Pageable pageable) {
        Specification<Media> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (type != null) {
                predicates.add(cb.equal(root.get("type"), type));
            }
            if (expeditionId != null) {
                predicates.add(cb.equal(root.get("expedition").get("id"), expeditionId));
            }
            if (StringUtils.hasText(tag)) {
                Join<Media, Tag> tagJoin = root.join("tags");
                predicates.add(cb.or(
                        cb.equal(cb.lower(tagJoin.get("slug")), tag.trim().toLowerCase()),
                        cb.equal(cb.lower(tagJoin.get("name")), tag.trim().toLowerCase())
                ));
            }
            if (StringUtils.hasText(search)) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern)
                ));
            }

            query.distinct(true);
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return mediaRepository.findAll(spec, pageable).map(MediaResponse::fromEntity);
    }

    /**
     * Retrieves single media record by UUID.
     */
    @Transactional(readOnly = true)
    public MediaResponse getMediaById(UUID id) {
        return mediaRepository.findById(id)
                .map(MediaResponse::fromEntity)
                .orElseThrow(() -> new ResourceNotFoundException("Media", "id", id));
    }

    /**
     * Uploads single media asset, generates 300x300 thumbnail if photo, and persists to DB.
     */
    @Transactional
    public MediaResponse uploadMedia(MultipartFile file, MediaUploadRequest request, UserPrincipal currentUser) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Upload file cannot be empty");
        }

        try {
            byte[] fileBytes = file.getBytes();
            String originalFilename = StringUtils.cleanPath(file.getOriginalFilename() != null ? file.getOriginalFilename() : "media_file");
            String mimeType = file.getContentType() != null ? file.getContentType() : "application/octet-stream";
            MediaType mediaType = determineMediaType(request != null ? request.type() : null, mimeType);

            // 1. Upload original to polar-media bucket
            String fileKey = String.format("raw/%s_%s", UUID.randomUUID(), originalFilename);
            String fileUrl = storageService.uploadFile(storageService.getMediaBucket(), fileKey, fileBytes, mimeType);

            // 2. If PHOTO -> generate 300x300 thumbnail and upload to thumbnails/
            String thumbnailUrl = null;
            if (mediaType == MediaType.PHOTO || mediaProcessingService.isImageMimeType(mimeType)) {
                byte[] thumbBytes = mediaProcessingService.generateWebpThumbnail(fileBytes, 300, 300);
                if (thumbBytes != null) {
                    String thumbKey = String.format("thumbnails/%s_thumb.webp", UUID.randomUUID());
                    thumbnailUrl = storageService.uploadFile(storageService.getMediaBucket(), thumbKey, thumbBytes, "image/webp");
                }
            }

            // 3. Create Media entity
            Media media = new Media();
            String title = (request != null && StringUtils.hasText(request.title())) ? request.title().trim() : originalFilename;
            media.setTitle(title);
            media.setDescription(request != null ? request.description() : null);
            media.setType(mediaType);
            media.setFileUrl(fileUrl);
            media.setThumbnailUrl(thumbnailUrl);
            media.setFileSize(file.getSize());
            media.setMimeType(mimeType);
            media.setLocationLat(request != null ? request.locationLat() : null);
            media.setLocationLng(request != null ? request.locationLng() : null);
            media.setCapturedAt(request != null && request.capturedAt() != null ? request.capturedAt() : Instant.now());

            // Associate Expedition
            if (request != null && request.expeditionId() != null) {
                Expedition expedition = expeditionRepository.findById(request.expeditionId())
                        .orElseThrow(() -> new ResourceNotFoundException("Expedition", "id", request.expeditionId()));
                media.setExpedition(expedition);
            }

            // Associate Uploader
            if (currentUser != null) {
                userRepository.findById(currentUser.getId()).ifPresent(media::setUploadedBy);
            }

            // Associate Tags
            if (request != null && request.tags() != null && !request.tags().isEmpty()) {
                Set<Tag> tags = resolveOrCreateTags(request.tags());
                media.setTags(tags);
            }

            Media saved = mediaRepository.save(media);
            log.info("Media record saved with id: {} and title: {}", saved.getId(), saved.getTitle());
            return MediaResponse.fromEntity(saved);

        } catch (IOException e) {
            log.error("Failed reading upload file bytes", e);
            throw new RuntimeException("Could not process uploaded file: " + e.getMessage(), e);
        }
    }

    /**
     * Handles bulk media upload for up to 20 files simultaneously.
     */
    @Transactional
    public List<MediaResponse> bulkUpload(MultipartFile[] files, UUID expeditionId, UserPrincipal currentUser) {
        if (files == null || files.length == 0) {
            throw new IllegalArgumentException("No files provided for bulk upload");
        }
        if (files.length > MAX_BULK_UPLOAD_SIZE) {
            throw new IllegalArgumentException(String.format("Bulk upload exceeds maximum batch size of %d files (received %d)",
                    MAX_BULK_UPLOAD_SIZE, files.length));
        }

        List<MediaResponse> responses = new ArrayList<>(files.length);
        for (MultipartFile file : files) {
            MediaUploadRequest request = new MediaUploadRequest(
                    file.getOriginalFilename(),
                    null,
                    null,
                    expeditionId,
                    null,
                    null,
                    Instant.now(),
                    null
            );
            responses.add(uploadMedia(file, request, currentUser));
        }

        return responses;
    }

    /**
     * Deletes media database record and removes original and thumbnail files from storage.
     */
    @Transactional
    public void deleteMedia(UUID id, UserPrincipal currentUser) {
        Media media = mediaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Media", "id", id));

        // Clean up original file from storage
        deleteStorageFileByUrl(media.getFileUrl());

        // Clean up thumbnail from storage
        deleteStorageFileByUrl(media.getThumbnailUrl());

        mediaRepository.delete(media);
        log.info("Deleted media record with id: {}", id);
    }

    private void deleteStorageFileByUrl(String url) {
        if (!StringUtils.hasText(url)) return;
        try {
            // Extract key after bucket name in CDN url
            String bucket = storageService.getMediaBucket();
            int bucketIndex = url.indexOf(bucket + "/");
            if (bucketIndex != -1) {
                String key = url.substring(bucketIndex + bucket.length() + 1);
                storageService.deleteFile(bucket, key);
            }
        } catch (Exception e) {
            log.warn("Error deleting object from storage for url '{}': {}", url, e.getMessage());
        }
    }

    private MediaType determineMediaType(MediaType requestedType, String mimeType) {
        if (requestedType != null) return requestedType;
        if (mimeType == null) return MediaType.DOCUMENT;

        String lower = mimeType.toLowerCase();
        if (lower.startsWith("image/")) return MediaType.PHOTO;
        if (lower.startsWith("video/")) return MediaType.VIDEO;
        if (lower.startsWith("audio/")) return MediaType.AUDIO;
        return MediaType.DOCUMENT;
    }

    private Set<Tag> resolveOrCreateTags(List<String> tagNames) {
        Set<Tag> tags = new HashSet<>();
        for (String name : tagNames) {
            if (!StringUtils.hasText(name)) continue;
            String trimmed = name.trim();
            String slug = trimmed.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");

            Tag tag = tagRepository.findBySlug(slug)
                    .orElseGet(() -> tagRepository.save(new Tag(trimmed, slug)));
            tags.add(tag);
        }
        return tags;
    }
}
