package gov.in.ncpor.polaris.modules.media;

import gov.in.ncpor.polaris.domain.entity.Media;
import gov.in.ncpor.polaris.domain.enums.MediaType;
import gov.in.ncpor.polaris.domain.enums.Role;
import gov.in.ncpor.polaris.domain.repository.ExpeditionRepository;
import gov.in.ncpor.polaris.domain.repository.MediaRepository;
import gov.in.ncpor.polaris.domain.repository.TagRepository;
import gov.in.ncpor.polaris.domain.repository.UserRepository;
import gov.in.ncpor.polaris.modules.media.dto.MediaResponse;
import gov.in.ncpor.polaris.modules.media.dto.MediaUploadRequest;
import gov.in.ncpor.polaris.security.UserPrincipal;
import gov.in.ncpor.polaris.services.storage.StorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MediaServiceTest {

    @Mock
    private MediaRepository mediaRepository;

    @Mock
    private StorageService storageService;

    @Mock
    private MediaProcessingService mediaProcessingService;

    @Mock
    private ExpeditionRepository expeditionRepository;

    @Mock
    private TagRepository tagRepository;

    @Mock
    private UserRepository userRepository;

    private MediaService mediaService;

    @BeforeEach
    void setUp() {
        mediaService = new MediaService(
                mediaRepository,
                storageService,
                mediaProcessingService,
                expeditionRepository,
                tagRepository,
                userRepository
        );
        lenient().when(storageService.getMediaBucket()).thenReturn("polar-media");
    }

    @Test
    @DisplayName("Should upload photo and generate thumbnail")
    void testUploadPhotoWithThumbnail() {
        byte[] mockBytes = "image-data".getBytes();
        byte[] mockThumbBytes = "thumb-data".getBytes();
        MockMultipartFile file = new MockMultipartFile("file", "antarctica.jpg", "image/jpeg", mockBytes);

        when(mediaProcessingService.generateWebpThumbnail(mockBytes, 300, 300)).thenReturn(mockThumbBytes);
        when(storageService.uploadFile(eq("polar-media"), contains("raw/"), eq(mockBytes), eq("image/jpeg")))
                .thenReturn("https://cdn.polaris.gov.in/polar-media/raw/antarctica.jpg");
        when(storageService.uploadFile(eq("polar-media"), contains("thumbnails/"), eq(mockThumbBytes), eq("image/webp")))
                .thenReturn("https://cdn.polaris.gov.in/polar-media/thumbnails/antarctica_thumb.webp");

        when(mediaRepository.save(any(Media.class))).thenAnswer(invocation -> {
            Media m = invocation.getArgument(0);
            m.setId(UUID.randomUUID());
            return m;
        });

        UserPrincipal user = new UserPrincipal(UUID.randomUUID(), "test@ncpor.res.in", "Scientist", Role.RESEARCHER, "NCPOR");
        MediaUploadRequest request = new MediaUploadRequest("Antarctica Ice Shelf", "Glacier photo", MediaType.PHOTO, null, -70.0, 12.0, null, null);

        MediaResponse response = mediaService.uploadMedia(file, request, user);

        assertNotNull(response);
        assertEquals("Antarctica Ice Shelf", response.title());
        assertEquals("https://cdn.polaris.gov.in/polar-media/raw/antarctica.jpg", response.fileUrl());
        assertEquals("https://cdn.polaris.gov.in/polar-media/thumbnails/antarctica_thumb.webp", response.thumbnailUrl());
        verify(mediaProcessingService, times(1)).generateWebpThumbnail(mockBytes, 300, 300);
    }

    @Test
    @DisplayName("Should reject bulk upload with more than 20 files")
    void testBulkUploadExceedsLimit() {
        MultipartFile[] files = new MultipartFile[21];
        for (int i = 0; i < 21; i++) {
            files[i] = new MockMultipartFile("file", "photo" + i + ".jpg", "image/jpeg", new byte[10]);
        }

        assertThrows(IllegalArgumentException.class, () -> mediaService.bulkUpload(files, null, null));
    }

    @Test
    @DisplayName("Should delete media record and purge both original and thumbnail files from storage")
    void testDeleteMediaPurgesStorage() {
        UUID mediaId = UUID.randomUUID();
        Media media = new Media();
        media.setId(mediaId);
        media.setFileUrl("https://cdn.polaris.gov.in/polar-media/raw/file1.jpg");
        media.setThumbnailUrl("https://cdn.polaris.gov.in/polar-media/thumbnails/file1_thumb.webp");

        when(mediaRepository.findById(mediaId)).thenReturn(Optional.of(media));

        mediaService.deleteMedia(mediaId, null);

        verify(storageService, times(1)).deleteFile("polar-media", "raw/file1.jpg");
        verify(storageService, times(1)).deleteFile("polar-media", "thumbnails/file1_thumb.webp");
        verify(mediaRepository, times(1)).delete(media);
    }
}
