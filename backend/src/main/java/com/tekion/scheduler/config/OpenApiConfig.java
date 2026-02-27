package com.tekion.scheduler.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Tekion Service Appointment Scheduler API")
                        .version("1.0.0")
                        .description("AI-Powered Service Appointment Scheduler - REST API Documentation\n\n" +
                                "This API provides endpoints for managing service appointments, customers, vehicles, " +
                                "and AI-powered chat assistance for a car dealership service department.\n\n" +
                                "**Features:**\n" +
                                "- Role-based access control (ADMIN, SERVICE_ADVISOR, MANAGER, TECHNICIAN)\n" +
                                "- JWT-based authentication\n" +
                                "- AI-powered appointment booking assistant using Llama 3.1\n" +
                                "- Complete CRUD operations for appointments, customers, and vehicles\n\n" +
                                "**Authentication:**\n" +
                                "Most endpoints require JWT authentication. Use the `/api/auth/login` endpoint to obtain a token, " +
                                "then include it in the `Authorization` header as `Bearer <token>`.")
                        .contact(new Contact()
                                .name("Tekion Intern Project")
                                .email("support@tekion.com")
                                .url("https://tekion.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Local Development Server"),
                        new Server()
                                .url("http://localhost:8080/api")
                                .description("API Base Path")))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("JWT token obtained from /api/auth/login endpoint")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}

