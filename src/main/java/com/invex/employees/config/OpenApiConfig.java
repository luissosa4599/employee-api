package com.invex.employees.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * General information shown in Swagger UI (/swagger-ui.html) and in the contract (/v3/api-docs).
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI employeeApi() {
        return new OpenAPI().info(new Info()
                .title("Employee API")
                .version("1.0.0")
                .description("Register, read, update, delete and search employees. "
                        + "Dates use the format dd-MM-yyyy. Every error returns the same ErrorResponse body."));
    }
}
