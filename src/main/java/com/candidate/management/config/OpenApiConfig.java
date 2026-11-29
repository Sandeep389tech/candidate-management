package com.candidate.management.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI candidateManagementOpenApi() {
        return new OpenAPI()
            .info(new Info()
                .title("Candidate Management API")
                .version("1.0.0")
                .description("REST API for managing and searching candidates."));
    }
}
