package com.basworld_backend.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI trainTogetherOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("PMS BASWorld")
                        .version("1.0.0")
                        .description("""
                                PMS is a product management system designed for BASWorld

                                """));
    }
}

