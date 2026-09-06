package gov.in.ncpor.polaris.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Enterprise OpenAPI 3.0 / SpringDoc configuration with JWT Bearer Authentication scheme.
 */
@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME = "BearerAuth";

    @Bean
    public OpenAPI polarisOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Polar Science Outreach Portal API — NCPOR / MoES (SIH26063)")
                        .version("1.0.0")
                        .description("Unified Digital Ecosystem for Polar Research, Knowledge Dissemination & AI Science Outreach.\n\n" +
                                     "Supports Indian Antarctic, Arctic, Himalayan, and Southern Ocean expeditions, " +
                                     "scientific RAG embeddings, multilingual Vaani synthesis across 9 Indian languages, " +
                                     "interactive maps, and AI-powered multi-platform science communication.")
                        .contact(new Contact()
                                .name("National Centre for Polar and Ocean Research (NCPOR), MoES, Govt of India")
                                .url("https://ncpor.res.in")
                                .email("polaris-support@ncpor.res.in"))
                        .license(new License()
                                .name("Open Government Data (OGD) Platform India / CC-BY-4.0")
                                .url("https://data.gov.in")))
                .servers(List.of(
                        new Server().url("/").description("Current Server Context"),
                        new Server().url("http://localhost:3000").description("Local Development Server")
                ))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME, new SecurityScheme()
                                .name(SECURITY_SCHEME_NAME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Enter your JWT Bearer token generated via `/api/v1/auth/login` (or use the demo credentials `demo@polaris.gov.in` / `Demo@123456`)")));
    }
}
