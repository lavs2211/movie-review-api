package com.example.moviereview.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI movieReviewOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Movie Review API")
                        .description("A RESTful API for listing movies and managing user reviews. " +
                                     "Automatically calculates average ratings for movies when reviews are modified.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("API Support")
                                .email("support@example.com")));
    }
}
