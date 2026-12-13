
package com.farmxp.gateway;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerServerConfig {

    @Bean
    public RouteLocator authSwaggerRoute(RouteLocatorBuilder builder) {

        return builder.routes()
            .route("auth-swagger", route -> route
                .path("/swagger/auth/**")
                .filters(filters -> filters
                    .rewritePath(
                        "/swagger/auth/(?<segment>.*)",
                        "/${segment}"
                    )
                )
                .uri("lb://AUTH-SERVICE")
            )
            .build();
    }
}
