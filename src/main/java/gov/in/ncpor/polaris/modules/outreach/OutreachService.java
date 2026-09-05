package gov.in.ncpor.polaris.modules.outreach;

import gov.in.ncpor.polaris.common.exception.ResourceNotFoundException;
import gov.in.ncpor.polaris.domain.entity.ActivityLog;
import gov.in.ncpor.polaris.domain.entity.Dataset;
import gov.in.ncpor.polaris.domain.entity.Expedition;
import gov.in.ncpor.polaris.domain.entity.GeneratedContent;
import gov.in.ncpor.polaris.domain.entity.Media;
import gov.in.ncpor.polaris.domain.entity.Publication;
import gov.in.ncpor.polaris.domain.entity.Tag;
import gov.in.ncpor.polaris.domain.entity.User;
import gov.in.ncpor.polaris.domain.enums.ContentStatus;
import gov.in.ncpor.polaris.domain.enums.SocialPlatform;
import gov.in.ncpor.polaris.domain.enums.SourceType;
import gov.in.ncpor.polaris.domain.repository.ActivityLogRepository;
import gov.in.ncpor.polaris.domain.repository.DatasetRepository;
import gov.in.ncpor.polaris.domain.repository.ExpeditionRepository;
import gov.in.ncpor.polaris.domain.repository.GeneratedContentRepository;
import gov.in.ncpor.polaris.domain.repository.MediaRepository;
import gov.in.ncpor.polaris.domain.repository.PublicationRepository;
import gov.in.ncpor.polaris.domain.repository.UserRepository;
import gov.in.ncpor.polaris.modules.outreach.dto.GenerateOutreachRequest;
import gov.in.ncpor.polaris.modules.outreach.dto.OutreachResponse;
import gov.in.ncpor.polaris.modules.outreach.dto.UpdateDraftRequest;
import gov.in.ncpor.polaris.services.ai.AiService;
import jakarta.persistence.criteria.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * AI-powered Multi-Platform Science Outreach Communicator Service.
 * Manages the editorial lifecycle from automated draft synthesis to administrative publishing.
 */
@Service
public class OutreachService {

    private static final Logger log = LoggerFactory.getLogger(OutreachService.class);

    private final GeneratedContentRepository generatedContentRepository;
    private final ActivityLogRepository activityLogRepository;
    private final AiService aiService;
    private final ExpeditionRepository expeditionRepository;
    private final PublicationRepository publicationRepository;
    private final DatasetRepository datasetRepository;
    private final MediaRepository mediaRepository;
    private final UserRepository userRepository;

    public OutreachService(GeneratedContentRepository generatedContentRepository,
                           ActivityLogRepository activityLogRepository,
                           AiService aiService,
                           ExpeditionRepository expeditionRepository,
                           PublicationRepository publicationRepository,
                           DatasetRepository datasetRepository,
                           MediaRepository mediaRepository,
                           UserRepository userRepository) {
        this.generatedContentRepository = generatedContentRepository;
        this.activityLogRepository = activityLogRepository;
        this.aiService = aiService;
        this.expeditionRepository = expeditionRepository;
        this.publicationRepository = publicationRepository;
        this.datasetRepository = datasetRepository;
        this.mediaRepository = mediaRepository;
        this.userRepository = userRepository;
    }

    /**
     * Extracts scientific context, constructs the MoES/NCPOR Science Communicator prompt,
     * invokes the resilient AI pipeline, and persists a new draft.
     */
    @Transactional
    public OutreachResponse generateOutreachDraft(GenerateOutreachRequest request, User currentUser) {
        log.info("Generating science outreach draft for platform: {}, sourceType: {}, sourceId: {}",
                request.platform(), request.sourceType(), request.sourceId());

        // 1. Extract source context
        SourceExtractionResult extracted = extractSourceContext(request.sourceType(), request.sourceId());

        // 2. Build NCPOR Science Communicator system prompt
        String systemPrompt = buildSystemPrompt(request.platform());

        // 3. Formulate user prompt
        String userPrompt = (request.customPrompt() != null && !request.customPrompt().isBlank())
                ? request.customPrompt().trim()
                : "Transform this polar science research into an engaging and authoritative post for " + request.platform().name() + ".";

        // 4. Invoke resilient AI service
        String generatedContentText = aiService.generateContent(
                systemPrompt,
                userPrompt,
                request.platform(),
                extracted.contentContext()
        );

        // 5. Persist into generated_content with status DRAFT
        GeneratedContent content = new GeneratedContent();
        content.setSourceType(request.sourceType());
        content.setSourceId(request.sourceId());
        content.setPlatform(request.platform());
        content.setContentText(generatedContentText);
        content.setStatus(ContentStatus.DRAFT);
        content.setCreatedBy(currentUser);

        List<String> mediaUrls = new ArrayList<>();
        if (extracted.associatedMediaUrl() != null && !extracted.associatedMediaUrl().isBlank()) {
            mediaUrls.add(extracted.associatedMediaUrl());
        }
        content.setMediaUrls(mediaUrls);

        GeneratedContent saved = generatedContentRepository.save(content);

        // 6. Log action to audit trail
        logAuditTrail(
                currentUser,
                "OUTREACH_DRAFT_GENERATED",
                saved.getId(),
                "Generated AI draft for platform: " + request.platform() + " from " + request.sourceType()
        );

        log.info("Successfully persisted outreach draft with id: {}", saved.getId());
        return OutreachResponse.fromEntity(saved, extracted.sourceTitle());
    }

    /**
     * Editorial workflow: researcher edits text and attaches media URLs.
     */
    @Transactional
    public OutreachResponse updateDraft(UUID id, UpdateDraftRequest request, User currentUser) {
        GeneratedContent content = findContentOrThrow(id);

        if (request.contentText() != null && !request.contentText().isBlank()) {
            content.setContentText(request.contentText().trim());
        }

        if (request.mediaUrls() != null) {
            content.setMediaUrls(new ArrayList<>(request.mediaUrls()));
        }

        GeneratedContent updated = generatedContentRepository.save(content);

        logAuditTrail(
                currentUser,
                "OUTREACH_DRAFT_UPDATED",
                updated.getId(),
                "Researcher updated text/media for outreach draft"
        );

        return toResponse(updated);
    }

    /**
     * Editorial workflow: Administrator approves content (status APPROVED).
     */
    @Transactional
    public OutreachResponse approveContent(UUID id, User adminUser) {
        GeneratedContent content = findContentOrThrow(id);

        content.setStatus(ContentStatus.APPROVED);
        content.setApprovedBy(adminUser);
        content.setRejectionReason(null); // Clear previous rejection if any

        GeneratedContent approved = generatedContentRepository.save(content);

        logAuditTrail(
                adminUser,
                "OUTREACH_CONTENT_APPROVED",
                approved.getId(),
                "Approved by administrator: " + (adminUser != null ? adminUser.getEmail() : "admin")
        );

        log.info("Outreach content approved: {}", approved.getId());
        return toResponse(approved);
    }

    /**
     * Editorial workflow: Administrator rejects content with feedback reason (status REJECTED).
     */
    @Transactional
    public OutreachResponse rejectContent(UUID id, String reason, User adminUser) {
        GeneratedContent content = findContentOrThrow(id);

        content.setStatus(ContentStatus.REJECTED);
        content.setRejectionReason(reason);
        content.setApprovedBy(adminUser);

        GeneratedContent rejected = generatedContentRepository.save(content);

        logAuditTrail(
                adminUser,
                "OUTREACH_CONTENT_REJECTED",
                rejected.getId(),
                "Rejected by administrator. Feedback reason: " + (reason != null ? reason : "None")
        );

        log.info("Outreach content rejected: {} (Reason: {})", rejected.getId(), reason);
        return toResponse(rejected);
    }

    /**
     * Editorial workflow: Administrator publishes content immediately (status PUBLISHED).
     */
    @Transactional
    public OutreachResponse publishContent(UUID id, User adminUser) {
        GeneratedContent content = findContentOrThrow(id);

        content.setStatus(ContentStatus.PUBLISHED);
        content.setPublishedAt(Instant.now());
        if (content.getApprovedBy() == null && adminUser != null) {
            content.setApprovedBy(adminUser);
        }

        GeneratedContent published = generatedContentRepository.save(content);

        logAuditTrail(
                adminUser,
                "OUTREACH_CONTENT_PUBLISHED",
                published.getId(),
                "Published content to live public feed. Timestamp: " + published.getPublishedAt()
        );

        log.info("Outreach content published live: {}", published.getId());
        return toResponse(published);
    }

    /**
     * Editorial workflow: Administrator schedules content for future release (status SCHEDULED).
     */
    @Transactional
    public OutreachResponse scheduleContent(UUID id, Instant scheduledAt, User adminUser) {
        if (scheduledAt == null) {
            throw new IllegalArgumentException("scheduledAt timestamp is required");
        }

        GeneratedContent content = findContentOrThrow(id);

        content.setStatus(ContentStatus.SCHEDULED);
        content.setScheduledAt(scheduledAt);
        if (content.getApprovedBy() == null && adminUser != null) {
            content.setApprovedBy(adminUser);
        }

        GeneratedContent scheduled = generatedContentRepository.save(content);

        logAuditTrail(
                adminUser,
                "OUTREACH_CONTENT_SCHEDULED",
                scheduled.getId(),
                "Scheduled content for dissemination at: " + scheduledAt
        );

        log.info("Outreach content scheduled: {} for {}", scheduled.getId(), scheduledAt);
        return toResponse(scheduled);
    }

    /**
     * Retrieves pending or status-filtered drafts for researchers and administrators.
     */
    @Transactional(readOnly = true)
    public Page<OutreachResponse> listDrafts(ContentStatus status, SocialPlatform platform, Pageable pageable) {
        Specification<GeneratedContent> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            } else {
                // If no specific status is requested, list non-published editorial drafts
                predicates.add(cb.notEqual(root.get("status"), ContentStatus.PUBLISHED));
            }
            if (platform != null) {
                predicates.add(cb.equal(root.get("platform"), platform));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return generatedContentRepository.findAll(spec, pageable).map(this::toResponse);
    }

    /**
     * Public feed of approved and published polar science outreach stories.
     */
    @Transactional(readOnly = true)
    public Page<OutreachResponse> listPublished(SocialPlatform platform, Pageable pageable) {
        Specification<GeneratedContent> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("status"), ContentStatus.PUBLISHED));
            if (platform != null) {
                predicates.add(cb.equal(root.get("platform"), platform));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return generatedContentRepository.findAll(spec, pageable).map(this::toResponse);
    }

    /**
     * Retrieves a single outreach content story or draft by UUID.
     */
    @Transactional(readOnly = true)
    public OutreachResponse getContentById(UUID id) {
        GeneratedContent content = findContentOrThrow(id);
        return toResponse(content);
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // Helper Methods
    // ─────────────────────────────────────────────────────────────────────────────

    private GeneratedContent findContentOrThrow(UUID id) {
        return generatedContentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Generated content not found with id: " + id));
    }

    private OutreachResponse toResponse(GeneratedContent entity) {
        String sourceTitle = resolveSourceTitle(entity.getSourceType(), entity.getSourceId());
        return OutreachResponse.fromEntity(entity, sourceTitle);
    }

    private String resolveSourceTitle(SourceType type, UUID id) {
        if (type == null || id == null) {
            return null;
        }
        try {
            return switch (type) {
                case EXPEDITION -> expeditionRepository.findById(id).map(Expedition::getTitle).orElse(null);
                case PUBLICATION -> publicationRepository.findById(id).map(Publication::getTitle).orElse(null);
                case DATASET -> datasetRepository.findById(id).map(Dataset::getTitle).orElse(null);
                case MEDIA -> mediaRepository.findById(id).map(Media::getTitle).orElse(null);
                default -> null;
            };
        } catch (Exception e) {
            return null;
        }
    }

    private SourceExtractionResult extractSourceContext(SourceType type, UUID sourceId) {
        if (sourceId != null) {
            if (type == SourceType.EXPEDITION) {
                var expOpt = expeditionRepository.findById(sourceId);
                if (expOpt.isPresent()) {
                    Expedition exp = expOpt.get();
                    int year = exp.getStartDate() != null ? exp.getStartDate().getYear() : 2025;
                    String leaderName = exp.getLeader() != null ? exp.getLeader().getName() : "NCPOR Expedition Directorate";
                    String context = String.format("""
                            Scientific Expedition: %s
                            Region: %s (Year: %d)
                            Expedition Leader: %s
                            Status: %s
                            Overview: %s
                            """,
                            exp.getTitle(),
                            exp.getRegion() != null ? exp.getRegion().name() : "GLOBAL",
                            year,
                            leaderName,
                            exp.getStatus(),
                            exp.getDescription() != null ? exp.getDescription() : "");
                    return new SourceExtractionResult(exp.getTitle(), context.trim(), exp.getCoverImageUrl());
                }
            } else if (type == SourceType.PUBLICATION) {
                var pubOpt = publicationRepository.findById(sourceId);
                if (pubOpt.isPresent()) {
                    Publication pub = pubOpt.get();
                    String authorsStr = (pub.getAuthors() != null && !pub.getAuthors().isEmpty())
                            ? String.join(", ", pub.getAuthors())
                            : "NCPOR Polar Scientists";
                    String pubYear = pub.getPublishedDate() != null ? String.valueOf(pub.getPublishedDate().getYear()) : "2024";
                    String pubRegion = pub.getExpedition() != null && pub.getExpedition().getRegion() != null
                            ? pub.getExpedition().getRegion().name()
                            : "POLAR";
                    String context = String.format("""
                            Scientific Publication: %s
                            Authors: %s
                            Journal: %s (%s) | DOI: %s
                            Region: %s
                            Abstract: %s
                            """,
                            pub.getTitle(),
                            authorsStr,
                            pub.getJournal() != null ? pub.getJournal() : "Polar Scientific Reports",
                            pubYear,
                            pub.getDoi() != null ? pub.getDoi() : "N/A",
                            pubRegion,
                            pub.getAbstractText() != null ? pub.getAbstractText() : "");
                    return new SourceExtractionResult(pub.getTitle(), context.trim(), pub.getPdfUrl());
                }
            } else if (type == SourceType.DATASET) {
                var dsOpt = datasetRepository.findById(sourceId);
                if (dsOpt.isPresent()) {
                    Dataset ds = dsOpt.get();
                    String dsRegion = ds.getExpedition() != null && ds.getExpedition().getRegion() != null
                            ? ds.getExpedition().getRegion().name()
                            : "POLAR";
                    String tagsStr = (ds.getTags() != null && !ds.getTags().isEmpty())
                            ? ds.getTags().stream().map(Tag::getName).reduce((a, b) -> a + ", " + b).orElse("")
                            : "Open Science";
                    String context = String.format("""
                            Scientific Dataset: %s
                            Region: %s | Format: %s
                            DOI: %s | License: %s
                            Tags: %s
                            Description: %s
                            """,
                            ds.getTitle(),
                            dsRegion,
                            ds.getFormat(),
                            ds.getDoi() != null ? ds.getDoi() : "N/A",
                            ds.getLicense(),
                            tagsStr,
                            ds.getDescription() != null ? ds.getDescription() : "");
                    return new SourceExtractionResult(ds.getTitle(), context.trim(), ds.getFileUrl());
                }
            } else if (type == SourceType.MEDIA) {
                var mediaOpt = mediaRepository.findById(sourceId);
                if (mediaOpt.isPresent()) {
                    Media media = mediaOpt.get();
                    String mediaRegion = media.getExpedition() != null && media.getExpedition().getRegion() != null
                            ? media.getExpedition().getRegion().name()
                            : "POLAR";
                    String locationStr = (media.getLocationLat() != null && media.getLocationLng() != null)
                            ? String.format("%.4f, %.4f", media.getLocationLat(), media.getLocationLng())
                            : "Field Station";
                    String tagsStr = (media.getTags() != null && !media.getTags().isEmpty())
                            ? media.getTags().stream().map(Tag::getName).reduce((a, b) -> a + ", " + b).orElse("")
                            : "Field Photography";
                    String context = String.format("""
                            Polar Media Asset: %s
                            Type: %s | Region: %s | Coordinates: %s
                            Caption: %s
                            Tags: %s
                            """,
                            media.getTitle(),
                            media.getType(),
                            mediaRegion,
                            locationStr,
                            media.getDescription() != null ? media.getDescription() : "",
                            tagsStr);
                    return new SourceExtractionResult(media.getTitle(), context.trim(), media.getFileUrl());
                }
            }
        }

        // Custom / fallback context
        String fallbackContext = """
                National Centre for Polar and Ocean Research (NCPOR), Ministry of Earth Sciences, Government of India.
                Mandate: Advanced multidisciplinary scientific research across Antarctica, Arctic, Southern Ocean, and the High Altitude Himalayas (Third Pole).
                Permanent Stations: Bharati, Maitri, Himadri, Himansh, IndARC Observatory.
                """;
        return new SourceExtractionResult("Polar Science Outreach", fallbackContext.trim(), null);
    }

    private String buildSystemPrompt(SocialPlatform platform) {
        String base = "You are an expert science communicator for the National Centre for Polar and Ocean Research (NCPOR), " +
                "Ministry of Earth Sciences (MoES), Government of India. " +
                "Transform this polar science research into engaging, accurate, and inspiring content tailored specifically for " + platform.name() + ".\n\n";

        return switch (platform) {
            case TWITTER -> base + """
                    Guidelines for TWITTER:
                    - Keep length punchy and strictly under 280 characters (or structured as a 2-part thread if complex).
                    - Hook the reader immediately with an astonishing polar fact or breakthrough.
                    - Highlight India's scientific achievement (e.g. Bharati, Maitri, Himadri, Himansh).
                    - Include 3-4 strategic hashtags: #NCPOR #MoES #PolarScience #Antarctica #Arctic.
                    """;
            case LINKEDIN -> base + """
                    Guidelines for LINKEDIN:
                    - Write a professional, high-impact post showcasing research significance, technical methodology, and global environmental relevance.
                    - Structure with a strong opening headline, bullet points for key findings, and a forward-looking conclusion on climate policy.
                    - Professional hashtags: #PolarResearch #ClimateAction #NCPOR #Oceanography #Glaciology #IndiaInScience.
                    """;
            case INSTAGRAM -> base + """
                    Guidelines for INSTAGRAM:
                    - Write a visually evocative, narrative caption celebrating extreme fieldwork, scientific bravery, and Earth's icy frontiers.
                    - Incorporate emotional resonance, vivid descriptions of polar weather or landscape, and an engaging question to spark comments.
                    - Curated block of 10-15 hashtags: #NCPOR #Antarctica #ArcticExpedition #HimalayanGlaciers #ScienceCommunication #Fieldwork.
                    """;
            case FACEBOOK -> base + """
                    Guidelines for FACEBOOK:
                    - Write an inspiring, family-friendly, and accessible science story for students, educators, and citizens.
                    - Demystify complex cryospheric or marine concepts using vivid analogies.
                    - Celebrate Indian scientists and invite questions from learners.
                    """;
            case WEBSITE -> base + """
                    Guidelines for WEBSITE (Portal Press Story):
                    - Write a comprehensive science journalism article with a catchy headline, executive summary, research background, key discoveries, and environmental implications.
                    - Maintain high journalistic and scientific rigor.
                    """;
        };
    }

    private void logAuditTrail(User user, String action, UUID entityId, String details) {
        try {
            ActivityLog logEntry = new ActivityLog();
            logEntry.setUser(user);
            logEntry.setAction(action);
            logEntry.setEntityType("GENERATED_CONTENT");
            logEntry.setEntityId(entityId);
            logEntry.setDetails(details);
            activityLogRepository.save(logEntry);
        } catch (Exception e) {
            log.warn("Failed to persist activity log for action {}: {}", action, e.getMessage());
        }
    }

    private record SourceExtractionResult(String sourceTitle, String contentContext, String associatedMediaUrl) {
    }
}
