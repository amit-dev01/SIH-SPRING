package gov.in.ncpor.polaris.modules.media;

import net.coobird.thumbnailator.Thumbnails;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

/**
 * High-performance multimedia image processing and thumbnail generation service.
 * Employs Thumbnailator and TwelveMonkeys ImageIO plugins to transcode to WebP or progressive JPEG.
 */
@Service
public class MediaProcessingService {

    private static final Logger log = LoggerFactory.getLogger(MediaProcessingService.class);

    private static final int DEFAULT_MAX_WIDTH = 300;
    private static final int DEFAULT_MAX_HEIGHT = 300;
    private static final float DEFAULT_QUALITY = 0.85f;

    /**
     * Resizes an image to max dimensions (preserving aspect ratio) and transcodes to WebP (or progressive JPEG).
     * Silently skips and returns null for non-image files (PDF, NetCDF, CSV, video, etc.).
     *
     * @param originalBytes raw input file bytes
     * @param width         max target width (defaults to 300)
     * @param height        max target height (defaults to 300)
     * @return Transcoded WebP/JPEG thumbnail bytes, or null if input is not a readable image
     */
    public byte[] generateWebpThumbnail(byte[] originalBytes, int width, int height) {
        if (originalBytes == null || originalBytes.length == 0) {
            return null;
        }

        int targetWidth = width > 0 ? width : DEFAULT_MAX_WIDTH;
        int targetHeight = height > 0 ? height : DEFAULT_MAX_HEIGHT;

        // Quick verification: test if input stream can be parsed as a readable raster image
        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(originalBytes)) {
            BufferedImage image = ImageIO.read(inputStream);
            if (image == null) {
                // Silently skip non-image files (PDF, NetCDF, CSV, MP4, etc.)
                log.debug("Skipping thumbnail generation: file is not a supported raster image");
                return null;
            }
        } catch (Exception e) {
            log.debug("Non-image payload encountered during thumbnail probe: {}", e.getMessage());
            return null;
        }

        // Transcode and scale with Thumbnailator
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        // 1. Primary Attempt: WebP
        try {
            Thumbnails.of(new ByteArrayInputStream(originalBytes))
                    .size(targetWidth, targetHeight)
                    .outputFormat("webp")
                    .outputQuality(DEFAULT_QUALITY)
                    .toOutputStream(outputStream);

            return outputStream.toByteArray();
        } catch (Exception webpEx) {
            log.debug("WebP format encoding failed ({}), falling back to progressive JPEG", webpEx.getMessage());
        }

        // 2. Fallback: Progressive JPEG
        try {
            outputStream.reset();
            Thumbnails.of(new ByteArrayInputStream(originalBytes))
                    .size(targetWidth, targetHeight)
                    .outputFormat("jpg")
                    .outputQuality(DEFAULT_QUALITY)
                    .toOutputStream(outputStream);

            return outputStream.toByteArray();
        } catch (Exception jpgEx) {
            log.warn("Both WebP and JPEG thumbnail transcode failed: {}", jpgEx.getMessage());
            return null;
        }
    }

    /**
     * Checks if a MIME type corresponds to an image format.
     */
    public boolean isImageMimeType(String mimeType) {
        return mimeType != null && mimeType.toLowerCase().startsWith("image/");
    }
}
