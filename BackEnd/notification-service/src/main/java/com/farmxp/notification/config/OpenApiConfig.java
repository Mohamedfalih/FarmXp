
package com.farmxp.notification.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;

@Configuration
@OpenAPIDefinition(
    security = {
        @SecurityRequirement(name = "Bearer Authentication")
    }
)
@SecurityScheme(
    name = "Bearer Authentication",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT",
    in = SecuritySchemeIn.HEADER
)
public class OpenApiConfig {

    @org.springframework.context.annotation.Bean
    public io.swagger.v3.oas.models.OpenAPI notificationOpenAPI(
            @Value("${farmxp.openapi.server-url:http://localhost:9090}") String serverUrl) {

        return new io.swagger.v3.oas.models.OpenAPI()
                .servers(java.util.List.of(
                        new io.swagger.v3.oas.models.servers.Server()
                                .url(serverUrl)
                                .description("FarmXP API Gateway")
                ));
    }
}
