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
                                "/v3/api-docs/**",
                                "/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html"
                        ).permitAll()

                        // 2. Health check endpoints
                        .requestMatchers(
                                "/api/v1/health",
                                "/api/health"
                        ).permitAll()

                        // 3. Authentication endpoints
                        .requestMatchers(
                                "/api/v1/auth/**",
                                "/api/auth/**"
                        ).permitAll()

                        // 4. Public catalog GET endpoints
                        .requestMatchers(HttpMethod.GET,
                                "/api/v1/expeditions/**",
                                "/api/v1/media/**",
                                "/api/v1/publications/**",
                                "/api/v1/datasets/**",
                                "/api/v1/map/**",
                                "/api/v1/stations/**",
                                "/api/v1/search/**",
                                "/api/v1/knowledge/**",
                                "/api/v1/glossary/**",
                                "/api/v1/faqs/**",
                                "/api/v1/stats/**",
                                "/api/v1/vaani/**",
                                "/api/v1/ask/**"
                        ).permitAll()

                        // 5. Public AI Assistant POST endpoints
                        .requestMatchers(HttpMethod.POST,
                                "/api/v1/assistant",
                                "/api/v1/ask"
                        ).permitAll()

                        // 6. Admin Only Actions (Approve, Reject, Publish, Schedule, Analytics)
                        .requestMatchers(
                                "/api/v1/outreach/*/approve",
                                "/api/v1/outreach/*/reject",
                                "/api/v1/outreach/*/publish",
                                "/api/v1/outreach/*/schedule",
                                "/api/v1/analytics/**"
                        ).hasRole("ADMIN")

                        // 7. Authenticated (ADMIN or RESEARCHER) for data mutations & outreach workflows
                        .requestMatchers(HttpMethod.POST,
                                "/api/v1/expeditions/**",
                                "/api/v1/media/**",
                                "/api/v1/publications/**",
                                "/api/v1/datasets/**"
                        ).hasAnyRole("ADMIN", "RESEARCHER")
                        .requestMatchers(HttpMethod.PUT,
                                "/api/v1/expeditions/**",
                                "/api/v1/media/**",
                                "/api/v1/publications/**",
                                "/api/v1/datasets/**"
                        ).hasAnyRole("ADMIN", "RESEARCHER")
                        .requestMatchers(HttpMethod.DELETE,
                                "/api/v1/expeditions/**",
                                "/api/v1/media/**",
                                "/api/v1/publications/**",
                                "/api/v1/datasets/**"
                        ).hasAnyRole("ADMIN", "RESEARCHER")
                        .requestMatchers(
                                "/api/v1/outreach/**",
                                "/api/v1/workspace/**"
                        ).hasAnyRole("ADMIN", "RESEARCHER")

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
