package gov.in.ncpor.polaris.modules.publication;

import gov.in.ncpor.polaris.domain.entity.Expedition;
import gov.in.ncpor.polaris.domain.entity.Publication;
import gov.in.ncpor.polaris.domain.entity.ScientificEmbedding;
import gov.in.ncpor.polaris.domain.enums.Region;
import gov.in.ncpor.polaris.domain.enums.SourceType;
import gov.in.ncpor.polaris.domain.repository.ExpeditionRepository;
import gov.in.ncpor.polaris.domain.repository.PublicationRepository;
import gov.in.ncpor.polaris.domain.repository.ScientificEmbeddingRepository;
import gov.in.ncpor.polaris.domain.repository.UserRepository;
import gov.in.ncpor.polaris.modules.embeddings.EmbeddingService;
import gov.in.ncpor.polaris.modules.publication.dto.PublicationRequest;
import gov.in.ncpor.polaris.modules.publication.dto.PublicationResponse;
import gov.in.ncpor.polaris.modules.publication.dto.PublicationStatsResponse;
import gov.in.ncpor.polaris.security.UserPrincipal;
import gov.in.ncpor.polaris.services.storage.StorageService;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.TreeMap;
import java.util.UUID;

/**
 * Service managing scientific research publications, full-text metadata, PDF archiving,
 * and automatic RAG embedding upserts.
 */
@Service
public class PublicationService {

    private static final Logger log = LoggerFactory.getLogger(PublicationService.class);

    private final PublicationRepository publicationRepository;
    private final ExpeditionRepository expeditionRepository;
    private final UserRepository userRepository;
    private final StorageService storageService;
    private final EmbeddingService embeddingService;
    private final ScientificEmbeddingRepository scientificEmbeddingRepository;

    public PublicationService(PublicationRepository publicationRepository,
                              ExpeditionRepository expeditionRepository,
                              UserRepository userRepository,
                              StorageService storageService,
                              EmbeddingService embeddingService,
                              ScientificEmbeddingRepository scientificEmbeddingRepository) {
        this.publicationRepository = publicationRepository;
        this.expeditionRepository = expeditionRepository;
        this.userRepository = userRepository;
        this.storageService = storageService;
        this.embeddingService = embeddingService;
        this.scientificEmbeddingRepository = scientificEmbeddingRepository;
    }

    /**
     * Lists publications with multi-field filtering (author, journal, year, region, DOI).
     */
    @Transactional(readOnly = true)
    public Page<PublicationResponse> listPublications(String author,
                                                      String journal,
                                                      Integer year,
                                                      Region region,
                                                      String doi,
                                                      Pageable pageable) {
        Specification<Publication> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(author)) {
                String pattern = "%" + author.toLowerCase(Locale.ROOT).trim() + "%";
                Join<Publication, String> authorsJoin = root.join("authors", JoinType.LEFT);
                predicates.add(cb.like(cb.lower(authorsJoin), pattern));
                query.distinct(true);
            }
            if (StringUtils.hasText(journal)) {
                String pattern = "%" + journal.toLowerCase(Locale.ROOT).trim() + "%";
                predicates.add(cb.like(cb.lower(root.get("journal")), pattern));
            }
            if (year != null) {
                predicates.add(cb.equal(
                        cb.function("date_part", Integer.class, cb.literal("year"), root.get("publishedDate")),
                        year
                ));
            }
            if (region != null) {
                Join<Publication, Expedition> expJoin = root.join("expedition", JoinType.LEFT);
                predicates.add(cb.equal(expJoin.get("region"), region));
            }
            if (StringUtils.hasText(doi)) {
                predicates.add(cb.equal(cb.lower(root.get("doi")), doi.toLowerCase(Locale.ROOT).trim()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return publicationRepository.findAll(spec, pageable).map(PublicationResponse::fromEntity);
    }

    /**
     * Resolves a publication by its UUID or DOI.
     */
    @Transactional(readOnly = true)
    public PublicationResponse getPublicationByIdOrDoi(String idOrDoi) {
        Publication pub = findEntityByIdOrDoi(idOrDoi);
        return PublicationResponse.fromEntity(pub);
    }

    /**
     * Aggregates 5-year publishing trajectory and regional paper counts.
     */
    @Transactional(readOnly = true)
    public PublicationStatsResponse getPublicationStats() {
        long total = publicationRepository.count();

        // 5-Year Trajectory
        Map<Integer, Long> yearlyTrajectory = new TreeMap<>();
        int currentYear = LocalDate.now().getYear();
        for (int y = currentYear - 4; y <= currentYear; y++) {
            yearlyTrajectory.put(y, 0L);
        }

        List<Object[]> yearRows = publicationRepository.countPublicationsByYear();
        for (Object[] row : yearRows) {
            if (row[0] != null && row[1] != null) {
                int yr = ((Number) row[0]).intValue();
                long count = ((Number) row[1]).longValue();
                if (yearlyTrajectory.containsKey(yr)) {
                    yearlyTrajectory.put(yr, count);
                }
            }
        }

        // Regional Distribution
        Map<String, Long> regionalDistribution = new LinkedHashMap<>();
        for (Region r : Region.values()) {
            regionalDistribution.put(r.name(), 0L);
        }

        List<Object[]> regionRows = publicationRepository.countPublicationsByRegion();
        for (Object[] row : regionRows) {
            if (row[0] != null && row[1] != null) {
                String reg = row[0].toString();
                long count = ((Number) row[1]).longValue();
                regionalDistribution.put(reg, count);
            }
        }

        return new PublicationStatsResponse(total, yearlyTrajectory, regionalDistribution);
    }

    /**
     * Creates a new publication, optionally uploading its PDF and automatically creating RAG embeddings.
     */
    @Transactional
    public PublicationResponse createPublication(PublicationRequest request,
                                                 MultipartFile pdfFile,
                                                 UserPrincipal currentUser) {
        Publication pub = new Publication();
        pub.setTitle(request.title());
        pub.setAbstractText(request.abstractText());
        if (request.authors() != null) {
            pub.setAuthors(new ArrayList<>(request.authors()));
        }
        pub.setJournal(request.journal());
        pub.setDoi(request.doi());
        pub.setPublishedDate(request.publishedDate() != null ? request.publishedDate() : LocalDate.now());

        if (request.expeditionId() != null) {
            expeditionRepository.findById(request.expeditionId()).ifPresent(pub::setExpedition);
        }
        if (currentUser != null && currentUser.getId() != null) {
            userRepository.findById(currentUser.getId()).ifPresent(pub::setCreatedBy);
        }

        // Handle PDF upload
        if (pdfFile != null && !pdfFile.isEmpty()) {
            try {
                String originalFilename = pdfFile.getOriginalFilename() != null ? pdfFile.getOriginalFilename() : "document.pdf";
                String key = "publications/" + UUID.randomUUID() + "_" + originalFilename.replaceAll("\\s+", "_");
                String contentType = pdfFile.getContentType() != null ? pdfFile.getContentType() : "application/pdf";
                String uploadedUrl = storageService.uploadFile(storageService.getPublicationsBucket(), key, pdfFile.getBytes(), contentType);
                pub.setPdfUrl(uploadedUrl);
            } catch (IOException e) {
                log.error("Failed reading PDF file payload for publication: {}", e.getMessage(), e);
                throw new RuntimeException("Failed to process publication PDF file: " + e.getMessage(), e);
            }
        } else if (StringUtils.hasText(request.pdfUrl())) {
            pub.setPdfUrl(request.pdfUrl());
        }

        Publication saved = publicationRepository.save(pub);
        log.info("Persisted publication '{}' (id: {})", saved.getTitle(), saved.getId());

        // Automatically upsert ScientificEmbedding chunk for RAG
        upsertPublicationEmbedding(saved);

        return PublicationResponse.fromEntity(saved);
    }

    /**
     * Updates an existing publication and updates its vector embedding.
     */
    @Transactional
    public PublicationResponse updatePublication(String idOrDoi,
                                                 PublicationRequest request,
                                                 MultipartFile pdfFile) {
        Publication pub = findEntityByIdOrDoi(idOrDoi);

        if (StringUtils.hasText(request.title())) {
            pub.setTitle(request.title());
        }
        if (request.abstractText() != null) {
            pub.setAbstractText(request.abstractText());
        }
        if (request.authors() != null) {
            pub.setAuthors(new ArrayList<>(request.authors()));
        }
        if (request.journal() != null) {
            pub.setJournal(request.journal());
        }
        if (request.doi() != null) {
            pub.setDoi(request.doi());
        }
        if (request.publishedDate() != null) {
            pub.setPublishedDate(request.publishedDate());
        }
        if (request.expeditionId() != null) {
            expeditionRepository.findById(request.expeditionId()).ifPresent(pub::setExpedition);
        }

        if (pdfFile != null && !pdfFile.isEmpty()) {
            try {
                String originalFilename = pdfFile.getOriginalFilename() != null ? pdfFile.getOriginalFilename() : "document.pdf";
                String key = "publications/" + UUID.randomUUID() + "_" + originalFilename.replaceAll("\\s+", "_");
                String contentType = pdfFile.getContentType() != null ? pdfFile.getContentType() : "application/pdf";
                String uploadedUrl = storageService.uploadFile(storageService.getPublicationsBucket(), key, pdfFile.getBytes(), contentType);
                pub.setPdfUrl(uploadedUrl);
            } catch (IOException e) {
                log.error("Failed updating PDF file for publication: {}", e.getMessage(), e);
                throw new RuntimeException("Failed to update publication PDF: " + e.getMessage(), e);
            }
        } else if (StringUtils.hasText(request.pdfUrl())) {
            pub.setPdfUrl(request.pdfUrl());
        }

        Publication updated = publicationRepository.save(pub);
        upsertPublicationEmbedding(updated);

        return PublicationResponse.fromEntity(updated);
    }

    /**
     * Deletes a publication and its associated scientific embedding.
     */
    @Transactional
    public void deletePublication(String idOrDoi) {
        Publication pub = findEntityByIdOrDoi(idOrDoi);
        String embeddingId = "pub-" + pub.getId();
        scientificEmbeddingRepository.findById(embeddingId).ifPresent(scientificEmbeddingRepository::delete);
        publicationRepository.delete(pub);
        log.info("Deleted publication '{}' (id: {})", pub.getTitle(), pub.getId());
    }

    public Publication findEntityByIdOrDoi(String idOrDoi) {
        if (!StringUtils.hasText(idOrDoi)) {
            throw new NoSuchElementException("Publication identifier must not be empty");
        }

        try {
            UUID uuid = UUID.fromString(idOrDoi);
            Optional<Publication> byId = publicationRepository.findById(uuid);
            if (byId.isPresent()) {
                return byId.get();
            }
        } catch (IllegalArgumentException ignored) {
            // Fallback to DOI lookup
        }

        return publicationRepository.findByDoi(idOrDoi)
                .orElseThrow(() -> new NoSuchElementException("Publication not found for identifier: " + idOrDoi));
    }

    private void upsertPublicationEmbedding(Publication publication) {
        try {
            StringBuilder sb = new StringBuilder();
            sb.append(publication.getTitle()).append(". ");
            if (StringUtils.hasText(publication.getAbstractText())) {
                sb.append(publication.getAbstractText());
            }
            if (publication.getAuthors() != null && !publication.getAuthors().isEmpty()) {
                sb.append(" Authors: ").append(String.join(", ", publication.getAuthors()));
            }

            String content = sb.toString();
            float[] vector = embeddingService.generateEmbedding(content);

            String embeddingId = "pub-" + publication.getId();
            String metadata = String.format("{\"doi\":\"%s\",\"journal\":\"%s\"}",
                    publication.getDoi() != null ? publication.getDoi() : "",
                    publication.getJournal() != null ? publication.getJournal() : "");

            ScientificEmbedding embedding = scientificEmbeddingRepository.findById(embeddingId)
                    .orElse(new ScientificEmbedding());
            embedding.setId(embeddingId);
            embedding.setSourceType(SourceType.PUBLICATION);
            embedding.setSourceId(publication.getId());
            embedding.setTitle(publication.getTitle());
            embedding.setContent(content);
            embedding.setMetadata(metadata);
            embedding.setEmbedding(vector);

            scientificEmbeddingRepository.save(embedding);
            log.info("Upserted scientific RAG embedding for publication: {}", publication.getId());

        } catch (Exception e) {
            log.warn("Failed generating automated embedding for publication {}: {}", publication.getId(), e.getMessage());
        }
    }
}
