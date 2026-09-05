package gov.in.ncpor.polaris.common;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.Map;

/**
 * Standard unified API response envelope for Polaris Science Outreach Portal.
 *
 * @param success   Indicates if request was successful
 * @param message   Human-readable response message
 * @param data      Payload data of type T (null on error)
 * @param meta      Optional metadata (pagination, errors map, status codes, etc.)
 * @param timestamp Instant when the response was generated
 * @param <T>       Type of payload
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(
        boolean success,
        String message,
        T data,
        Object meta,
        Instant timestamp
) {

    /**
     * Compact constructor ensuring timestamp is always populated.
     */
    public ApiResponse {
        if (timestamp == null) {
            timestamp = Instant.now();
        }
    }

    /**
     * Factory for successful response with data and message.
     */
    public static <T> ApiResponse<T> success(T data, String message) {
        return new ApiResponse<>(true, message, data, null, Instant.now());
    }

    /**
     * Factory for successful response with data, message, and metadata.
     */
    public static <T> ApiResponse<T> success(T data, String message, Object meta) {
        return new ApiResponse<>(true, message, data, meta, Instant.now());
    }

    /**
     * Factory for error response with message and numeric HTTP status code.
     */
    public static <T> ApiResponse<T> error(String message, int statusCode) {
        return new ApiResponse<>(false, message, null, Map.of("statusCode", statusCode), Instant.now());
    }

    /**
     * Factory for error response with message, numeric HTTP status code, and metadata.
     */
    public static <T> ApiResponse<T> error(String message, int statusCode, Object meta) {
        return new ApiResponse<>(false, message, null, meta, Instant.now());
    }

    /**
     * Factory for error response with message and metadata object (e.g., validation error map).
     */
    public static <T> ApiResponse<T> error(String message, Object meta) {
        return new ApiResponse<>(false, message, null, meta, Instant.now());
    }

    /**
     * Factory for error response with message only.
     */
    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null, null, Instant.now());
    }
}
