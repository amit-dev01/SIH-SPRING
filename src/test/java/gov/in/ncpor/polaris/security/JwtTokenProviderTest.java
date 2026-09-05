package gov.in.ncpor.polaris.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import gov.in.ncpor.polaris.domain.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider("testsecretkey123456789012345678901234");
    }

    @Test
    @DisplayName("Should generate and verify token for standard user")
    void testGenerateAndVerify() {
        UUID userId = UUID.randomUUID();
        String token = jwtTokenProvider.generateToken(userId, "scientist@ncpor.res.in", "Dr. Scientist", Role.RESEARCHER);

        UserPrincipal principal = jwtTokenProvider.extractUserPrincipal(token);
        assertNotNull(principal);
        assertEquals(Role.RESEARCHER, principal.getRole());
        assertEquals("scientist@ncpor.res.in", principal.getEmail());
    }

    @Test
    @DisplayName("Hackathon Demo Fallback: Should accept token signed with different secret if subject has ncpor or polaris")
    void testHackathonDemoFallbackUnverifiedSecret() {
        // Sign token with different / external secret (simulating external Supabase / mock key)
        Algorithm foreignAlgorithm = Algorithm.HMAC256("completelydifferentuntrustedsecret99999");
        String foreignToken = JWT.create()
                .withSubject("researcher@ncpor.res.in")
                .withClaim("email", "researcher@ncpor.res.in")
                .withExpiresAt(new Date(System.currentTimeMillis() + 3600000))
                .sign(foreignAlgorithm);

        UserPrincipal principal = jwtTokenProvider.extractUserPrincipal(foreignToken);
        assertNotNull(principal, "Hackathon Demo Fallback should parse demo token even if secret differs");
        assertEquals(Role.RESEARCHER, principal.getRole());
        assertEquals(UUID.fromString("d1000000-0000-0000-0000-000000000001"), principal.getId());
    }
}
