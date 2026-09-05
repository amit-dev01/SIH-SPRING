package gov.in.ncpor.polaris.modules.media;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class MediaProcessingServiceTest {

    private MediaProcessingService processingService;

    @BeforeEach
    void setUp() {
        processingService = new MediaProcessingService();
    }

    @Test
    @DisplayName("Should generate thumbnail from image bytes scaled to max 300x300")
    void testGenerateThumbnailFromValidImage() throws IOException {
        // Create an 800x600 dummy image
        BufferedImage testImg = new BufferedImage(800, 600, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = testImg.createGraphics();
        g.setColor(Color.BLUE);
        g.fillRect(0, 0, 800, 600);
        g.dispose();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(testImg, "jpg", baos);
        byte[] originalBytes = baos.toByteArray();

        byte[] thumbBytes = processingService.generateWebpThumbnail(originalBytes, 300, 300);

        assertNotNull(thumbBytes);
        assertTrue(thumbBytes.length > 0);

        // Verify output thumbnail can be decoded and respects max dimensions <= 300x300
        BufferedImage thumbImg = ImageIO.read(new ByteArrayInputStream(thumbBytes));
        assertNotNull(thumbImg);
        assertTrue(thumbImg.getWidth() <= 300);
        assertTrue(thumbImg.getHeight() <= 300);
    }

    @Test
    @DisplayName("Should silently skip non-image files (CSV, PDF, text, video) and return null")
    void testSkipNonImageFiles() {
        byte[] csvBytes = "id,station,temperature\n1,Bharati,-18.5\n2,Maitri,-22.0".getBytes();

        byte[] result = processingService.generateWebpThumbnail(csvBytes, 300, 300);

        assertNull(result, "Non-image files must be skipped silently without exception");
    }

    @Test
    @DisplayName("Should handle null or empty byte arrays gracefully")
    void testNullOrEmptyBytes() {
        assertNull(processingService.generateWebpThumbnail(null, 300, 300));
        assertNull(processingService.generateWebpThumbnail(new byte[0], 300, 300));
    }
}
