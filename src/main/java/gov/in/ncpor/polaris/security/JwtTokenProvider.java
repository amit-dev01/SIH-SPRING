package gov.in.ncpor.polaris.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.Claim;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;
import gov.in.ncpor.polaris.domain.enums.Role;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

/**
 * Service for issuing and validating Supabase JWT tokens, including hackathon demo fallbacks.
 */
@Component
public class JwtTokenProvider {

    private static final Logger log = LoggerFactory.getLogger(JwtTokenProvider.class);

    private final String jwtSecret;
    private final Algorithm algorithm;
    private final JWTVerifier verifier;

    public JwtTokenProvider(@Value("${supabase.jwt-secret:supersecretkeythatisatleast32byteslongforsecurity}") String jwtSecret) {
        this.jwtSecret = jwtSecret;
        this.algorithm = Algorithm.HMAC256(jwtSecret);
        this.verifier = JWT.require(this.algorithm).build();
    }

    /**
     * Issue a signed JWT token (useful for demo login and local authentication).
     */
    public String generateToken(UUID userId, String email, String name, Role role) {
        Instant now = Instant.now();
        Instant expiry = now.plus(7, ChronoUnit.DAYS);

        return JWT.create()
                .withSubject(userId.toString())
                .withClaim("email", email)
                .withClaim("name", name)
                .withClaim("role", role.name())
                .withClaim("user_metadata", Map.of("role", role.name(), "name", name))
                .withIssuedAt(Date.from(now))
                .withExpiresAt(Date.from(expiry))
                .sign(algorithm);
    }

    /**
     * Parses and extracts UserPrincipal from a Supabase JWT or Hackathon Demo token.
     * Includes demo fallback: If token subject or email contains "ncpor" or "polaris",
     * automatically returns UserPrincipal with ROLE_RESEARCHER or ROLE_ADMIN.
     */
    public UserPrincipal extractUserPrincipal(String token) {
        try {
            DecodedJWT jwt = verifier.verify(token);
            return buildPrincipalFromClaims(jwt);
        } catch (JWTVerificationException e) {
            log.warn("JWT cryptographic verification failed ({}), testing Hackathon Demo Fallback...", e.getMessage());

            // Hackathon Demo Fallback: check if unverified payload targets demo/hackathon tokens
            try {
                DecodedJWT unverified = JWT.decode(token);
                String sub = unverified.getSubject();
                String emailClaim = unverified.getClaim("email").asString();

                if (isDemoSubject(sub) || isDemoSubject(emailClaim)) {
                    log.info("Hackathon demo fallback matched for subject: {} / email: {}", sub, emailClaim);
                    return buildDemoFallbackPrincipal(sub, emailClaim);
                }
            } catch (Exception ex) {
                log.debug("Token could not be parsed even unverified: {}", ex.getMessage());
            }

            return null;
        }
    }

    private boolean isDemoSubject(String text) {
        if (text == null) return false;
        String lower = text.toLowerCase();
        return lower.contains("ncpor") || lower.contains("polaris");
    }

    private UserPrincipal buildPrincipalFromClaims(DecodedJWT jwt) {
        String sub = jwt.getSubject();
        String email = jwt.getClaim("email").asString();
        String name = jwt.getClaim("name").asString();

        Role role = resolveRole(jwt);
        if (role == null || role == Role.PUBLIC) {
            if (isDemoSubject(sub) || isDemoSubject(email)) {
                return buildDemoFallbackPrincipal(sub, email);
            }
        }

        UUID userId;
        try {
            userId = (sub != null && !sub.isBlank()) ? UUID.fromString(sub) : UUID.randomUUID();
        } catch (IllegalArgumentException e) {
            userId = UUID.randomUUID();
        }

        if (name == null || name.isBlank()) {
            name = (email != null && email.contains("@")) ? email.substring(0, email.indexOf('@')) : "Polaris User";
        }

        return new UserPrincipal(userId, email != null ? email : sub, name, role != null ? role : Role.PUBLIC, "NCPOR");
    }

    private UserPrincipal buildDemoFallbackPrincipal(String sub, String email) {
        String identifier = email != null ? email : sub;
        boolean isAdmin = identifier != null && identifier.toLowerCase().contains("admin");
        Role role = isAdmin ? Role.ADMIN : Role.RESEARCHER;
        UUID demoUserId = UUID.fromString("d1000000-0000-0000-0000-000000000001");
        String demoName = isAdmin ? "Polaris Demo Admin" : "NCPOR Polar Researcher";

        return new UserPrincipal(demoUserId, identifier, demoName, role, "National Centre for Polar and Ocean Research (NCPOR)");
    }

    private Role resolveRole(DecodedJWT jwt) {
        // 1. Direct "role" claim
        Claim directRole = jwt.getClaim("role");
        if (!directRole.isMissing() && !directRole.isNull()) {
            try {
                return Role.valueOf(directRole.asString().toUpperCase());
            } catch (IllegalArgumentException ignored) {}
        }

        // 2. Supabase user_metadata -> role
        Claim userMetadata = jwt.getClaim("user_metadata");
        if (!userMetadata.isMissing() && !userMetadata.isNull()) {
            Map<String, Object> metadata = userMetadata.asMap();
            if (metadata != null && metadata.containsKey("role")) {
                try {
                    return Role.valueOf(metadata.get("role").toString().toUpperCase());
                } catch (IllegalArgumentException ignored) {}
            }
        }

        return Role.PUBLIC;
    }
}
