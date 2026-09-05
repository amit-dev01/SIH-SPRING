package gov.in.ncpor.polaris.modules.outreach;

import gov.in.ncpor.polaris.domain.entity.ActivityLog;
import gov.in.ncpor.polaris.domain.entity.Expedition;
import gov.in.ncpor.polaris.domain.entity.GeneratedContent;
import gov.in.ncpor.polaris.domain.entity.Publication;
import gov.in.ncpor.polaris.domain.entity.User;
import gov.in.ncpor.polaris.domain.enums.ContentStatus;
import gov.in.ncpor.polaris.domain.enums.Region;
import gov.in.ncpor.polaris.domain.enums.Role;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OutreachServiceTest {

    @Mock
    private GeneratedContentRepository generatedContentRepository;

    @Mock
    private ActivityLogRepository activityLogRepository;

    @Mock
    private AiService aiService;

    @Mock
    private ExpeditionRepository expeditionRepository;

    @Mock
    private PublicationRepository publicationRepository;

    @Mock
    private DatasetRepository datasetRepository;

    @Mock
    private MediaRepository mediaRepository;

    @Mock
    private UserRepository userRepository;

    private OutreachService outreachService;
    private User testResearcher;
    private User testAdmin;

    @BeforeEach
    void setUp() {
        outreachService = new OutreachService(
                generatedContentRepository,
                activityLogRepository,
                aiService,
                expeditionRepository,
                publicationRepository,
                datasetRepository,
                mediaRepository,
                userRepository
        );

        testResearcher = new User();
        testResearcher.setId(UUID.randomUUID());
        testResearcher.setEmail("researcher@ncpor.res.in");
        testResearcher.setName("Dr. Polar Scientist");
        testResearcher.setRole(Role.RESEARCHER);

        testAdmin = new User();
        testAdmin.setId(UUID.randomUUID());
        testAdmin.setEmail("admin@polaris.gov.in");
        testAdmin.setName("Outreach Admin");
        testAdmin.setRole(Role.ADMIN);
    }

    @Test
    @DisplayName("generateOutreachDraft should extract publication context, invoke AI service, and persist DRAFT with audit log")
    void generateOutreachDraft_FromPublication_Success() {
        UUID pubId = UUID.randomUUID();
        Expedition expedition = new Expedition();
        expedition.setRegion(Region.ARCTIC);

        Publication publication = new Publication();
        publication.setId(pubId);
        publication.setTitle("Microplastics in Arctic Snow");
        publication.setAuthors(List.of("Sharma, A.", "Patel, R."));
        publication.setJournal("Polar Science");
        publication.setPublishedDate(java.time.LocalDate.of(2024, 6, 1));
        publication.setDoi("10.1016/j.polar.2024.101000");
        publication.setExpedition(expedition);
        publication.setAbstractText("This paper quantifies anthropogenic microplastic particles at Ny-Ålesund.");

        when(publicationRepository.findById(pubId)).thenReturn(Optional.of(publication));
        when(aiService.generateContent(anyString(), anyString(), eq(SocialPlatform.TWITTER), anyString()))
                .thenReturn("Breakthrough research from #NCPOR: Microplastic deposition detected in Arctic snow at Ny-Ålesund! #MoES #PolarScience");

        when(generatedContentRepository.save(any(GeneratedContent.class))).thenAnswer(inv -> {
            GeneratedContent gc = inv.getArgument(0);
            gc.setId(UUID.randomUUID());
            return gc;
        });

        GenerateOutreachRequest request = new GenerateOutreachRequest(
                SourceType.PUBLICATION,
                pubId,
                SocialPlatform.TWITTER,
                "Focus on environmental conservation implications"
        );

        OutreachResponse response = outreachService.generateOutreachDraft(request, testResearcher);

        assertNotNull(response);
        assertNotNull(response.id());
        assertEquals(SourceType.PUBLICATION, response.sourceType());
        assertEquals(pubId, response.sourceId());
        assertEquals(SocialPlatform.TWITTER, response.platform());
        assertEquals(ContentStatus.DRAFT, response.status());
        assertTrue(response.contentText().contains("Microplastic deposition"));
        assertEquals("Microplastics in Arctic Snow", response.sourceTitle());

        // Verify AI service was invoked with science communicator persona
        verify(aiService).generateContent(
                contains("National Centre for Polar and Ocean Research"),
                contains("Focus on environmental conservation implications"),
                eq(SocialPlatform.TWITTER),
                contains("Microplastics in Arctic Snow")
        );

        // Verify audit trail logged
        verify(activityLogRepository).save(argThat(log ->
                "OUTREACH_DRAFT_GENERATED".equals(log.getAction()) &&
                        "GENERATED_CONTENT".equals(log.getEntityType())
        ));
    }

    @Test
    @DisplayName("Editorial lifecycle: update draft, approve, and publish content")
    void editorialWorkflow_UpdateApprovePublish_Success() {
        UUID contentId = UUID.randomUUID();
        GeneratedContent content = new GeneratedContent();
        content.setId(contentId);
        content.setStatus(ContentStatus.DRAFT);
        content.setSourceType(SourceType.EXPEDITION);
        content.setPlatform(SocialPlatform.LINKEDIN);
        content.setContentText("Initial AI text draft");
        content.setCreatedBy(testResearcher);

        when(generatedContentRepository.findById(contentId)).thenReturn(Optional.of(content));
        when(generatedContentRepository.save(any(GeneratedContent.class))).thenAnswer(inv -> inv.getArgument(0));

        // 1. Update draft
        UpdateDraftRequest updateRequest = new UpdateDraftRequest(
                "Refined LinkedIn article with verified Antarctic ice core metrics.",
                List.of("https://cdn.polaris.ncpor.gov.in/media/ice-cores.jpg")
        );
        OutreachResponse updated = outreachService.updateDraft(contentId, updateRequest, testResearcher);
        assertEquals("Refined LinkedIn article with verified Antarctic ice core metrics.", updated.contentText());
        assertEquals(1, updated.mediaUrls().size());

        // 2. Approve content
        OutreachResponse approved = outreachService.approveContent(contentId, testAdmin);
        assertEquals(ContentStatus.APPROVED, approved.status());
        assertEquals(testAdmin.getId(), approved.approvedById());
        assertNull(approved.rejectionReason());

        // 3. Publish content
        OutreachResponse published = outreachService.publishContent(contentId, testAdmin);
        assertEquals(ContentStatus.PUBLISHED, published.status());
        assertNotNull(published.publishedAt());

        // Verify 3 distinct activity logs recorded
        verify(activityLogRepository, times(3)).save(any(ActivityLog.class));
    }

    @Test
    @DisplayName("Editorial rejection and scheduling: verify rejection reason and scheduledAt timestamp")
    void rejectAndScheduleContent_Success() {
        UUID contentId = UUID.randomUUID();
        GeneratedContent content = new GeneratedContent();
        content.setId(contentId);
        content.setStatus(ContentStatus.DRAFT);
        content.setSourceType(SourceType.DATASET);
        content.setPlatform(SocialPlatform.WEBSITE);
        content.setContentText("Himalayan Glacier Mass Balance 2024 story");

        when(generatedContentRepository.findById(contentId)).thenReturn(Optional.of(content));
        when(generatedContentRepository.save(any(GeneratedContent.class))).thenAnswer(inv -> inv.getArgument(0));

        // 1. Reject content
        String rejectionReason = "Need additional validation on Chandra basin ablation rates.";
        OutreachResponse rejected = outreachService.rejectContent(contentId, rejectionReason, testAdmin);
        assertEquals(ContentStatus.REJECTED, rejected.status());
        assertEquals(rejectionReason, rejected.rejectionReason());

        // 2. Schedule content
        Instant scheduledTime = Instant.parse("2026-11-01T10:00:00Z");
        OutreachResponse scheduled = outreachService.scheduleContent(contentId, scheduledTime, testAdmin);
        assertEquals(ContentStatus.SCHEDULED, scheduled.status());
        assertEquals(scheduledTime, scheduled.scheduledAt());

        verify(activityLogRepository, times(2)).save(any(ActivityLog.class));
    }

    @Test
    @DisplayName("listPublished should query only PUBLISHED items and map to DTOs")
    void listPublished_Success() {
        GeneratedContent publishedItem = new GeneratedContent();
        publishedItem.setId(UUID.randomUUID());
        publishedItem.setStatus(ContentStatus.PUBLISHED);
        publishedItem.setPlatform(SocialPlatform.TWITTER);
        publishedItem.setContentText("Polar science news live feed post");
        publishedItem.setPublishedAt(Instant.now());

        Page<GeneratedContent> pageResult = new PageImpl<>(List.of(publishedItem));
        when(generatedContentRepository.findAll(any(Specification.class), any(PageRequest.class)))
                .thenReturn(pageResult);

        Page<OutreachResponse> feed = outreachService.listPublished(SocialPlatform.TWITTER, PageRequest.of(0, 10));

        assertNotNull(feed);
        assertEquals(1, feed.getTotalElements());
        assertEquals(ContentStatus.PUBLISHED, feed.getContent().get(0).status());
    }
}
