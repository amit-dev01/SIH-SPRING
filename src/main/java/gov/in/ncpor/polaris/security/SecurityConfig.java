package gov.in.ncpor.polaris.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;

/**
 * Spring Security 6 configuration for Polar Science Outreach Portal.
 * Enforces stateless JWT authentication and granular role-based route authorizations.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final CorsConfigurationSource corsConfigurationSource;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter,
                          CorsConfigurationSource corsConfigurationSource) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.corsConfigurationSource = corsConfigurationSource;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Disable CSRF for stateless REST APIs
                .csrf(AbstractHttpConfigurer::disable)

                // Permissive CORS configuration
                .cors(cors -> cors.configurationSource(corsConfigurationSource))

                // Stateless session management
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Authorization rules
                .authorizeHttpRequests(auth -> auth
                        // 1. Public API & Documentation
                        .requestMatchers(
                                "/v3/api-docs",
                                "/v3/api-docs/**",
                                "/api-docs",
                                "/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html"
                        ).permitAll()

                        // 2. Health check endpoints
                        .requestMatchers(
                                "/",
                                "/health",
                                "/api/v1/health",
                                "/api/health"
                        ).permitAll()

                        // 3. Authentication endpoints
                        .requestMatchers(
                                "/api/v1/auth/**",
                                "/api/auth/**"
                        ).permitAll()

                        // 4. Public catalog GET endpoints (dual-mounted /api/v1 and /api)
                        .requestMatchers(HttpMethod.GET,
                                "/api/v1/expeditions/**", "/api/expeditions/**",
                                "/api/v1/media/**", "/api/media/**",
                                "/api/v1/publications/**", "/api/publications/**",
                                "/api/v1/datasets/**", "/api/datasets/**",
                                "/api/v1/embeddings/**", "/api/embeddings/**",
                                "/api/v1/map/**", "/api/map/**",
                                "/api/v1/stations/**", "/api/stations/**",
                                "/api/v1/search", "/api/search",
                                "/api/v1/search/**", "/api/search/**",
                                "/api/v1/knowledge", "/api/knowledge",
                                "/api/v1/knowledge/**", "/api/knowledge/**",
                                "/api/v1/glossary", "/api/glossary",
                                "/api/v1/glossary/**", "/api/glossary/**",
                                "/api/v1/faqs", "/api/faqs",
                                "/api/v1/faqs/**", "/api/faqs/**",
                                "/api/v1/stats", "/api/stats",
                                "/api/v1/stats/**", "/api/stats/**",
                                "/api/v1/analytics/popular", "/api/analytics/popular",
                                "/api/v1/analytics/timeline", "/api/analytics/timeline",
                                "/api/v1/analytics/content-calendar", "/api/analytics/content-calendar",
                                "/api/v1/vaani/**", "/api/vaani/**",
                                "/api/v1/ask/**", "/api/ask/**",
                                "/api/v1/outreach/published", "/api/outreach/published"
                        ).permitAll()

                        // 5. Public AI Assistant & Vaani POST endpoints
                        .requestMatchers(HttpMethod.POST,
                                "/api/v1/assistant", "/api/assistant",
                                "/api/v1/ask", "/api/ask",
                                "/api/v1/vaani/**", "/api/vaani/**"
                        ).permitAll()

                        // 6. Admin Only Actions (Approve, Reject, Publish, Schedule, Analytics)
                        .requestMatchers(
                                "/api/v1/outreach/*/approve", "/api/outreach/*/approve",
                                "/api/v1/outreach/*/reject", "/api/outreach/*/reject",
                                "/api/v1/outreach/*/publish", "/api/outreach/*/publish",
                                "/api/v1/outreach/*/schedule", "/api/outreach/*/schedule",
                                "/api/v1/analytics/**", "/api/analytics/**"
                        ).hasRole("ADMIN")

                        // 7. Authenticated (ADMIN or RESEARCHER) for data mutations & outreach workflows
                        .requestMatchers(HttpMethod.POST,
                                "/api/v1/expeditions/**", "/api/expeditions/**",
                                "/api/v1/media/**", "/api/media/**",
                                "/api/v1/publications/**", "/api/publications/**",
                                "/api/v1/datasets/**", "/api/datasets/**",
                                "/api/v1/embeddings/**", "/api/embeddings/**"
                        ).hasAnyRole("ADMIN", "RESEARCHER")
                        .requestMatchers(HttpMethod.PUT,
                                "/api/v1/expeditions/**", "/api/expeditions/**",
                                "/api/v1/media/**", "/api/media/**",
                                "/api/v1/publications/**", "/api/publications/**",
                                "/api/v1/datasets/**", "/api/datasets/**",
                                "/api/v1/embeddings/**", "/api/embeddings/**"
                        ).hasAnyRole("ADMIN", "RESEARCHER")
                        .requestMatchers(HttpMethod.DELETE,
                                "/api/v1/expeditions/**", "/api/expeditions/**",
                                "/api/v1/media/**", "/api/media/**",
                                "/api/v1/publications/**", "/api/publications/**",
                                "/api/v1/datasets/**", "/api/datasets/**",
                                "/api/v1/embeddings/**", "/api/embeddings/**"
                        ).hasAnyRole("ADMIN", "RESEARCHER")
                        .requestMatchers(
                                "/api/v1/outreach/**", "/api/outreach/**"
                        ).hasAnyRole("ADMIN", "RESEARCHER")
                        .requestMatchers(
                                "/api/v1/workspace/**", "/api/workspace/**"
                        ).authenticated()

                        // 8. Any other endpoint requires authentication
                        .anyRequest().authenticated()
                )

                // Add JWT filter before UsernamePasswordAuthenticationFilter
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }
}
