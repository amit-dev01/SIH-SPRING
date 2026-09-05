package gov.in.ncpor.polaris.common;

import gov.in.ncpor.polaris.common.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
    }

    @Test
    @DisplayName("Should handle BadCredentialsException as 401 Unauthorized")
    void testHandleBadCredentials() {
        BadCredentialsException ex = new BadCredentialsException("Bad password");
        ResponseEntity<ApiResponse<Void>> response = exceptionHandler.handleBadCredentials(ex);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().success());
        assertEquals("Invalid email or password", response.getBody().message());
    }

    @Test
    @DisplayName("Should handle AccessDeniedException as 403 Forbidden")
    void testHandleAccessDenied() {
        AccessDeniedException ex = new AccessDeniedException("Forbidden");
        ResponseEntity<ApiResponse<Void>> response = exceptionHandler.handleAccessDenied(ex);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().success());
        assertTrue(response.getBody().message().contains("Access denied"));
    }

    @Test
    @DisplayName("Should handle ResourceNotFoundException as 404 Not Found")
    void testHandleResourceNotFound() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Expedition", "id", "exp_101");
        ResponseEntity<ApiResponse<Void>> response = exceptionHandler.handleResourceNotFound(ex);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().success());
        assertEquals("Expedition not found with id: 'exp_101'", response.getBody().message());
    }

    @Test
    @DisplayName("Should handle generic Exception as 500 Internal Server Error")
    void testHandleGenericException() {
        Exception ex = new RuntimeException("Unexpected database failure");
        ResponseEntity<ApiResponse<Void>> response = exceptionHandler.handleGenericException(ex);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().success());
        assertTrue(response.getBody().message().contains("internal server error"));
    }

    @Test
    @DisplayName("Should handle MethodArgumentNotValidException as 400 Bad Request with field error map")
    void testHandleValidationException() {
        Object target = new Object();
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(target, "requestDto");
        bindingResult.addError(new FieldError("requestDto", "title", "Title cannot be blank"));
        bindingResult.addError(new FieldError("requestDto", "email", "Must be a valid email"));

        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, bindingResult);
        ResponseEntity<ApiResponse<Void>> response = exceptionHandler.handleValidationExceptions(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().success());
        assertEquals("Validation failed for one or more fields", response.getBody().message());

        assertNotNull(response.getBody().meta());
        assertInstanceOf(Map.class, response.getBody().meta());
        Map<?, ?> meta = (Map<?, ?>) response.getBody().meta();
        assertEquals(400, meta.get("statusCode"));
        
        @SuppressWarnings("unchecked")
        Map<String, String> errors = (Map<String, String>) meta.get("errors");
        assertNotNull(errors);
        assertEquals("Title cannot be blank", errors.get("title"));
        assertEquals("Must be a valid email", errors.get("email"));
    }
}
