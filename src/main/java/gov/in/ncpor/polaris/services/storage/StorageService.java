package gov.in.ncpor.polaris.services.storage;

import java.time.Duration;

/**
 * Interface for object storage operations across any S3-compatible service
 * (Supabase S3 API, AWS S3, MinIO).
 */
public interface StorageService {

    /**
     * Uploads binary file data to the specified bucket and key.
     *
     * @param bucket      target bucket name (e.g., "polar-media")
     * @param key         object path / key (e.g., "photos/antarctica_ice.jpg")
     * @param bytes       file content payload
     * @param contentType MIME type (e.g., "image/jpeg", "image/webp")
     * @return Public CDN URL to access the uploaded file
     */
    String uploadFile(String bucket, String key, byte[] bytes, String contentType);

    /**
     * Deletes an object from the specified bucket.
     *
     * @param bucket target bucket name
     * @param key    object path / key
     */
    void deleteFile(String bucket, String key);

    /**
     * Generates a time-limited presigned URL for downloading private bucket objects.
     *
     * @param bucket   target bucket name
     * @param key      object path / key
     * @param duration valid duration before URL expires
     * @return Presigned download URL
     */
    String getPresignedDownloadUrl(String bucket, String key, Duration duration);

    /**
     * Generates the public CDN URL for an object.
     *
     * @param bucket target bucket name
     * @param key    object path / key
     * @return Public URL string
     */
    String getPublicUrl(String bucket, String key);

    String getMediaBucket();

    String getPublicationsBucket();

    String getDatasetsBucket();
}
