package gov.in.ncpor.polaris.domain.repository;

import gov.in.ncpor.polaris.domain.entity.Publication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PublicationRepository extends JpaRepository<Publication, UUID> {

    Optional<Publication> findByDoi(String doi);

    boolean existsByDoi(String doi);

    List<Publication> findByExpeditionId(UUID expeditionId);

    Page<Publication> findByExpeditionId(UUID expeditionId, Pageable pageable);

    List<Publication> findByCreatedById(UUID createdById);
}
