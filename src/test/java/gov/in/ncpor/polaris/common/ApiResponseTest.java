package gov.in.ncpor.polaris.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ApiResponseTest {

    @Test
    @DisplayName("Should build success response with data and message")
    void testSuccessWithMessageAndData() {
        ApiResponse<String> response = ApiResponse.success("arctic-data", "Fetch successful");

        assertTrue(response.success());
        assertEquals("Fetch successful", response.message());
        assertEquals("arctic-data", response.data());
        assertNull(response.meta());
        assertNotNull(response.timestamp());
    }

    @Test
    @DisplayName("Should build success response with data, message, and metadata")
    void testSuccessWithMeta() {
        Map<String, Object> meta = Map.of("page", 1, "pageSize", 20);
        ApiResponse<String> response = ApiResponse.success("antarctica-expedition", "Query OK", meta);

        assertTrue(response.success());
        assertEquals("Query OK", response.message());
        assertEquals("antarctica-expedition", response.data());
        assertEquals(meta, response.meta());
        assertNotNull(response.timestamp());
    }

    @Test
    @DisplayName("Should build error response with status code")
    void testErrorWithStatusCode() {
        ApiResponse<Void> response = ApiResponse.error("Not Found", 404);

        assertFalse(response.success());
        assertEquals("Not Found", response.message());
        assertNull(response.data());
        assertNotNull(response.meta());
        assertInstanceOf(Map.class, response.meta());
        Map<?, ?> metaMap = (Map<?, ?>) response.meta();
        assertEquals(404, metaMap.get("statusCode"));
        assertNotNull(response.timestamp());
    }

    @Test
    @DisplayName("Should build error response with metadata")
    void testErrorWithCustomMeta() {
        Map<String, String> fieldErrors = Map.of("email", "Email must be valid");
        ApiResponse<Void> response = ApiResponse.error("Validation failed", fieldErrors);

        assertFalse(response.success());
        assertEquals("Validation failed", response.message());
        assertNull(response.data());
        assertEquals(fieldErrors, response.meta());
        assertNotNull(response.timestamp());
    }
}
