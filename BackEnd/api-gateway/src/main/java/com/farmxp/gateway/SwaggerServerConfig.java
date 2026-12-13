
package com.farmxp.gateway;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;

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
    
    @Value("${farmxp.swagger.farmer.url:lb://FARMER-SERVICE}")
    private String farmerSwaggerUrl;

    @Bean
    public RouteLocator farmerSwaggerRoute(RouteLocatorBuilder builder) {
        return builder.routes()
            .route("farmer-swagger", route -> route
                .path("/swagger/farmer/**")
                .filters(filters -> filters
                    .rewritePath(
                        "/swagger/farmer/(?<segment>.*)",
                        "/${segment}"
                    )
                )
                .uri(farmerSwaggerUrl)
            )
            .build();
    }
}
