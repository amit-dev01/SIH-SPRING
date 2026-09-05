package gov.in.ncpor.polaris.modules.expedition;

import gov.in.ncpor.polaris.domain.entity.Expedition;
import gov.in.ncpor.polaris.domain.entity.User;
import gov.in.ncpor.polaris.domain.enums.ExpeditionStatus;
import gov.in.ncpor.polaris.domain.enums.Region;
import gov.in.ncpor.polaris.domain.repository.DatasetRepository;
import gov.in.ncpor.polaris.domain.repository.ExpeditionRepository;
import gov.in.ncpor.polaris.domain.repository.MediaRepository;
import gov.in.ncpor.polaris.domain.repository.PublicationRepository;
import gov.in.ncpor.polaris.domain.repository.UserRepository;
import gov.in.ncpor.polaris.modules.expedition.dto.ExpeditionRequest;
import gov.in.ncpor.polaris.modules.expedition.dto.ExpeditionResponse;
import gov.in.ncpor.polaris.modules.expedition.dto.ExpeditionStatsResponse;
import gov.in.ncpor.polaris.security.UserPrincipal;
import jakarta.persistence.criteria.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

/**
 * Service managing polar scientific expedition missions, filtering, and aggregate asset metrics.
 */
@Service
public class ExpeditionService {

    private static final Logger log = LoggerFactory.getLogger(ExpeditionService.class);

    private final ExpeditionRepository expeditionRepository;
    private final PublicationRepository publicationRepository;
    private final MediaRepository mediaRepository;
    private final DatasetRepository datasetRepository;
    private final UserRepository userRepository;

    public ExpeditionService(ExpeditionRepository expeditionRepository,
                             PublicationRepository publicationRepository,
                             MediaRepository mediaRepository,
                             DatasetRepository datasetRepository,
                             UserRepository userRepository) {
        this.expeditionRepository = expeditionRepository;
        this.publicationRepository = publicationRepository;
        this.mediaRepository = mediaRepository;
        this.datasetRepository = datasetRepository;
        this.userRepository = userRepository;
    }

    /**
     * Lists expeditions with dynamic multi-criteria filtering (region, status, year, text search).
     */
    @Transactional(readOnly = true)
    public Page<ExpeditionResponse> listExpeditions(Region region,
                                                    ExpeditionStatus status,
                                                    Integer year,
                                                    String search,
                                                    Pageable pageable) {
        Specification<Expedition> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (region != null) {
                predicates.add(cb.equal(root.get("region"), region));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (year != null) {
                Predicate startYearPred = cb.equal(
                        cb.function("date_part", Integer.class, cb.literal("year"), root.get("startDate")),
                        year
                );
                Predicate endYearPred = cb.equal(
                        cb.function("date_part", Integer.class, cb.literal("year"), root.get("endDate")),
                        year
                );
                predicates.add(cb.or(startYearPred, endYearPred));
            }
            if (StringUtils.hasText(search)) {
                String pattern = "%" + search.toLowerCase(Locale.ROOT).trim() + "%";
                Predicate titleLike = cb.like(cb.lower(root.get("title")), pattern);
                Predicate descLike = cb.like(cb.lower(root.get("description")), pattern);
                Predicate summaryLike = cb.like(cb.lower(root.get("summary")), pattern);
                Predicate slugLike = cb.like(cb.lower(root.get("slug")), pattern);
                predicates.add(cb.or(titleLike, descLike, summaryLike, slugLike));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Expedition> page = expeditionRepository.findAll(spec, pageable);
        return page.map(exp -> {
            long pubCount = publicationRepository.countByExpeditionId(exp.getId());
            long mediaCount = mediaRepository.countByExpeditionId(exp.getId());
            long datasetCount = datasetRepository.countByExpeditionId(exp.getId());
            return ExpeditionResponse.fromEntity(exp, pubCount, mediaCount, datasetCount);
        });
    }

    /**
     * Resolves an expedition by its UUID or unique slug, returning detailed counts.
     */
    @Transactional(readOnly = true)
    public ExpeditionResponse getExpeditionByIdOrSlug(String idOrSlug) {
        Expedition exp = findEntityByIdOrSlug(idOrSlug);
        long pubCount = publicationRepository.countByExpeditionId(exp.getId());
        long mediaCount = mediaRepository.countByExpeditionId(exp.getId());
        long datasetCount = datasetRepository.countByExpeditionId(exp.getId());
        return ExpeditionResponse.fromEntity(exp, pubCount, mediaCount, datasetCount);
    }

    /**
     * Returns aggregate counts of papers, media, and datasets for an expedition.
     */
    @Transactional(readOnly = true)
    public ExpeditionStatsResponse getExpeditionStats(String idOrSlug) {
        Expedition exp = findEntityByIdOrSlug(idOrSlug);
        long pubCount = publicationRepository.countByExpeditionId(exp.getId());
        long mediaCount = mediaRepository.countByExpeditionId(exp.getId());
        long datasetCount = datasetRepository.countByExpeditionId(exp.getId());
        long total = pubCount + mediaCount + datasetCount;

        return new ExpeditionStatsResponse(
                exp.getId(),
                exp.getSlug(),
                exp.getTitle(),
                pubCount,
                mediaCount,
                datasetCount,
                total
        );
    }

    /**
     * Creates a new scientific expedition.
     */
    @Transactional
    public ExpeditionResponse createExpedition(ExpeditionRequest request, UserPrincipal currentUser) {
        String slug = StringUtils.hasText(request.slug())
                ? generateSafeSlug(request.slug())
                : generateSafeSlug(request.title());

        if (expeditionRepository.existsBySlug(slug)) {
            slug = slug + "-" + UUID.randomUUID().toString().substring(0, 8);
        }

        Expedition exp = new Expedition();
        exp.setTitle(request.title());
        exp.setSlug(slug);
        exp.setDescription(request.description());
        exp.setSummary(request.summary());
        exp.setRegion(request.region());
        exp.setStartDate(request.startDate());
        exp.setEndDate(request.endDate());
        exp.setStatus(request.status() != null ? request.status() : ExpeditionStatus.PLANNED);
        exp.setCoverImageUrl(request.coverImageUrl());

        if (currentUser != null && currentUser.getId() != null) {
            userRepository.findById(currentUser.getId()).ifPresent(exp::setCreatedBy);
        }

        Expedition saved = expeditionRepository.save(exp);
        log.info("Created scientific expedition '{}' (slug: {})", saved.getTitle(), saved.getSlug());
        return ExpeditionResponse.fromEntity(saved, 0, 0, 0);
    }

    /**
     * Updates an existing expedition.
     */
    @Transactional
    public ExpeditionResponse updateExpedition(String idOrSlug, ExpeditionRequest request) {
        Expedition exp = findEntityByIdOrSlug(idOrSlug);

        if (StringUtils.hasText(request.title())) {
            exp.setTitle(request.title());
        }
        if (StringUtils.hasText(request.description())) {
            exp.setDescription(request.description());
        }
        if (request.summary() != null) {
            exp.setSummary(request.summary());
        }
        if (request.region() != null) {
            exp.setRegion(request.region());
        }
        if (request.startDate() != null) {
            exp.setStartDate(request.startDate());
        }
        if (request.endDate() != null) {
            exp.setEndDate(request.endDate());
        }
        if (request.status() != null) {
            exp.setStatus(request.status());
        }
        if (request.coverImageUrl() != null) {
            exp.setCoverImageUrl(request.coverImageUrl());
        }

        Expedition updated = expeditionRepository.save(exp);
        long pubCount = publicationRepository.countByExpeditionId(updated.getId());
        long mediaCount = mediaRepository.countByExpeditionId(updated.getId());
        long datasetCount = datasetRepository.countByExpeditionId(updated.getId());
        return ExpeditionResponse.fromEntity(updated, pubCount, mediaCount, datasetCount);
    }

    /**
     * Deletes an expedition by UUID or slug.
     */
    @Transactional
    public void deleteExpedition(String idOrSlug) {
        Expedition exp = findEntityByIdOrSlug(idOrSlug);
        expeditionRepository.delete(exp);
        log.info("Deleted expedition '{}' (id: {})", exp.getTitle(), exp.getId());
    }

    public Expedition findEntityByIdOrSlug(String idOrSlug) {
        if (!StringUtils.hasText(idOrSlug)) {
            throw new NoSuchElementException("Expedition identifier must not be empty");
        }

        // Try UUID lookup
        try {
            UUID uuid = UUID.fromString(idOrSlug);
            Optional<Expedition> byId = expeditionRepository.findById(uuid);
            if (byId.isPresent()) {
                return byId.get();
            }
        } catch (IllegalArgumentException ignored) {
            // Not a UUID, fallback to slug lookup
        }

        return expeditionRepository.findBySlug(idOrSlug)
                .orElseThrow(() -> new NoSuchElementException("Expedition not found for identifier: " + idOrSlug));
    }

    private String generateSafeSlug(String input) {
        if (!StringUtils.hasText(input)) {
            return "expedition-" + UUID.randomUUID().toString().substring(0, 8);
        }
        return input.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
    }
}
