package com.aijobhunter.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    public static final String BEARER_AUTH = "bearerAuth";

    @Bean
    OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("AI Job Hunter Enterprise API")
                        .description("""
                                Production multi-tenant SaaS API for AI-assisted job hunting.

                                ## Authentication
                                Obtain a JWT via `POST /api/v1/auth/register` or `POST /api/v1/auth/login`,
                                then send `Authorization: Bearer <accessToken>` on secured endpoints.

                                ## Tenancy
                                Every authenticated request is scoped to the tenant embedded in the JWT (`tid` claim).

                                ## Errors
                                Failures use RFC 7807-style Problem Details JSON (`code`, `detail`, `status`, `correlationId`).
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("AI Job Hunter Support")
                                .email("support@aijobhunter.local"))
                        .license(new License().name("Proprietary").url("https://aijobhunter.local/license")))
                .externalDocs(new ExternalDocumentation()
                        .description("Architecture & API overview")
                        .url("https://github.com/local/ai-job-hunter/docs"))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local development"),
                        new Server().url("/").description("Relative (Docker / reverse proxy)")))
                .tags(List.of(
                        new Tag().name("Authentication").description("Register, login, refresh, current user"),
                        new Tag().name("Organization").description("Tenant members and roles"),
                        new Tag().name("Profiles").description("Candidate profile management"),
                        new Tag().name("Jobs").description("Job postings, import, and feed sources"),
                        new Tag().name("Matching").description("Job-to-profile scoring"),
                        new Tag().name("Applications").description("Application tracker and stage transitions"),
                        new Tag().name("AI").description("Spring AI document generation and usage"),
                        new Tag().name("Notifications").description("In-app notifications"),
                        new Tag().name("Billing").description("Plans, subscription, Stripe webhook")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH))
                .components(new Components()
                        .addSecuritySchemes(
                                BEARER_AUTH,
                                new SecurityScheme()
                                        .name(BEARER_AUTH)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("JWT access token from /api/v1/auth/login or /register")));
    }
}
