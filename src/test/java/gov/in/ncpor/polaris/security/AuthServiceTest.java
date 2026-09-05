package gov.in.ncpor.polaris.security;

import gov.in.ncpor.polaris.domain.entity.User;
import gov.in.ncpor.polaris.domain.enums.Role;
import gov.in.ncpor.polaris.domain.repository.UserRepository;
import gov.in.ncpor.polaris.security.dto.AuthResponse;
import gov.in.ncpor.polaris.security.dto.LoginRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private JwtTokenProvider jwtTokenProvider;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider("testsupersecretkeythatisatleast32byteslongforsecurity");
        authService = new AuthService(userRepository, jwtTokenProvider, passwordEncoder);
    }

    @Test
    @DisplayName("Should successfully login using Hackathon Demo credentials for Researcher")
    void testDemoLoginResearcher() {
        when(userRepository.findById(any(UUID.class))).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        LoginRequest request = new LoginRequest("researcher@ncpor.res.in", "polaris2024");
        AuthResponse response = authService.login(request);

        assertNotNull(response);
        assertNotNull(response.token());
        assertEquals("Bearer", response.tokenType());
        assertNotNull(response.user());
        assertEquals(UUID.fromString("d1000000-0000-0000-0000-000000000001"), response.user().id());
        assertEquals("researcher@ncpor.res.in", response.user().email());
        assertEquals(Role.RESEARCHER, response.user().role());

        // Verify token decodes correctly
        UserPrincipal principal = jwtTokenProvider.extractUserPrincipal(response.token());
        assertNotNull(principal);
        assertEquals(Role.RESEARCHER, principal.getRole());
    }

    @Test
    @DisplayName("Should successfully login using Hackathon Demo credentials for Admin")
    void testDemoLoginAdmin() {
        when(userRepository.findById(any(UUID.class))).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        LoginRequest request = new LoginRequest("demo@polaris.gov.in", "password123");
        AuthResponse response = authService.login(request);

        assertNotNull(response);
        assertNotNull(response.token());
        assertEquals(Role.ADMIN, response.user().role());

        UserPrincipal principal = jwtTokenProvider.extractUserPrincipal(response.token());
        assertNotNull(principal);
        assertEquals(Role.ADMIN, principal.getRole());
    }

    @Test
    @DisplayName("Should reject invalid credentials")
    void testInvalidLogin() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        LoginRequest request = new LoginRequest("unknown@polar.gov.in", "wrongpassword");

        assertThrows(BadCredentialsException.class, () -> authService.login(request));
    }
}
