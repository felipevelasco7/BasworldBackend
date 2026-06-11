package com.basworld_backend.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI basWorldOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("PMS BASWorld")
                        .version("1.0.0")
                        .description("""
                                PMS is a product management system designed for BASWorld

                                Product availability webhook:
                                Configure webhook.product-availability-url to send product availability events to an external receiver.
                                The backend sends the outgoing webhook with Spring RestClient.
                                Events are sent when product availability is created, updated, or deleted through /api/product-depots.
                                The webhook call is not asynchronous; it is attempted during the API request after the database change.
                                Because the webhook is not asynchronous, the API response waits until the outgoing webhook request finishes or fails.
                                If the webhook call fails, the failure is logged and the product availability action still succeeds.
                                The outgoing webhook request is a POST containing eventType, product/depot details, stock, availability, status, offering mode, cost, and price.

                                """));
    }
}
