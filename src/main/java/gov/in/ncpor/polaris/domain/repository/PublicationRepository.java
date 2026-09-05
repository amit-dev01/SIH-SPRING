package gov.in.ncpor.polaris.domain.repository;

import gov.in.ncpor.polaris.domain.entity.Publication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PublicationRepository extends JpaRepository<Publication, UUID>, JpaSpecificationExecutor<Publication> {

    Optional<Publication> findByDoi(String doi);

    boolean existsByDoi(String doi);

    List<Publication> findByExpeditionId(UUID expeditionId);

    Page<Publication> findByExpeditionId(UUID expeditionId, Pageable pageable);

    long countByExpeditionId(UUID expeditionId);

    List<Publication> findByCreatedById(UUID createdById);

    @Query("SELECT EXTRACT(YEAR FROM p.publishedDate) AS yr, COUNT(p) FROM Publication p " +
           "WHERE p.publishedDate IS NOT NULL GROUP BY yr ORDER BY yr DESC")
    List<Object[]> countPublicationsByYear();

    @Query("SELECT p.expedition.region, COUNT(p) FROM Publication p " +
           "WHERE p.expedition IS NOT NULL GROUP BY p.expedition.region")
    List<Object[]> countPublicationsByRegion();
}
