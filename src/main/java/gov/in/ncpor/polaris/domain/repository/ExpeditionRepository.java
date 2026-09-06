package gov.in.ncpor.polaris.domain.repository;

import gov.in.ncpor.polaris.domain.entity.Expedition;
import gov.in.ncpor.polaris.domain.enums.ExpeditionStatus;
import gov.in.ncpor.polaris.domain.enums.Region;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ExpeditionRepository extends JpaRepository<Expedition, UUID>, JpaSpecificationExecutor<Expedition> {

    Optional<Expedition> findBySlug(String slug);

    boolean existsBySlug(String slug);

    List<Expedition> findByRegion(Region region);

    List<Expedition> findByStatus(ExpeditionStatus status);

    List<Expedition> findByRegionAndStatus(Region region, ExpeditionStatus status);

    Page<Expedition> findByRegion(Region region, Pageable pageable);

    Page<Expedition> findByStatus(ExpeditionStatus status, Pageable pageable);

    long countByStatus(ExpeditionStatus status);

    @Query("SELECT e FROM Expedition e WHERE " +
           "LOWER(e.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(COALESCE(e.description, '')) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(COALESCE(e.summary, '')) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(CAST(e.region AS string)) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<Expedition> searchExpeditions(@org.springframework.data.repository.query.Param("query") String query, Pageable pageable);

    @Query("SELECT e.title FROM Expedition e WHERE LOWER(e.title) LIKE LOWER(CONCAT(:prefix, '%')) ORDER BY e.title ASC")
    List<String> findTopTitleSuggestions(@org.springframework.data.repository.query.Param("prefix") String prefix, Pageable pageable);
}
