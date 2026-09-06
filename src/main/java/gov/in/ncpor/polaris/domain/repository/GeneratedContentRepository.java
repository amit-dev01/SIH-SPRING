package gov.in.ncpor.polaris.domain.repository;

import gov.in.ncpor.polaris.domain.entity.GeneratedContent;
import gov.in.ncpor.polaris.domain.enums.ContentStatus;
import gov.in.ncpor.polaris.domain.enums.SocialPlatform;
import gov.in.ncpor.polaris.domain.enums.SourceType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Repository
public interface GeneratedContentRepository extends JpaRepository<GeneratedContent, UUID>, JpaSpecificationExecutor<GeneratedContent> {

    List<GeneratedContent> findByStatus(ContentStatus status);

    Page<GeneratedContent> findByStatus(ContentStatus status, Pageable pageable);

    Page<GeneratedContent> findByStatusIn(Collection<ContentStatus> statuses, Pageable pageable);

    Page<GeneratedContent> findByStatusOrderByPublishedAtDesc(ContentStatus status, Pageable pageable);

    Page<GeneratedContent> findByStatusAndPlatformOrderByPublishedAtDesc(ContentStatus status, SocialPlatform platform, Pageable pageable);

    List<GeneratedContent> findByPlatform(SocialPlatform platform);

    List<GeneratedContent> findBySourceTypeAndSourceId(SourceType sourceType, UUID sourceId);

    Page<GeneratedContent> findBySourceTypeAndSourceId(SourceType sourceType, UUID sourceId, Pageable pageable);

    long countByStatus(ContentStatus status);

    long countByPlatform(SocialPlatform platform);
}

