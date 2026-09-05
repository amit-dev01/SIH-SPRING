package gov.in.ncpor.polaris.domain.repository;

import gov.in.ncpor.polaris.domain.entity.Media;
import gov.in.ncpor.polaris.domain.enums.MediaType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MediaRepository extends JpaRepository<Media, UUID>, JpaSpecificationExecutor<Media> {

    List<Media> findByExpeditionId(UUID expeditionId);

    Page<Media> findByExpeditionId(UUID expeditionId, Pageable pageable);

    long countByExpeditionId(UUID expeditionId);

    List<Media> findByType(MediaType type);

    Page<Media> findByType(MediaType type, Pageable pageable);

    List<Media> findByUploadedById(UUID uploadedById);

    List<Media> findByLocationLatIsNotNullAndLocationLngIsNotNull();
}
