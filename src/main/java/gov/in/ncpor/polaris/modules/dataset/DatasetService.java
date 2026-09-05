package gov.in.ncpor.polaris.modules.dataset;

import gov.in.ncpor.polaris.domain.entity.ActivityLog;
import gov.in.ncpor.polaris.domain.entity.Dataset;
import gov.in.ncpor.polaris.domain.entity.Expedition;
import gov.in.ncpor.polaris.domain.entity.ScientificEmbedding;
import gov.in.ncpor.polaris.domain.enums.DatasetFormat;
import gov.in.ncpor.polaris.domain.enums.Region;
import gov.in.ncpor.polaris.domain.enums.SourceType;
import gov.in.ncpor.polaris.domain.repository.ActivityLogRepository;
import gov.in.ncpor.polaris.domain.repository.DatasetRepository;
import gov.in.ncpor.polaris.domain.repository.ExpeditionRepository;
import gov.in.ncpor.polaris.domain.repository.ScientificEmbeddingRepository;
import gov.in.ncpor.polaris.domain.repository.UserRepository;
import gov.in.ncpor.polaris.modules.dataset.dto.DatasetDownloadResponse;
import gov.in.ncpor.polaris.modules.dataset.dto.DatasetRequest;
import gov.in.ncpor.polaris.modules.dataset.dto.DatasetResponse;
import gov.in.ncpor.polaris.modules.embeddings.EmbeddingService;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.UUID;

/**
 * Service managing open scientific polar datasets, downloads, atomic analytics,
 * S3 archiving, and automated RAG embedding synchronization.
 */
@Service
public class DatasetService {

    private static final Logger log = LoggerFactory.getLogger(DatasetService.class);

    private final DatasetRepository datasetRepository;
    private final ExpeditionRepository expeditionRepository;
    private final UserRepository userRepository;
    private final ActivityLogRepository activityLogRepository;
    private final StorageService storageService;
    private final EmbeddingService embeddingService;
    private final ScientificEmbeddingRepository scientificEmbeddingRepository;

    public DatasetService(DatasetRepository datasetRepository,
                          ExpeditionRepository expeditionRepository,
                          UserRepository userRepository,
                          ActivityLogRepository activityLogRepository,
                          StorageService storageService,
                          EmbeddingService embeddingService,
                          ScientificEmbeddingRepository scientificEmbeddingRepository) {
        this.datasetRepository = datasetRepository;
        this.expeditionRepository = expeditionRepository;
        this.userRepository = userRepository;
        this.activityLogRepository = activityLogRepository;
        this.storageService = storageService;
        this.embeddingService = embeddingService;
        this.scientificEmbeddingRepository = scientificEmbeddingRepository;
    }

    /**
     * Lists open datasets with dynamic filters (format, region, discipline, station).
     */
    @Transactional(readOnly = true)
    public Page<DatasetResponse> listDatasets(DatasetFormat format,
                                              Region region,
                                              String discipline,
                                              String station,
                                              Pageable pageable) {
        Specification<Dataset> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (format != null) {
                predicates.add(cb.equal(root.get("format"), format));
            }
            if (region != null) {
                Join<Dataset, Expedition> expJoin = root.join("expedition", JoinType.LEFT);
                predicates.add(cb.equal(expJoin.get("region"), region));
            }
            if (StringUtils.hasText(discipline)) {
                String pattern = "%" + discipline.toLowerCase(Locale.ROOT).trim() + "%";
                Predicate titleLike = cb.like(cb.lower(root.get("title")), pattern);
                Predicate descLike = cb.like(cb.lower(root.get("description")), pattern);
                predicates.add(cb.or(titleLike, descLike));
            }
            if (StringUtils.hasText(station)) {
                String pattern = "%" + station.toLowerCase(Locale.ROOT).trim() + "%";
                Predicate titleLike = cb.like(cb.lower(root.get("title")), pattern);
                Predicate descLike = cb.like(cb.lower(root.get("description")), pattern);
                predicates.add(cb.or(titleLike, descLike));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return datasetRepository.findAll(spec, pageable).map(DatasetResponse::fromEntity);
    }

    /**
     * Resolves a dataset by UUID with scientific citation string.
     */
    @Transactional(readOnly = true)
    public DatasetResponse getDatasetById(UUID id) {
        Dataset ds = datasetRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Dataset not found for ID: " + id));
        return DatasetResponse.fromEntity(ds);
    }

    /**
     * Atomically increments the download counter, records an audit activity log,
     * and returns the public download URL payload.
     */
    @Transactional
    public DatasetDownloadResponse downloadDataset(UUID id, String ipAddress, UserPrincipal currentUser) {
        Dataset ds = datasetRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Dataset not found for ID: " + id));

        // 1. Atomically increment download count
        datasetRepository.incrementDownloadCount(id);
        int newCount = ds.getDownloadCount() + 1;

        // 2. Audit log download event
        try {
            ActivityLog activityLog = new ActivityLog();
            activityLog.setAction("DATASET_DOWNLOAD");
            activityLog.setEntityType("Dataset");
            activityLog.setEntityId(id);
            activityLog.setIpAddress(ipAddress);
            activityLog.setDetails("Dataset downloaded: " + ds.getTitle() + " (Format: " + ds.getFormat() + ")");

            if (currentUser != null && currentUser.getId() != null) {
                userRepository.findById(currentUser.getId()).ifPresent(activityLog::setUser);
            }
            activityLogRepository.save(activityLog);
        } catch (Exception e) {
            log.warn("Failed recording activity log for dataset download {}: {}", id, e.getMessage());
        }

        log.info("Dataset download recorded for '{}' (new count: {})", ds.getTitle(), newCount);

        return new DatasetDownloadResponse(
                ds.getId(),
                ds.getTitle(),
                ds.getFileUrl(),
                newCount,
                ds.getFormat().name(),
                ds.getLicense()
        );
    }

    /**
     * Creates a new scientific dataset, optionally uploading its file and creating RAG embeddings.
     */
    @Transactional
    public DatasetResponse createDataset(DatasetRequest request,
                                         MultipartFile file,
                                         UserPrincipal currentUser) {
        Dataset ds = new Dataset();
        ds.setTitle(request.title());
        ds.setDescription(request.description());
        ds.setFormat(request.format());
        ds.setDoi(request.doi());
        ds.setLicense(StringUtils.hasText(request.license()) ? request.license() : "CC-BY-4.0");

        if (request.expeditionId() != null) {
            expeditionRepository.findById(request.expeditionId()).ifPresent(ds::setExpedition);
        }
        if (currentUser != null && currentUser.getId() != null) {
            userRepository.findById(currentUser.getId()).ifPresent(ds::setCreatedBy);
        }

        // Handle binary dataset upload
        if (file != null && !file.isEmpty()) {
            try {
                String originalFilename = file.getOriginalFilename() != null ? file.getOriginalFilename() : "dataset.bin";
                String key = "datasets/" + UUID.randomUUID() + "_" + originalFilename.replaceAll("\\s+", "_");
                String contentType = file.getContentType() != null ? file.getContentType() : "application/octet-stream";
                String uploadedUrl = storageService.uploadFile(storageService.getDatasetsBucket(), key, file.getBytes(), contentType);

                ds.setFileUrl(uploadedUrl);
                ds.setFileSize(file.getSize());
            } catch (IOException e) {
                log.error("Failed uploading dataset binary payload: {}", e.getMessage(), e);
                throw new RuntimeException("Failed to upload dataset file: " + e.getMessage(), e);
            }
        } else if (StringUtils.hasText(request.fileUrl())) {
            ds.setFileUrl(request.fileUrl());
            ds.setFileSize(request.fileSize() != null ? request.fileSize() : 0L);
        } else {
            throw new IllegalArgumentException("A dataset file or fileUrl must be provided");
        }

        Dataset saved = datasetRepository.save(ds);
        log.info("Saved dataset '{}' (id: {})", saved.getTitle(), saved.getId());

        // Automatically upsert ScientificEmbedding chunk for RAG
        upsertDatasetEmbedding(saved);

        return DatasetResponse.fromEntity(saved);
    }

    /**
     * Updates an existing dataset.
     */
    @Transactional
    public DatasetResponse updateDataset(UUID id, DatasetRequest request, MultipartFile file) {
        Dataset ds = datasetRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Dataset not found for ID: " + id));

        if (StringUtils.hasText(request.title())) {
            ds.setTitle(request.title());
        }
        if (request.description() != null) {
            ds.setDescription(request.description());
        }
        if (request.format() != null) {
            ds.setFormat(request.format());
        }
        if (request.doi() != null) {
            ds.setDoi(request.doi());
        }
        if (request.license() != null) {
            ds.setLicense(request.license());
        }
        if (request.expeditionId() != null) {
            expeditionRepository.findById(request.expeditionId()).ifPresent(ds::setExpedition);
        }

        if (file != null && !file.isEmpty()) {
            try {
                String originalFilename = file.getOriginalFilename() != null ? file.getOriginalFilename() : "dataset.bin";
                String key = "datasets/" + UUID.randomUUID() + "_" + originalFilename.replaceAll("\\s+", "_");
                String contentType = file.getContentType() != null ? file.getContentType() : "application/octet-stream";
                String uploadedUrl = storageService.uploadFile(storageService.getDatasetsBucket(), key, file.getBytes(), contentType);

                ds.setFileUrl(uploadedUrl);
                ds.setFileSize(file.getSize());
            } catch (IOException e) {
                log.error("Failed updating dataset binary file: {}", e.getMessage(), e);
                throw new RuntimeException("Failed to update dataset file: " + e.getMessage(), e);
            }
        } else if (StringUtils.hasText(request.fileUrl())) {
            ds.setFileUrl(request.fileUrl());
            if (request.fileSize() != null) {
                ds.setFileSize(request.fileSize());
            }
        }

        Dataset updated = datasetRepository.save(ds);
        upsertDatasetEmbedding(updated);

        return DatasetResponse.fromEntity(updated);
    }

    /**
     * Deletes a dataset and its associated scientific embedding.
     */
    @Transactional
    public void deleteDataset(UUID id) {
        Dataset ds = datasetRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Dataset not found for ID: " + id));

        String embeddingId = "ds-" + ds.getId();
        scientificEmbeddingRepository.findById(embeddingId).ifPresent(scientificEmbeddingRepository::delete);
        datasetRepository.delete(ds);
        log.info("Deleted dataset '{}' (id: {})", ds.getTitle(), ds.getId());
    }

    private void upsertDatasetEmbedding(Dataset dataset) {
        try {
            String content = dataset.getTitle() + ". " + (dataset.getDescription() != null ? dataset.getDescription() : "");
            float[] vector = embeddingService.generateEmbedding(content);

            String embeddingId = "ds-" + dataset.getId();
            String metadata = String.format("{\"format\":\"%s\",\"doi\":\"%s\",\"license\":\"%s\"}",
                    dataset.getFormat().name(),
                    dataset.getDoi() != null ? dataset.getDoi() : "",
                    dataset.getLicense());

            ScientificEmbedding embedding = scientificEmbeddingRepository.findById(embeddingId)
                    .orElse(new ScientificEmbedding());
            embedding.setId(embeddingId);
            embedding.setSourceType(SourceType.DATASET);
            embedding.setSourceId(dataset.getId());
            embedding.setTitle(dataset.getTitle());
            embedding.setContent(content);
            embedding.setMetadata(metadata);
            embedding.setEmbedding(vector);

            scientificEmbeddingRepository.save(embedding);
            log.info("Upserted scientific RAG embedding for dataset: {}", dataset.getId());

        } catch (Exception e) {
            log.warn("Failed generating automated embedding for dataset {}: {}", dataset.getId(), e.getMessage());
        }
    }
}
