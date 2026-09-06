package gov.in.ncpor.polaris.domain.repository;

import gov.in.ncpor.polaris.domain.entity.Dataset;
import gov.in.ncpor.polaris.domain.enums.DatasetFormat;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DatasetRepository extends JpaRepository<Dataset, UUID>, JpaSpecificationExecutor<Dataset> {

    Optional<Dataset> findByDoi(String doi);

    boolean existsByDoi(String doi);

    List<Dataset> findByExpeditionId(UUID expeditionId);

    Page<Dataset> findByExpeditionId(UUID expeditionId, Pageable pageable);

    long countByExpeditionId(UUID expeditionId);

    List<Dataset> findByFormat(DatasetFormat format);

    Page<Dataset> findByFormat(DatasetFormat format, Pageable pageable);

    @Modifying
    @Query("UPDATE Dataset d SET d.downloadCount = d.downloadCount + 1 WHERE d.id = :id")
    void incrementDownloadCount(UUID id);

    @Query("SELECT COALESCE(SUM(d.downloadCount), 0) FROM Dataset d")
    long sumDownloadCount();

    @Query("SELECT d FROM Dataset d WHERE " +
           "LOWER(d.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(COALESCE(d.description, '')) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<Dataset> searchDatasets(@org.springframework.data.repository.query.Param("query") String query, Pageable pageable);

    @Query("SELECT COALESCE(SUM(d.fileSize), 0) FROM Dataset d")
    long sumFileSize();
}
