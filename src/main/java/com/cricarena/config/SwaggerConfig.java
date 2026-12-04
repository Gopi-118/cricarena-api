package com.cricarena.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI cricArenaOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("CricArena API")
                        .description(
                                "REST APIs for CricArena cricket management application"
                        )
                        .version("v1")
                        .contact(new Contact()
                                .name("CricArena Development Team")
                        )
                );
    }
}

