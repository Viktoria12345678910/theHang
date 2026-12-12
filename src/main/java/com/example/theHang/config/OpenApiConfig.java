package com.example.theHang.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI hangoutOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("theHang API")
                        .version("1.0")
                        .description("REST API for profiles, rooms, furniture, accessories, friend questionnaires, and roles."));
    }
}
