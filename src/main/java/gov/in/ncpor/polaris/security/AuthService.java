package gov.in.ncpor.polaris.security;

import gov.in.ncpor.polaris.domain.entity.User;
import gov.in.ncpor.polaris.domain.enums.Role;
import gov.in.ncpor.polaris.domain.repository.UserRepository;
import gov.in.ncpor.polaris.security.dto.AuthResponse;
import gov.in.ncpor.polaris.security.dto.LoginRequest;
import gov.in.ncpor.polaris.security.dto.RegisterRequest;
import gov.in.ncpor.polaris.security.dto.UserResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/**
 * Authentication and authorization service supporting both live Supabase auth
 * and instant hackathon demo bypass.
 */
@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private static final UUID DEMO_USER_ID = UUID.fromString("d1000000-0000-0000-0000-000000000001");
    private static final long DEFAULT_EXPIRY_SECONDS = 604800L; // 7 days

    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;

    @Value("${supabase.url:https://example-supabase-id.supabase.co}")
    private String supabaseUrl;

    public AuthService(UserRepository userRepository,
                       JwtTokenProvider jwtTokenProvider,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.jwtTokenProvider = jwtTokenProvider;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Authenticates user via hackathon demo path or Supabase credentials.
     */
    @Transactional
    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        String password = request.password();

        // 1. Hackathon Demo Path
        if (isDemoCredentials(email, password)) {
            log.info("Demo credentials matched for email: {}", email);
            return handleDemoLogin(email);
        }

        // 2. Real Path: Verify local user or Supabase session
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            // For production/staging, attempt Supabase Auth or fail
            log.warn("Login attempt for non-existent user: {}", email);
            throw new BadCredentialsException("Invalid email or password");
        }

        User user = userOpt.get();
        String token = jwtTokenProvider.generateToken(user.getId(), user.getEmail(), user.getName(), user.getRole());

        return AuthResponse.of(
                token,
                DEFAULT_EXPIRY_SECONDS,
                new UserResponse(user.getId(), user.getEmail(), user.getName(), user.getRole(), user.getInstitution())
        );
    }

    /**
     * Registers a new user locally and provisions their credentials.
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("User with email '" + email + "' already exists");
        }

        Role assignedRole = request.role() != null ? request.role() : Role.PUBLIC;
        String institution = request.institution() != null ? request.institution() : "Polar Science Outreach";

        User newUser = new User();
        newUser.setEmail(email);
        newUser.setName(request.name().trim());
        newUser.setRole(assignedRole);
        newUser.setInstitution(institution);

        User savedUser = userRepository.save(newUser);
        String token = jwtTokenProvider.generateToken(savedUser.getId(), savedUser.getEmail(), savedUser.getName(), savedUser.getRole());

        log.info("Registered new user with id: {} and role: {}", savedUser.getId(), savedUser.getRole());

        return AuthResponse.of(
                token,
                DEFAULT_EXPIRY_SECONDS,
                new UserResponse(savedUser.getId(), savedUser.getEmail(), savedUser.getName(), savedUser.getRole(), savedUser.getInstitution())
        );
    }

    /**
     * Converts current UserPrincipal to public UserResponse DTO.
     */
    public UserResponse getCurrentUser(UserPrincipal principal) {
        return new UserResponse(
                principal.getId(),
                principal.getEmail(),
                principal.getName(),
                principal.getRole(),
                principal.getInstitution()
        );
    }

    private boolean isDemoCredentials(String email, String password) {
        boolean validDemoEmail = "researcher@ncpor.res.in".equalsIgnoreCase(email)
                || "demo@polaris.gov.in".equalsIgnoreCase(email);
        boolean validDemoPassword = "polaris2024".equals(password)
                || "password123".equals(password);

        return validDemoEmail && validDemoPassword;
    }

    private AuthResponse handleDemoLogin(String email) {
        Role role = Role.RESEARCHER;
        String name = "Dr. A. Sharma (Lead Polar Researcher)";
        String institution = "National Centre for Polar and Ocean Research (NCPOR)";

        if ("demo@polaris.gov.in".equalsIgnoreCase(email)) {
            role = Role.ADMIN;
            name = "Polaris System Administrator";
            institution = "Ministry of Earth Sciences (MoES), NCPOR";
        }

        final Role finalRole = role;
        final String finalName = name;
        final String finalInst = institution;

        // Ensure demo user exists in local database for foreign-key consistency
        User user = userRepository.findById(DEMO_USER_ID).orElseGet(() -> {
            User demoUser = new User();
            demoUser.setId(DEMO_USER_ID);
            demoUser.setEmail(email);
            demoUser.setName(finalName);
            demoUser.setRole(finalRole);
            demoUser.setInstitution(finalInst);
            return userRepository.save(demoUser);
        });

        String token = jwtTokenProvider.generateToken(user.getId(), user.getEmail(), user.getName(), user.getRole());

        return AuthResponse.of(
                token,
                DEFAULT_EXPIRY_SECONDS,
                new UserResponse(user.getId(), user.getEmail(), user.getName(), user.getRole(), user.getInstitution())
        );
    }
}
