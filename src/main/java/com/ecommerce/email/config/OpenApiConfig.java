package com.ecommerce.email.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI emailServiceOpenAPI(SecurityProperties securityProperties) {
        return new OpenAPI()
                .info(new Info()
                        .title("Email Notification Service API")
                        .version("v1")
                        .description("Enterprise email notification microservice for e-commerce")
                        .contact(new Contact().name("Platform Team")))
                .addSecurityItem(new SecurityRequirement().addList("apiKey"))
                .schemaRequirement("apiKey", new SecurityScheme()
                        .name(securityProperties.getHeaderName())
                        .in(SecurityScheme.In.HEADER)
                        .type(SecurityScheme.Type.APIKEY));
    }
}
