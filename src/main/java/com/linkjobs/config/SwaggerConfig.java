package com.linkjobs.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI linkJobsOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("LinkJobs API")
                        .description("API REST para la plataforma de empleos de desarrolladores")
                        .version("1.0.0")
                );
    }
}
